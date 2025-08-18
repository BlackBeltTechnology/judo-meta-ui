package hu.blackbelt.judo.meta.ui.runtime;

import hu.blackbelt.epsilon.runtime.execution.ExecutionContext;
import hu.blackbelt.epsilon.runtime.execution.exceptions.EvlScriptExecutionException;
import hu.blackbelt.epsilon.runtime.execution.exceptions.ScriptExecutionException;
import org.eclipse.epsilon.common.util.UriUtil;
import org.slf4j.Logger;

import java.net.URISyntaxException;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import static hu.blackbelt.epsilon.runtime.execution.ExecutionContext.executionContextBuilder;
import static hu.blackbelt.epsilon.runtime.execution.contexts.EvlExecutionContext.evlExecutionContextBuilder;
import static hu.blackbelt.epsilon.runtime.execution.model.emf.WrappedEmfModelContext.wrappedEmfModelContextBuilder;
import static hu.blackbelt.judo.meta.ui.runtime.UiScriptUriProvider.calculateUiValidationScriptURI;
import static java.util.Collections.emptyList;

public class UiEpsilonValidatorExecutor implements UiValidatorExecutor {

    UiModel uiModel;
    Logger log;
    boolean ignoreRootElementValidation;

    public UiEpsilonValidatorExecutor() {
    }

    public void setSource(Logger log, UiModel uiModel, boolean ignoreRootElementValidation) {
        this.uiModel = uiModel;
        this.log = log;
        this.ignoreRootElementValidation = ignoreRootElementValidation;
    }

    public void execute(Collection<String> expectedErrors, Collection<String> expectedWarnings) throws UiModel.UiValidationException, UiValidationException {
        final Map<String, Object> injections = new HashMap<>();

        Map<String, Object> contextValues = new HashMap<>();
        contextValues.put("uiUtils", new UiUtils());
        contextValues.put("ignoreRootElementValidation", ignoreRootElementValidation);

        ExecutionContext executionContext = executionContextBuilder()
                .log(log)
                .resourceSet(uiModel.getResourceSet())
                .metaModels(emptyList())
                .modelContexts(Arrays.asList(
                        wrappedEmfModelContextBuilder()
                                .log(log)
                                .name("UI")
                                .validateModel(false)
                                .useCache(true)
                                .resource(uiModel.getResource())
                                .build()))
                .injectContexts(contextValues)
                .build();
        try {
            // run the model / metadata loading
            executionContext.load();

            // Transformation script
            executionContext
                    .executeProgram(evlExecutionContextBuilder()
                            .source(UriUtil.resolve("ui.evl", calculateUiValidationScriptURI()))
                            .parallel(true)
                            .expectedErrors(expectedErrors).expectedWarnings(expectedWarnings).build());

        } catch (URISyntaxException e) {
            throw new RuntimeException(e);
        } catch (ScriptExecutionException e) {
            if (e instanceof EvlScriptExecutionException evl) {
                throw new UiValidationException(UiValidator.format(evl.getUnexpectedErrors(), evl.getUnexpectedWarnings()));
            }
            throw new UiValidationException(e.getMessage());
        } finally {
            executionContext.commit();
            try {
                executionContext.close();
            } catch (Exception e) {
            }
        }


//        try {
//            // run the model / metadata loading
//            executionContext.load();
//
//            // Transformation script
//            executionContext.executeProgram(
//                    evlExecutionContextBuilder()
//                            .source(UriUtil.resolve("ui.evl", scriptRoot))
//                            .expectedErrors(expectedErrors)
//                            .expectedWarnings(expectedWarnings)
//                            .build());
//
//        } catch (EvlScriptExecutionException ex) {
//            log.error("EVL validation failed: " + ex.getMessage() +
//                    "\n  - unexpected errors: " + ex.getUnexpectedErrors() +
//                    "\n  - unexpected warnings: " + ex.getUnexpectedWarnings() +
//                    "\n  - missing errors: " + ex.getErrorsNotFound() +
//                    "\n  - missing warnings: " + ex.getWarningsNotFound());
//            throw new UiModel.UiValidationException(uiModel);
//        } finally {
//            executionContext.commit();
//            try {
//                executionContext.close();
//            } catch (Exception e) {}
//        }
    }
}
