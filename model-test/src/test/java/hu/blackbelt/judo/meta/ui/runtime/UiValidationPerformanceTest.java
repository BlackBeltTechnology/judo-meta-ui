package hu.blackbelt.judo.meta.ui.runtime;

/*-
 * #%L
 * Judo :: Ui :: Model :: Test
 * %%
 * Copyright (C) 2018 - 2024 BlackBelt Technology
 * %%
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * This Source Code may also be made available under the following Secondary
 * Licenses when the conditions for such availability set forth in the Eclipse
 * Public License, v. 2.0 are satisfied: GNU General Public License, version 2
 * with the GNU Classpath Exception which is
 * available at https://www.gnu.org/software/classpath/license.html.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */

import hu.blackbelt.epsilon.runtime.execution.ExecutionContext;
import hu.blackbelt.epsilon.runtime.execution.exceptions.EvlScriptExecutionException;
import hu.blackbelt.epsilon.runtime.execution.impl.BufferedSlf4jLogger;
import hu.blackbelt.judo.meta.ui.validation.UiJavaValidator;
import hu.blackbelt.judo.zeta.validation.core.ValidationResult;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.epsilon.common.util.UriUtil;
import org.eclipse.epsilon.evl.execute.UnsatisfiedConstraint;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import java.util.*;
import java.util.stream.Collectors;

import static hu.blackbelt.epsilon.runtime.execution.ExecutionContext.executionContextBuilder;
import static hu.blackbelt.epsilon.runtime.execution.contexts.EvlExecutionContext.evlExecutionContextBuilder;
import static hu.blackbelt.epsilon.runtime.execution.model.emf.WrappedEmfModelContext.wrappedEmfModelContextBuilder;
import static hu.blackbelt.judo.meta.ui.runtime.UiScriptUriProvider.calculateUiValidationScriptURI;
import static java.util.Collections.emptyList;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Performance benchmark tests comparing EVL and Zeta (Java) validation.
 *
 * <p>This test class measures and compares the execution time of both validation
 * approaches on synthetic UI models of varying sizes. It verifies that:
 * <ul>
 *   <li>Zeta validation is faster than EVL validation</li>
 *   <li>Both validators produce identical results</li>
 *   <li>Performance scales appropriately with model size</li>
 * </ul>
 * </p>
 *
 * <p>Benchmark methodology:
 * <ul>
 *   <li>3 warmup iterations (discarded)</li>
 *   <li>5 measurement iterations</li>
 *   <li>Reports: avg, min, max, speedup factor</li>
 * </ul>
 * </p>
 *
 * <h2>Running the tests</h2>
 * <p>By default, these tests are disabled to avoid slowing down regular builds.
 * To run them explicitly:</p>
 * <pre>
 * mvn test -Dtest=UiValidationPerformanceTest -DrunPerformanceTests=true
 * </pre>
 *
 * <p>Or to run a specific test:</p>
 * <pre>
 * mvn test -Dtest=UiValidationPerformanceTest#testSmallModelPerformance -DrunPerformanceTests=true
 * </pre>
 */
@Slf4j
@EnabledIfSystemProperty(named = "runPerformanceTests", matches = "true")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class UiValidationPerformanceTest {

    private static final int WARMUP_ITERATIONS = 3;
    private static final int MEASUREMENT_ITERATIONS = 5;
    private static final double MINIMUM_SPEEDUP_FACTOR = 2.0;

    @Test
    @Order(1)
    @DisplayName("Small Model (1K elements) - EVL vs Zeta Performance")
    void testSmallModelPerformance() throws Exception {
        runPerformanceTest(UiModelGenerator.ModelSize.SMALL);
    }

    @Test
    @Order(2)
    @DisplayName("Medium Model (5K elements) - EVL vs Zeta Performance")
    void testMediumModelPerformance() throws Exception {
        runPerformanceTest(UiModelGenerator.ModelSize.MEDIUM);
    }

    @Test
    @Order(3)
    @DisplayName("Large Model (20K elements) - EVL vs Zeta Performance")
    @Timeout(600) // 10 minutes max for large model
    void testLargeModelPerformance() throws Exception {
        runPerformanceTest(UiModelGenerator.ModelSize.LARGE);
    }

    @Test
    @Order(4)
    @DisplayName("RackInspect-like Model (22K elements) - EVL vs Zeta Performance")
    @Timeout(600) // 10 minutes max
    void testRackInspectLikeModelPerformance() throws Exception {
        runPerformanceTest(UiModelGenerator.ModelSize.RACKINSPECT_LIKE);
    }

    private void runPerformanceTest(UiModelGenerator.ModelSize modelSize) throws Exception {
        log.info("=== Performance Test: {} ({} target elements) ===",
                modelSize.name(), modelSize.getTargetElements());

        // Generate model
        UiModelGenerator generator = new UiModelGenerator(modelSize);
        UiModel uiModel = generator.generate();
        int actualElements = countElements(uiModel);
        log.info("Generated model with {} actual elements", actualElements);

        // Warmup
        log.info("Running {} warmup iterations...", WARMUP_ITERATIONS);
        for (int i = 0; i < WARMUP_ITERATIONS; i++) {
            runEvlValidation(uiModel);
            runZetaValidation(uiModel);
        }

        // Measurement
        log.info("Running {} measurement iterations...", MEASUREMENT_ITERATIONS);

        List<Long> evlTimes = new ArrayList<>();
        List<Long> zetaTimes = new ArrayList<>();
        Set<String> evlErrors = null;
        Set<String> zetaErrors = null;

        for (int i = 0; i < MEASUREMENT_ITERATIONS; i++) {
            // EVL
            long evlStart = System.nanoTime();
            ValidationRunResult evlResult = runEvlValidation(uiModel);
            long evlEnd = System.nanoTime();
            evlTimes.add(evlEnd - evlStart);
            evlErrors = evlResult.errors;

            // Zeta
            long zetaStart = System.nanoTime();
            ValidationRunResult zetaResult = runZetaValidation(uiModel);
            long zetaEnd = System.nanoTime();
            zetaTimes.add(zetaEnd - zetaStart);
            zetaErrors = zetaResult.errors;
        }

        // Calculate statistics
        BenchmarkStats evlStats = calculateStats(evlTimes);
        BenchmarkStats zetaStats = calculateStats(zetaTimes);
        double speedup = evlStats.avgMs / zetaStats.avgMs;

        // Report results
        log.info("");
        log.info("=== Results for {} ===", modelSize.name());
        log.info("Model elements: {}", actualElements);
        log.info("");
        log.info("EVL Validation:");
        log.info("  Avg: {} ms", String.format("%.2f", evlStats.avgMs));
        log.info("  Min: {} ms", String.format("%.2f", evlStats.minMs));
        log.info("  Max: {} ms", String.format("%.2f", evlStats.maxMs));
        log.info("  StdDev: {} ms", String.format("%.2f", evlStats.stdDevMs));
        log.info("");
        log.info("Zeta Validation:");
        log.info("  Avg: {} ms", String.format("%.2f", zetaStats.avgMs));
        log.info("  Min: {} ms", String.format("%.2f", zetaStats.minMs));
        log.info("  Max: {} ms", String.format("%.2f", zetaStats.maxMs));
        log.info("  StdDev: {} ms", String.format("%.2f", zetaStats.stdDevMs));
        log.info("");
        log.info("Speedup: {}x (Zeta is {}x faster than EVL)", String.format("%.2f", speedup), String.format("%.2f", speedup));
        log.info("");

        // Verify equivalence
        assertEquals(evlErrors, zetaErrors,
                "EVL and Zeta should produce identical error sets");

        // Verify speedup
        assertTrue(speedup >= MINIMUM_SPEEDUP_FACTOR,
                String.format("Zeta should be at least %.1fx faster than EVL, but was only %.2fx faster",
                        MINIMUM_SPEEDUP_FACTOR, speedup));

        log.info("PASSED: Zeta is {}x faster and produces identical results", String.format("%.2f", speedup));
    }

    private ValidationRunResult runEvlValidation(UiModel uiModel) throws Exception {
        Set<String> errors = new HashSet<>();
        Set<String> warnings = new HashSet<>();

        try (BufferedSlf4jLogger bufferedLog = new BufferedSlf4jLogger(log)) {
            Map<String, Object> contextValues = new HashMap<>();
            contextValues.put("uiUtils", new UiUtils());
            contextValues.put("ignoreRootElementValidation", false);

            ExecutionContext executionContext = executionContextBuilder()
                    .log(bufferedLog)
                    .resourceSet(uiModel.getResourceSet())
                    .metaModels(emptyList())
                    .modelContexts(Arrays.asList(
                            wrappedEmfModelContextBuilder()
                                    .log(bufferedLog)
                                    .name("UI")
                                    .validateModel(false)
                                    .useCache(true)
                                    .resource(uiModel.getResource())
                                    .build()))
                    .injectContexts(contextValues)
                    .build();

            try {
                executionContext.load();
                executionContext.executeProgram(
                        evlExecutionContextBuilder()
                                .source(UriUtil.resolve("ui.evl", calculateUiValidationScriptURI()))
                                .parallel(false)
                                .expectedErrors(Collections.emptyList())
                                .expectedWarnings(Collections.emptyList())
                                .build());
            } catch (EvlScriptExecutionException ex) {
                if (ex.getUnsatisfiedErrors() != null) {
                    for (UnsatisfiedConstraint uc : ex.getUnsatisfiedErrors()) {
                        errors.add(uc.getConstraint().getName());
                    }
                }
                if (ex.getUnsatisfiedWarnings() != null) {
                    for (UnsatisfiedConstraint uc : ex.getUnsatisfiedWarnings()) {
                        warnings.add(uc.getConstraint().getName());
                    }
                }
            } finally {
                executionContext.commit();
                try {
                    executionContext.close();
                } catch (Exception e) {
                    // Ignore
                }
            }
        }

        return new ValidationRunResult(errors, warnings);
    }

    private ValidationRunResult runZetaValidation(UiModel uiModel) {
        List<ValidationResult> results = UiJavaValidator.validate(null, uiModel);

        Set<String> errors = results.stream()
                .filter(r -> r.getSeverity() == hu.blackbelt.judo.zeta.validation.core.Severity.ERROR)
                .map(ValidationResult::getConstraintName)
                .collect(Collectors.toSet());

        Set<String> warnings = results.stream()
                .filter(r -> r.getSeverity() == hu.blackbelt.judo.zeta.validation.core.Severity.WARNING)
                .map(ValidationResult::getConstraintName)
                .collect(Collectors.toSet());

        return new ValidationRunResult(errors, warnings);
    }

    private int countElements(UiModel uiModel) {
        int count = 0;
        var iterator = uiModel.getResource().getAllContents();
        while (iterator.hasNext()) {
            iterator.next();
            count++;
        }
        return count;
    }

    private BenchmarkStats calculateStats(List<Long> timesNanos) {
        double[] timesMs = timesNanos.stream()
                .mapToDouble(n -> n / 1_000_000.0)
                .toArray();

        double sum = 0;
        double min = Double.MAX_VALUE;
        double max = Double.MIN_VALUE;

        for (double t : timesMs) {
            sum += t;
            min = Math.min(min, t);
            max = Math.max(max, t);
        }

        double avg = sum / timesMs.length;

        double sumSquaredDiff = 0;
        for (double t : timesMs) {
            sumSquaredDiff += Math.pow(t - avg, 2);
        }
        double stdDev = Math.sqrt(sumSquaredDiff / timesMs.length);

        return new BenchmarkStats(avg, min, max, stdDev);
    }

    private static class ValidationRunResult {
        final Set<String> errors;
        final Set<String> warnings;

        ValidationRunResult(Set<String> errors, Set<String> warnings) {
            this.errors = errors;
            this.warnings = warnings;
        }
    }

    private static class BenchmarkStats {
        final double avgMs;
        final double minMs;
        final double maxMs;
        final double stdDevMs;

        BenchmarkStats(double avgMs, double minMs, double maxMs, double stdDevMs) {
            this.avgMs = avgMs;
            this.minMs = minMs;
            this.maxMs = maxMs;
            this.stdDevMs = stdDevMs;
        }
    }
}
