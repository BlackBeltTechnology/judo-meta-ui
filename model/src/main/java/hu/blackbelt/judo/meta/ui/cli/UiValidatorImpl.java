package hu.blackbelt.judo.meta.ui.cli;

import org.slf4j.Logger;
import hu.blackbelt.judo.cli.api.ModelValidator;
import hu.blackbelt.judo.meta.ui.runtime.UiModel;
import hu.blackbelt.judo.meta.ui.runtime.UiValidator;

/**
 * UI validator implementation.
 * <p>
 * Implements {@link ModelValidator} from model-cli-api for type-safe validation.
 */
public class UiValidatorImpl implements ModelValidator {

    /**
     * Returns the model type identifier.
     *
     * @return "ui"
     */
    public String getModelType() {
        return "ui";
    }

    @Override
    public void validate(Logger logger, Object model) throws Exception {
        if (!(model instanceof UiModel)) {
            throw new IllegalArgumentException(
                "Expected UiModel but got: " + (model == null ? "null" : model.getClass().getName()));
        }
        UiValidator.validateUi(logger, (UiModel) model);
    }

    /**
     * Validates the UI model directly (type-safe convenience method).
     *
     * @param logger  the logger for validation messages
     * @param uiModel the UI model to validate
     * @throws Exception if validation fails
     */
    public void validateModel(Logger logger, UiModel uiModel) throws Exception {
        UiValidator.validateUi(logger, uiModel);
    }
}
