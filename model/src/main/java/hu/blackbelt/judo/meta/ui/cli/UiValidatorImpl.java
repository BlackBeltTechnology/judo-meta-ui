package hu.blackbelt.judo.meta.ui.cli;

import org.slf4j.Logger;

import hu.blackbelt.judo.cli.api.CliValidationException;
import hu.blackbelt.judo.cli.api.ModelValidator;
import hu.blackbelt.judo.meta.ui.runtime.UiEpsilonValidatorExecutor;
import hu.blackbelt.judo.meta.ui.runtime.UiModel;
import hu.blackbelt.judo.meta.ui.runtime.UiValidationException;

/**
 * UI validator implementation.
 * <p>
 * Implements {@link ModelValidator} from judo-cli-api for type-safe validation.
 * Uses Epsilon (EVL) validation.
 * <p>
 * Note: Zeta validation support was removed - see JNG-6354.
 */
public class UiValidatorImpl implements ModelValidator {

    @Override
    public String getModelType() {
        return "ui";
    }

    @Override
    public void validate(Logger logger, Object model) throws CliValidationException {
        if (!(model instanceof UiModel)) {
            throw new IllegalArgumentException(
                "Expected UiModel but got: " + (model == null ? "null" : model.getClass().getName()));
        }
        UiModel uiModel = (UiModel) model;

        try {
            UiEpsilonValidatorExecutor executor = new UiEpsilonValidatorExecutor();
            executor.setSource(logger, uiModel, false);
            executor.execute(null, null);
        } catch (UiValidationException e) {
            throw new CliValidationException("ui", e.getMessage(), e);
        } catch (UiModel.UiValidationException e) {
            throw new CliValidationException("ui", e.getMessage(), e);
        } catch (Exception e) {
            throw new CliValidationException("ui",
                "EVL validation failed: " + e.getMessage(), e);
        }
    }
}
