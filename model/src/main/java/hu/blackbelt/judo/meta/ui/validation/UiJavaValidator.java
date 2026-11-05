package hu.blackbelt.judo.meta.ui.validation;

/*-
 * #%L
 * Judo :: Ui :: Model :: OSGi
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

import hu.blackbelt.judo.meta.ui.runtime.UiModel;
import hu.blackbelt.judo.meta.ui.validation.extensions.NamedElementExtensions;
import hu.blackbelt.judo.meta.ui.validation.rules.*;
import hu.blackbelt.judo.zeta.common.ExtensionMethodRegistry;
import hu.blackbelt.judo.zeta.validation.core.*;
import org.eclipse.emf.ecore.EObject;
import org.slf4j.Logger;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Main entry point for UI Java validation.
 * 
 * <p>Provides static methods to validate UI models using the Zeta Java validation framework.
 * This validator can run alongside EVL validation for dual validation testing.</p>
 */
public class UiJavaValidator {

    /**
     * All validator classes to register.
     */
    private static final Class<?>[] VALIDATOR_CLASSES = {
        NamedElementValidations.class,
        ActionValidations.class,
        ButtonGroupValidations.class,
        ButtonValidations.class,
        ColumnValidations.class,
        IconImageValidations.class,
        LabelValidations.class,
        NavigationItemValidations.class,
        TabValidations.class
    };

    /**
     * All extension method classes to register.
     */
    private static final Class<?>[] EXTENSION_CLASSES = {
        NamedElementExtensions.class
    };

    /**
     * Validate a UI model and return validation results.
     *
     * @param log the logger
     * @param uiModel the UI model to validate
     * @return list of validation failures (empty if all valid)
     */
    public static List<ValidationResult> validate(Logger log, UiModel uiModel) {
        return validate(log, uiModel, false);
    }

    /**
     * Validate a UI model and return validation results.
     *
     * @param log the logger
     * @param uiModel the UI model to validate
     * @param ignoreRootElementValidation when true, elements outside an Application are not reported
     *                                    (EVL variable {@code ignoreRootElementValidation})
     * @return list of validation failures (empty if all valid)
     */
    public static List<ValidationResult> validate(Logger log, UiModel uiModel, boolean ignoreRootElementValidation) {
        // Create registries
        ValidationRegistry validationRegistry = new ValidationRegistry();
        ExtensionMethodRegistry extensionRegistry = new ExtensionMethodRegistry();

        // Register validators
        for (Class<?> validatorClass : VALIDATOR_CLASSES) {
            validationRegistry.register(validatorClass);
        }

        // Register extension methods
        for (Class<?> extensionClass : EXTENSION_CLASSES) {
            extensionRegistry.register(extensionClass);
        }

        // Create context
        UiModelProvider modelProvider = new UiModelProvider();
        ValidationContext context = new ValidationContext(
            modelProvider,
            uiModel.getResourceSet(),
            extensionRegistry
        );
        context.setValidationRegistry(validationRegistry);
        context.setAttribute(NamedElementValidations.IGNORE_ROOT_ELEMENT_VALIDATION, ignoreRootElementValidation);

        // Create executor (false = sequential execution, no parallel processing)
        ValidationExecutor executor = new ValidationExecutor(validationRegistry, context, false);

        // Get all elements
        Collection<EObject> allElements = modelProvider.getAllContents(
            uiModel.getResourceSet(), 
            EObject.class
        );

        // Execute validation
        List<ValidationResult> results = executor.validate(allElements);

        // Log results
        if (log != null && !results.isEmpty()) {
            for (ValidationResult result : results) {
                if (result.getSeverity() == Severity.ERROR) {
                    log.error("{}: {}", result.getConstraintName(), result.getMessage());
                } else {
                    log.warn("{}: {}", result.getConstraintName(), result.getMessage());
                }
            }
        }

        return results;
    }

    /**
     * Validate a UI model and check against expected errors and warnings.
     *
     * @param log the logger
     * @param uiModel the UI model to validate
     * @param expectedErrors expected error constraint names
     * @param expectedWarnings expected warning constraint names
     * @throws UiJavaValidationException if validation results don't match expectations
     */
    public static void validateUi(
            Logger log, 
            UiModel uiModel, 
            Collection<String> expectedErrors, 
            Collection<String> expectedWarnings) throws UiJavaValidationException {
        validateUi(log, uiModel, expectedErrors, expectedWarnings, false);
    }

    /**
     * Validate a UI model and check against expected errors and warnings.
     *
     * @param ignoreRootElementValidation when true, elements outside an Application are not reported
     * @throws UiJavaValidationException if validation results don't match expectations
     */
    public static void validateUi(
            Logger log,
            UiModel uiModel,
            Collection<String> expectedErrors,
            Collection<String> expectedWarnings,
            boolean ignoreRootElementValidation) throws UiJavaValidationException {

        List<ValidationResult> results = validate(log, uiModel, ignoreRootElementValidation);

        // Separate errors and warnings
        Set<String> actualErrors = results.stream()
            .filter(r -> r.getSeverity() == Severity.ERROR)
            .map(ValidationResult::getConstraintName)
            .collect(Collectors.toSet());

        Set<String> actualWarnings = results.stream()
            .filter(r -> r.getSeverity() == Severity.WARNING)
            .map(ValidationResult::getConstraintName)
            .collect(Collectors.toSet());

        // Convert expected to sets
        Set<String> expectedErrorSet = expectedErrors != null 
            ? new HashSet<>(expectedErrors) 
            : Collections.emptySet();
        Set<String> expectedWarningSet = expectedWarnings != null 
            ? new HashSet<>(expectedWarnings) 
            : Collections.emptySet();

        // If no expectations provided, fail on any errors
        if (expectedErrorSet.isEmpty() && expectedWarningSet.isEmpty()) {
            if (!actualErrors.isEmpty()) {
                throw new UiJavaValidationException(formatResults(results));
            }
            return;
        }

        // Calculate differences
        Set<String> unexpectedErrors = new HashSet<>(actualErrors);
        unexpectedErrors.removeAll(expectedErrorSet);

        Set<String> errorsNotFound = new HashSet<>(expectedErrorSet);
        errorsNotFound.removeAll(actualErrors);

        Set<String> unexpectedWarnings = new HashSet<>(actualWarnings);
        unexpectedWarnings.removeAll(expectedWarningSet);

        Set<String> warningsNotFound = new HashSet<>(expectedWarningSet);
        warningsNotFound.removeAll(actualWarnings);

        // Build error message if needed
        StringBuilder message = new StringBuilder();

        if (!unexpectedErrors.isEmpty()) {
            message.append("Unexpected errors: ").append(unexpectedErrors).append("\n");
        }
        if (!errorsNotFound.isEmpty()) {
            message.append("Expected errors not found: ").append(errorsNotFound).append("\n");
        }
        if (!warningsNotFound.isEmpty()) {
            message.append("Expected warnings not found: ").append(warningsNotFound).append("\n");
        }

        if (message.length() > 0) {
            message.append("\nActual results:\n").append(formatResults(results));
            throw new UiJavaValidationException(message.toString());
        }

        // Log unexpected warnings (not an error)
        if (log != null && !unexpectedWarnings.isEmpty()) {
            log.warn("Unexpected warnings: {}", unexpectedWarnings);
        }
    }

    /**
     * Format validation results as a string.
     */
    private static String formatResults(List<ValidationResult> results) {
        if (results.isEmpty()) {
            return "No validation failures";
        }

        StringBuilder sb = new StringBuilder();
        
        List<ValidationResult> errors = results.stream()
            .filter(r -> r.getSeverity() == Severity.ERROR)
            .collect(Collectors.toList());
        
        List<ValidationResult> warnings = results.stream()
            .filter(r -> r.getSeverity() == Severity.WARNING)
            .collect(Collectors.toList());

        if (!errors.isEmpty()) {
            sb.append(errors.size()).append(" error(s):\n");
            for (ValidationResult error : errors) {
                sb.append("  ").append(error.getConstraintName())
                  .append(": ").append(error.getMessage()).append("\n");
            }
        }

        if (!warnings.isEmpty()) {
            sb.append(warnings.size()).append(" warning(s):\n");
            for (ValidationResult warning : warnings) {
                sb.append("  ").append(warning.getConstraintName())
                  .append(": ").append(warning.getMessage()).append("\n");
            }
        }

        return sb.toString();
    }
}
