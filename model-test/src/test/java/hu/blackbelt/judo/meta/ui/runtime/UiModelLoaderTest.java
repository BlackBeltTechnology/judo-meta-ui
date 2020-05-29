package hu.blackbelt.judo.meta.ui.runtime;

import hu.blackbelt.judo.meta.ui.support.UiModelResourceSupport;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.util.Iterator;

import static hu.blackbelt.judo.meta.ui.runtime.UiModel.LoadArguments.uiLoadArgumentsBuilder;

@Disabled
public class UiModelLoaderTest {

    static Logger log = LoggerFactory.getLogger(UiModelLoaderTest.class);
	
    @Test
    @DisplayName("Load Ui Model")
    void loadUiModel() throws IOException, UiModel.UiValidationException {
        ResourceSet uiResourceSet = UiModelResourceSupport.createUiResourceSet();

        UiModel uiModel = UiModel.loadUiModel(uiLoadArgumentsBuilder()
                .resourceSet(uiResourceSet)
                .uri(URI.createFileURI(new File("target/test-classes/model/northwind-ui.model").getAbsolutePath()))
                .name("test")
                .build());

        for (Iterator<EObject> i = uiModel.getResourceSet().getResource(uiModel.getUri(), false).getAllContents(); i.hasNext(); ) {
            log.info(i.next().toString());
        }
    }
}
