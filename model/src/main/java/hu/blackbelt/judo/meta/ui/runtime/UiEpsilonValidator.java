package hu.blackbelt.judo.meta.ui.runtime;

/*-
 * #%L
 * Judo :: Ui :: Model :: Eclipse plugin
 * %%
 * Copyright (C) 2018 - 2022 BlackBelt Technology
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

import static hu.blackbelt.epsilon.runtime.execution.ExecutionContext.executionContextBuilder;
import static hu.blackbelt.epsilon.runtime.execution.contexts.EvlExecutionContext.evlExecutionContextBuilder;
import static hu.blackbelt.epsilon.runtime.execution.model.emf.WrappedEmfModelContext.wrappedEmfModelContextBuilder;
import static java.util.Collections.emptyList;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import org.eclipse.epsilon.common.util.UriUtil;

import hu.blackbelt.epsilon.runtime.execution.ExecutionContext;
import org.slf4j.Logger;
import hu.blackbelt.epsilon.runtime.execution.exceptions.EvlScriptExecutionException;
import hu.blackbelt.epsilon.runtime.execution.exceptions.ScriptExecutionException;
import hu.blackbelt.judo.meta.ui.runtime.UiModel.UiValidationException;

public class UiEpsilonValidator {

    public static void validateUi(Logger log,
                                   UiModel uiModel,
                                   URI scriptRoot) throws ScriptExecutionException, URISyntaxException, UiValidationException
    {
        validateUi(log, uiModel, scriptRoot, false, emptyList(), emptyList(), false);
    }

    public static void validateUi(Logger log,
                                  UiModel uiModel,
                                  URI scriptRoot,
                                  boolean ignoreRootElementValidation
                                  ) throws ScriptExecutionException, URISyntaxException, UiValidationException
    {
        validateUi(log, uiModel, scriptRoot, ignoreRootElementValidation, emptyList(), emptyList(), false);
    }

    public static void validateUi(Logger log,
                                  UiModel uiModel,
                                  URI scriptRoot,
                                  Collection<String> expectedErrors,
                                  Collection<String> expectedWarnings) throws ScriptExecutionException, URISyntaxException, UiValidationException
    {
        validateUi(log, uiModel, scriptRoot, false, expectedErrors, expectedWarnings, false);

    }

    public static void validateUi(Logger log,
                                   UiModel uiModel,
                                   URI scriptRoot,
                                   boolean ignoreRootElementValidation,
                                   Collection<String> expectedErrors,
                                   Collection<String> expectedWarnings, boolean useCache) throws ScriptExecutionException, URISyntaxException, UiValidationException
    {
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
                                .useCache(useCache)
                                .resource(uiModel.getResource())
                                .build()))
                .injectContexts(contextValues)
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
