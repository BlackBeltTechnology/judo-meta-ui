package hu.blackbelt.judo.meta.ui.runtime;

import org.slf4j.Logger;

import java.util.Collection;

public interface UiValidatorExecutor {

    void setSource(Logger log, UiModel uiModel, boolean ignoreRootElementValidation);
    void execute(Collection<String> expectedErrors, Collection<String> expectedWarnings) throws UiValidationException, UiModel.UiValidationException;
}
