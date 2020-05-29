package hu.blackbelt.judo.meta.ui.runtime;

import hu.blackbelt.judo.meta.ui.support.UiModelResourceSupport;
import org.eclipse.emf.common.util.URI;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static hu.blackbelt.judo.meta.ui.support.UiModelResourceSupport.uiModelResourceSupportBuilder;

class UiExecutionContextTest {

    @Test
    @DisplayName("Create UI model with builder pattern")
    void testUiReflectiveCreated() throws Exception {

        String createdSourceModelName = "urn:ui.judo-meta-ui";

        UiModelResourceSupport uiModelSupport = uiModelResourceSupportBuilder()
                .uri(URI.createURI(createdSourceModelName))
                .build();

        // Build model here
    }
}
