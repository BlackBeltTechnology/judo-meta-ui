package hu.blackbelt.judo.meta.ui.runtime;

/*-
 * #%L
 * Judo :: Ui :: Model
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

import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.Button;
import hu.blackbelt.judo.meta.ui.PageContainer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

import static hu.blackbelt.judo.meta.ui.util.builder.UiBuilders.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link UiValidator#validateUiInJava} is what {@link UiValidator#validateUi} runs when the Epsilon executor is
 * absent (Zeta-only runtime). It must run the Java rules, not just compare empty result lists.
 */
class UiValidatorJavaFallbackTest {

    private static final Logger log = LoggerFactory.getLogger(UiValidatorJavaFallbackTest.class);

    private UiModel uiModel;

    @BeforeEach
    void setUp() {
        uiModel = UiModel.buildUiModel().name("fallback").build();
    }

    private void addValidApplication() {
        PageContainer container = newPageContainerBuilder().withName("page").withCol(12).withRow(1).build();
        Application app = newApplicationBuilder()
                .withName("APP")
                .withTheme(newThemeBuilder().build())
                .withPageContainers(container)
                .build();
        uiModel.addContent(app);
    }

    @Test
    void validModelPasses() throws Exception {
        addValidApplication();
        UiValidator.validateUiInJava(log, uiModel, null, null);
    }

    @Test
    void errorsAreReported() {
        addValidApplication();
        // ButtonHasLabelOrIcon: a button without label and icon
        Button button = newButtonBuilder().withName("noLabel").build();
        ((PageContainer) ((Application) uiModel.getResourceSet().getResources().get(0).getContents().get(0))
                .getPageContainers().get(0)).getChildren().add(button);

        UiValidationException e = assertThrows(UiValidationException.class,
                () -> UiValidator.validateUiInJava(log, uiModel, null, null));
        assertTrue(e.getMessage().contains("ButtonHasLabelOrIcon"), e.getMessage());
    }

    @Test
    void expectedErrorsAreMatched() throws Exception {
        addValidApplication();
        Button button = newButtonBuilder().withName("noLabel").build();
        ((PageContainer) ((Application) uiModel.getResourceSet().getResources().get(0).getContents().get(0))
                .getPageContainers().get(0)).getChildren().add(button);

        UiValidator.validateUiInJava(log, uiModel, List.of("ButtonHasLabelOrIcon"), null);
    }

    @Test
    void rootElementOutsideApplicationHonoursIgnoreFlag() throws Exception {
        addValidApplication();
        PageContainer orphan = newPageContainerBuilder().withName("orphan").withCol(12).withRow(1).build();
        uiModel.addContent(orphan);

        UiValidationException e = assertThrows(UiValidationException.class,
                () -> UiValidator.validateUiInJava(log, uiModel, null, null, false));
        assertTrue(e.getMessage().contains("NamedElementHaveToBeInApplication"), e.getMessage());

        UiValidator.validateUiInJava(log, uiModel, null, null, true);
    }
}
