package hu.blackbelt.judo.meta.ui.runtime;

import org.slf4j.Logger;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;


public class UiValidator {

    public static String format(Collection<String> unsatisfiedErrors, Collection<String> unsatisfiedWarnings) {
        if (isEmpty(unsatisfiedErrors) && isEmpty(unsatisfiedWarnings)) {
            return "All constraints have been satisfied";
        }

        // Generate the error and warning sections separately, then join them.
        return Stream.of(
                        formatSection("error", unsatisfiedErrors),
                        formatSection("warning", unsatisfiedWarnings)
                )
                .filter(s -> !s.isBlank())
                .collect(Collectors.joining("\t\n"));
    }

    private static String formatSection(String type, Collection<String> items) {
        if (isEmpty(items)) {
            return "";
        }
        String header = "\t" + items.size() + " " + type + "(s)\n";
        return items.stream()
                .map(item -> "\t" + item)
                .collect(Collectors.joining("\n", header, "")); // Collector with prefix
    }

    public static void validate(Logger log, Collection<String> expectedErrors, Collection<String> expectedWarnings,
                         Collection<String> unsatisfiedErrors, Collection<String> unsatisfiedWarnings) throws UiValidationException {

        // If no expectations are set, fail only if there are unsatisfied errors.
        if (isEmpty(expectedErrors) && isEmpty(expectedWarnings)) {
            if (!isEmpty(unsatisfiedErrors)) {
                throw new UiValidationException(format(unsatisfiedErrors, unsatisfiedWarnings));
            }
            if (log != null && !isEmpty(unsatisfiedWarnings)) {
                log.warn(format(unsatisfiedErrors, unsatisfiedWarnings));
            }
            return; // Success
        }

        // Use sets for efficient difference operations (A - B).
        final Set<String> expectedErrSet = toSet(expectedErrors);
        final Set<String> unsatisfiedErrSet = toSet(unsatisfiedErrors);
        final Set<String> expectedWarnSet = toSet(expectedWarnings);
        final Set<String> unsatisfiedWarnSet = toSet(unsatisfiedWarnings);

        // Errors in the actual results but not in the expected results.
        Set<String> unexpectedErrors = new HashSet<>(unsatisfiedErrSet);
        unexpectedErrors.removeAll(expectedErrSet);

        // Errors in the expected results but not in the actual results.
        Set<String> errorsNotFound = new HashSet<>(expectedErrSet);
        errorsNotFound.removeAll(unsatisfiedErrSet);

        // Warnings in the actual results but not in the expected results.
        Set<String> unexpectedWarnings = new HashSet<>(unsatisfiedWarnSet);
        unexpectedWarnings.removeAll(expectedWarnSet);

        // Warnings in the expected results but not in the actual results.
        Set<String> warningsNotFound = new HashSet<>(expectedWarnSet);
        warningsNotFound.removeAll(unsatisfiedWarnSet);

        boolean failed = !unexpectedErrors.isEmpty() || !errorsNotFound.isEmpty() ||
                !warningsNotFound.isEmpty();

        if (failed) {
            throw new UiValidationException(format(unsatisfiedErrors, unsatisfiedWarnings));
        } else if (!unexpectedWarnings.isEmpty()) {
            log.warn(format(unsatisfiedErrors, unsatisfiedWarnings));
        }
    }

    // Helper utilities to avoid NullPointerExceptions and reduce verbosity.
    private static boolean isEmpty(Collection<String> collection) {
        return collection == null || collection.isEmpty();
    }

    private static Set<String> toSet(Collection<String> collection) {
        return isEmpty(collection) ? Collections.emptySet() : new HashSet<>(collection);
    }

    public static void validateUiInJava(Logger log, UiModel uiModel, Collection<String> expectedErrors, Collection<String> expectedWarnings) throws UiValidationException {
        validateUiInJava(log, uiModel, expectedErrors, expectedWarnings, false);
    }

    /**
     * Java (Zeta) UI validation — the fallback when the Epsilon executor is not on the classpath.
     * Runs {@link hu.blackbelt.judo.meta.ui.validation.UiJavaValidator}; same expectation semantics as the EVL path.
     */
    public static void validateUiInJava(Logger log, UiModel uiModel, Collection<String> expectedErrors, Collection<String> expectedWarnings,
                                        boolean ignoreRootElementValidation) throws UiValidationException {
        try {
            hu.blackbelt.judo.meta.ui.validation.UiJavaValidator.validateUi(
                    log, uiModel, expectedErrors, expectedWarnings, ignoreRootElementValidation);
        } catch (hu.blackbelt.judo.meta.ui.validation.UiJavaValidationException e) {
            throw new UiValidationException(e.getMessage(), e);
        }
    }

    public static void validateUi(Logger log, UiModel uiModel) throws UiValidationException, UiModel.UiValidationException {
        validateUi(log, uiModel, null, null, false);
    }

    public static void validateUi(Logger log, UiModel uiModel, boolean ignoreRootElementValidation) throws UiValidationException, UiModel.UiValidationException {
        validateUi(log, uiModel, null, null, true);
    }

    public static void validateUi(Logger log, UiModel uiModel, Collection<String> expectedErrors, Collection<String> expectedWarnings, boolean ignoreRootElementValidation) throws UiValidationException, UiModel.UiValidationException {
        UiValidatorExecutor uiValidatorExecutor = ReflectiveUiValidatorFactory.createExecutor("hu.blackbelt.judo.meta.ui.runtime.UiEpsilonValidatorExecutor", () -> {
            validateUiInJava(log, uiModel, expectedErrors, expectedWarnings, ignoreRootElementValidation);
        });
        uiValidatorExecutor.setSource(log, uiModel, ignoreRootElementValidation);
        uiValidatorExecutor.execute(expectedErrors, expectedWarnings);
    }
}
