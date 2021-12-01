package hu.blackbelt.judo.meta.ui.runtime;

import static hu.blackbelt.epsilon.runtime.execution.ExecutionContext.executionContextBuilder;
import static hu.blackbelt.epsilon.runtime.execution.contexts.EvlExecutionContext.evlExecutionContextBuilder;
import static hu.blackbelt.epsilon.runtime.execution.model.emf.WrappedEmfModelContext.wrappedEmfModelContextBuilder;
import static java.util.Collections.emptyList;
import static java.util.Collections.singletonMap;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Arrays;
import java.util.Collection;

import org.eclipse.epsilon.common.util.UriUtil;

import hu.blackbelt.epsilon.runtime.execution.ExecutionContext;
import hu.blackbelt.epsilon.runtime.execution.api.Log;
import hu.blackbelt.epsilon.runtime.execution.exceptions.EvlScriptExecutionException;
import hu.blackbelt.epsilon.runtime.execution.exceptions.ScriptExecutionException;
import hu.blackbelt.judo.meta.ui.runtime.UiModel.UiValidationException;

public class UiEpsilonValidator {
	
	public static void validateUi(Log log,
                                   UiModel uiModel,
                                   URI scriptRoot) throws ScriptExecutionException, URISyntaxException, UiValidationException
	{
		validateUi(log, uiModel, scriptRoot, emptyList(), emptyList());
	}
	
	public static void validateUi(Log log,
                                   UiModel uiModel,
                                   URI scriptRoot,
                                   Collection<String> expectedErrors,
                                   Collection<String> expectedWarnings) throws ScriptExecutionException, URISyntaxException, UiValidationException
	{		
		ExecutionContext executionContext = executionContextBuilder()
	            .log(log)
	            .resourceSet(uiModel.getResourceSet())
	            .metaModels(emptyList())
	            .modelContexts(Arrays.asList(
	                    wrappedEmfModelContextBuilder()
	                            .log(log)
	                            .name("UI")
	                            .validateModel(false)
	                            .resource(uiModel.getResource())
	                            .build()))
	            .injectContexts(singletonMap("uiUtils", new UiUtils()))
	            .build();
		
		 try {
	            // run the model / metadata loading
	            executionContext.load();

	            // Transformation script
	            executionContext.executeProgram(
	                    evlExecutionContextBuilder()
	                            .source(UriUtil.resolve("ui.evl", scriptRoot))
	                            .expectedErrors(expectedErrors)
	                            .expectedWarnings(expectedWarnings)
	                            .build());

	        } catch (EvlScriptExecutionException ex) {
	            log.error("EVL validation failed: " + ex.getMessage() +
	                    "\n  - unexpected errors: " + ex.getUnexpectedErrors() +
	                    "\n  - unexpected warnings: " + ex.getUnexpectedWarnings() +
	                    "\n  - missing errors: " + ex.getErrorsNotFound() +
	                    "\n  - missing warnings: " + ex.getWarningsNotFound());
	            throw new UiModel.UiValidationException(uiModel);
	        } finally {
	            executionContext.commit();
	            try {
	                executionContext.close();
	            } catch (Exception e) {}
	        }
	}
	
	public static URI calculateUiValidationScriptURI() throws URISyntaxException {
        URI uiRoot = UiModel.class.getProtectionDomain().getCodeSource().getLocation().toURI();
        if (uiRoot.toString().endsWith(".jar")) {
            uiRoot = new URI("jar:" + uiRoot.toString() + "!/validations/");
        } else if (uiRoot.toString().startsWith("jar:bundle:")) {
            // bundle://37.0:0/validations/
            // jar:bundle://37.0:0/!/validations/ui.evl
            uiRoot = new URI(uiRoot.toString().substring(4, uiRoot.toString().indexOf("!")) + "validations/");
        } else {
            uiRoot = new URI(uiRoot.toString() + "/validations/");
        }
        return uiRoot;

    }

}
