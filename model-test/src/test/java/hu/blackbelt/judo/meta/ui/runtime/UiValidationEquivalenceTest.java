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
import hu.blackbelt.judo.zeta.validation.core.Severity;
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
 * Equivalence tests validating that EVL and Zeta produce identical results on
 * synthetic models matching real-world production characteristics.
 *
 * <p>This test generates a synthetic UI model with the same characteristics as
 * a real-world production model (RackInspect: 22,249 elements) and validates it
 * with both EVL and Zeta validators, asserting that both produce the same results.</p>
 *
 * <h2>Running the tests</h2>
 * <p>By default, these tests are disabled to avoid slowing down regular builds.
 * To run them explicitly:</p>
 * <pre>
 * mvn test -Dtest=UiValidationEquivalenceTest -DrunPerformanceTests=true
 * </pre>
 *
 * <h2>Model Characteristics (RackInspect-like)</h2>
 * <ul>
 *   <li>~22,000 elements</li>
 *   <li>Actions: ~20.8%</li>
 *   <li>Icons: ~19.6%</li>
 *   <li>ActionDefinitions: ~14.2%</li>
 *   <li>Buttons: ~14.0%</li>
 *   <li>Columns: ~3.1%</li>
 *   <li>Pages: ~2.4%</li>
 *   <li>Flex containers: ~2.1%</li>
 * </ul>
 */
@Slf4j
@EnabledIfSystemProperty(named = "runPerformanceTests", matches = "true")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class UiValidationEquivalenceTest {

    private static UiModel syntheticModel;
    private static int elementCount;

    @BeforeAll
    static void generateModel() {
        log.info("=== Generating RackInspect-like Synthetic Model ===");
        UiModelGenerator generator = new UiModelGenerator(UiModelGenerator.ModelSize.RACKINSPECT_LIKE);
        syntheticModel = generator.generate();
        elementCount = countElements(syntheticModel);
        log.info("Generated synthetic model with {} elements (target: {})",
                elementCount, UiModelGenerator.ModelSize.RACKINSPECT_LIKE.getTargetElements());
    }

    @Test
    @Order(1)
    @DisplayName("RackInspect-like model: EVL and Zeta produce identical results")
    void testSyntheticModelEquivalence() throws Exception {
        log.info("=== Equivalence Test with RackInspect-like Synthetic Model ===");
        log.info("Model elements: {}", elementCount);

        // Run EVL validation
        log.info("Running EVL validation...");
        long evlStart = System.nanoTime();
        ValidationRunResult evlResult = runEvlValidation(syntheticModel);
        long evlTime = System.nanoTime() - evlStart;
        log.info("EVL completed in {} ms", String.format("%.2f", evlTime / 1_000_000.0));
        log.info("EVL errors: {}", evlResult.errors.size());
        log.info("EVL warnings: {}", evlResult.warnings.size());

        // Run Zeta validation
        log.info("Running Zeta validation...");
        long zetaStart = System.nanoTime();
        ValidationRunResult zetaResult = runZetaValidation(syntheticModel);
        long zetaTime = System.nanoTime() - zetaStart;
        log.info("Zeta completed in {} ms", String.format("%.2f", zetaTime / 1_000_000.0));
        log.info("Zeta errors: {}", zetaResult.errors.size());
        log.info("Zeta warnings: {}", zetaResult.warnings.size());

        // Calculate speedup
        double speedup = (double) evlTime / zetaTime;
        log.info("");
        log.info("Speedup: {}x (Zeta is {}x faster)", String.format("%.2f", speedup), String.format("%.2f", speedup));

        // Detailed comparison
        log.info("");
        log.info("=== Detailed Comparison ===");

        // Errors comparison
        Set<String> evlOnlyErrors = new HashSet<>(evlResult.errors);
        evlOnlyErrors.removeAll(zetaResult.errors);

        Set<String> zetaOnlyErrors = new HashSet<>(zetaResult.errors);
        zetaOnlyErrors.removeAll(evlResult.errors);

        if (!evlOnlyErrors.isEmpty()) {
            log.warn("Errors only in EVL: {}", evlOnlyErrors);
        }
        if (!zetaOnlyErrors.isEmpty()) {
            log.warn("Errors only in Zeta: {}", zetaOnlyErrors);
        }

        // Warnings comparison
        Set<String> evlOnlyWarnings = new HashSet<>(evlResult.warnings);
        evlOnlyWarnings.removeAll(zetaResult.warnings);

        Set<String> zetaOnlyWarnings = new HashSet<>(zetaResult.warnings);
        zetaOnlyWarnings.removeAll(evlResult.warnings);

        if (!evlOnlyWarnings.isEmpty()) {
            log.warn("Warnings only in EVL: {}", evlOnlyWarnings);
        }
        if (!zetaOnlyWarnings.isEmpty()) {
            log.warn("Warnings only in Zeta: {}", zetaOnlyWarnings);
        }

        // Assert equivalence
        assertEquals(evlResult.errors, zetaResult.errors,
                "EVL and Zeta should produce identical error constraint names");
        assertEquals(evlResult.warnings, zetaResult.warnings,
                "EVL and Zeta should produce identical warning constraint names");

        log.info("PASSED: EVL and Zeta produce identical results on RackInspect-like model");
    }

    @Test
    @Order(2)
    @DisplayName("RackInspect-like model: Performance comparison")
    @Timeout(600) // 10 minutes max
    void testSyntheticModelPerformance() throws Exception {
        log.info("=== Performance Test with RackInspect-like Synthetic Model ===");
        log.info("Model elements: {}", elementCount);

        // Warmup
        log.info("Warmup (3 iterations)...");
        for (int i = 0; i < 3; i++) {
            runEvlValidation(syntheticModel);
            runZetaValidation(syntheticModel);
        }

        // Measure
        log.info("Measuring (5 iterations)...");
        List<Long> evlTimes = new ArrayList<>();
        List<Long> zetaTimes = new ArrayList<>();

        for (int i = 0; i < 5; i++) {
            long evlStart = System.nanoTime();
            runEvlValidation(syntheticModel);
            evlTimes.add(System.nanoTime() - evlStart);

            long zetaStart = System.nanoTime();
            runZetaValidation(syntheticModel);
            zetaTimes.add(System.nanoTime() - zetaStart);
        }

        // Statistics
        double evlAvg = evlTimes.stream().mapToLong(Long::longValue).average().orElse(0) / 1_000_000.0;
        double zetaAvg = zetaTimes.stream().mapToLong(Long::longValue).average().orElse(0) / 1_000_000.0;
        double speedup = evlAvg / zetaAvg;

        log.info("");
        log.info("=== Results ===");
        log.info("EVL avg: {} ms", String.format("%.2f", evlAvg));
        log.info("Zeta avg: {} ms", String.format("%.2f", zetaAvg));
        log.info("Speedup: {}x", String.format("%.2f", speedup));

        assertTrue(speedup > 1.0, "Zeta should be faster than EVL");
        log.info("PASSED: Zeta is {}x faster than EVL on RackInspect-like model", String.format("%.2f", speedup));
    }

    private static int countElements(UiModel uiModel) {
        int count = 0;
        var iterator = uiModel.getResource().getAllContents();
        while (iterator.hasNext()) {
            iterator.next();
            count++;
        }
        return count;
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
                .filter(r -> r.getSeverity() == Severity.ERROR)
                .map(ValidationResult::getConstraintName)
                .collect(Collectors.toSet());

        Set<String> warnings = results.stream()
                .filter(r -> r.getSeverity() == Severity.WARNING)
                .map(ValidationResult::getConstraintName)
                .collect(Collectors.toSet());

        return new ValidationRunResult(errors, warnings);
    }

    private static class ValidationRunResult {
        final Set<String> errors;
        final Set<String> warnings;

        ValidationRunResult(Set<String> errors, Set<String> warnings) {
            this.errors = errors;
            this.warnings = warnings;
        }
    }
}
