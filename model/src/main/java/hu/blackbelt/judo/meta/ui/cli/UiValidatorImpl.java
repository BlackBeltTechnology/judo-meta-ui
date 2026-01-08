package hu.blackbelt.judo.meta.ui.cli;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.slf4j.Logger;

import hu.blackbelt.judo.cli.api.CliValidationException;
import hu.blackbelt.judo.cli.api.ModelValidator;
import hu.blackbelt.judo.cli.api.ValidationType;
import hu.blackbelt.judo.meta.ui.runtime.UiEpsilonValidatorExecutor;
import hu.blackbelt.judo.meta.ui.runtime.UiModel;
import hu.blackbelt.judo.meta.ui.runtime.UiValidationException;
import hu.blackbelt.judo.meta.ui.runtime.UiValidator;

/**
 * UI validator implementation.
 * <p>
 * Implements {@link ModelValidator} from model-cli-api for type-safe validation.
 * Supports both Epsilon (EVL) and Zeta (Java) validation engines.
 */
public class UiValidatorImpl implements ModelValidator {

    @Override
    public String getModelType() {
        return "ui";
    }

    @Override
    public Set<ValidationType> getSupportedTypes() {
        return Set.of(ValidationType.EPSILON, ValidationType.ZETA, ValidationType.BOTH);
    }

    @Override
    public void validate(Logger logger, Object model) throws CliValidationException {
        // Default to EPSILON validation
        validate(logger, model, ValidationType.EPSILON);
    }

    @Override
    public void validate(Logger logger, Object model, ValidationType type) throws CliValidationException {
        if (!(model instanceof UiModel)) {
            throw new IllegalArgumentException(
                "Expected UiModel but got: " + (model == null ? "null" : model.getClass().getName()));
        }
        
        UiModel uiModel = (UiModel) model;
        List<CliValidationException> exceptions = new ArrayList<>();

        // Run EPSILON validation
        if (type == ValidationType.EPSILON || type == ValidationType.BOTH) {
            try {
                validateWithEpsilon(logger, uiModel);
            } catch (CliValidationException e) {
                exceptions.add(e);
            }
        }

        // Run ZETA validation
        if (type == ValidationType.ZETA || type == ValidationType.BOTH) {
            try {
                validateWithZeta(logger, uiModel);
            } catch (CliValidationException e) {
                exceptions.add(e);
            }
        }

        // If there were any exceptions, combine and throw
        if (!exceptions.isEmpty()) {
            if (exceptions.size() == 1) {
                throw exceptions.get(0);
            }
            // Combine all errors from multiple validators
            List<String> allErrors = new ArrayList<>();
            for (CliValidationException e : exceptions) {
                for (String error : e.getErrors()) {
                    String prefix = e.getValidationType() != null 
                        ? "[" + e.getValidationType().name() + "] " 
                        : "";
                    allErrors.add(prefix + error);
                }
            }
            throw new CliValidationException("ui", type, allErrors);
        }
    }

    private void validateWithEpsilon(Logger logger, UiModel uiModel) throws CliValidationException {
        try {
            UiEpsilonValidatorExecutor executor = new UiEpsilonValidatorExecutor();
            executor.setSource(logger, uiModel, false);
            executor.execute(null, null);
        } catch (UiValidationException e) {
            throw new CliValidationException("ui", ValidationType.EPSILON, e.getMessage(), e);
        } catch (UiModel.UiValidationException e) {
            throw new CliValidationException("ui", ValidationType.EPSILON, e.getMessage(), e);
        } catch (Exception e) {
            throw new CliValidationException("ui", ValidationType.EPSILON, 
                "Epsilon validation failed: " + e.getMessage(), e);
        }
    }

    private void validateWithZeta(Logger logger, UiModel uiModel) throws CliValidationException {
        try {
            UiValidator.validateUiInJava(logger, uiModel, null, null);
        } catch (UiValidationException e) {
            throw new CliValidationException("ui", ValidationType.ZETA, e.getMessage(), e);
        }
    }
}
