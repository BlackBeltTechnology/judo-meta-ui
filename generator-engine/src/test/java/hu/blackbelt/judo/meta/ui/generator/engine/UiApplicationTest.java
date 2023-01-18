package hu.blackbelt.judo.meta.ui.generator.engine;

import com.google.common.collect.ImmutableMap;
import hu.blackbelt.epsilon.runtime.execution.api.Log;
import hu.blackbelt.epsilon.runtime.execution.impl.BufferedSlf4jLogger;
import hu.blackbelt.judo.generator.commons.TemplateHelperFinder;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.generator.engine.UiGenerator;
import hu.blackbelt.judo.meta.ui.generator.engine.UiGeneratorParameter;
import hu.blackbelt.judo.meta.ui.runtime.UiModel;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.junit.jupiter.api.*;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import static hu.blackbelt.judo.meta.ui.runtime.UiModel.LoadArguments.uiLoadArgumentsBuilder;
//import static hu.blackbelt.judo.meta.ui.support.UiModelResourceSupport.LoadArguments.uiLoadArgumentsBuilder;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.linesOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Slf4j
public class UiApplicationTest {

    public static final String TEST_OUTPUT = "test";
    public static final String BASE = "base";
    public static final String OVERRIDE = "override";
    public static final String SRC_TEST_MODEL_FILE = "src/test/resources/MultiPrincipalTest-ui.model";
    public static final String TEMPLATE_NAME = "test-project";

    private final String TEST_MODEL_NAME = "test";
    private final String TARGET_TEST_CLASSES = "target/test-classes";

    UiModel uiModel;

    String testName;
    Map<EObject, List<EObject>> resolvedTrace;

    @BeforeEach
    void setUp() throws IOException, UiModel.UiValidationException {

        uiModel = UiModel.loadUiModel(uiLoadArgumentsBuilder()
                .uri(URI.createFileURI(new File(SRC_TEST_MODEL_FILE).getAbsolutePath()))
                .name(TEST_MODEL_NAME)
                .build());
    }

    @Test
    void testCreateApplication() throws Exception {
        testName = "Test";

        File testOutput =  new File(TARGET_TEST_CLASSES, TEST_OUTPUT);

        LinkedHashMap uris = new LinkedHashMap();
        uris.put(new File(TARGET_TEST_CLASSES, BASE).toString(), new File(TARGET_TEST_CLASSES, BASE).toURI());
        uris.put(new File(TARGET_TEST_CLASSES, OVERRIDE).toString(), new File(TARGET_TEST_CLASSES, OVERRIDE).toURI());

        try (Log bufferedLog = new BufferedSlf4jLogger(log)) {
            UiGenerator.generateToDirectory(UiGeneratorParameter.uiGeneratorParameter()
                    .generatorContext(UiGenerator.createGeneratorContext(
                            UiGenerator.CreateGeneratorContextArgument.builder()
                                    .uiModel(uiModel)
                                    .descriptorName(TEMPLATE_NAME)
                                    .uris(uris)
                                    .helpers(TemplateHelperFinder.collectHelpersAsClass(this.getClass().getClassLoader()))
                                    .build()))
                    .log(bufferedLog)
                    .targetDirectoryResolver(() -> testOutput)
                    .applicationTargetDirectoryResolver(a -> testOutput)
                    .extraContextVariables(() -> ImmutableMap.of("extra", "extra"))
            );

        }


        final Optional<Application> application = allUi(Application.class)
                .findAny();
        assertTrue(application.isPresent());

        assertTrue(new File(testOutput, "multi_principal_test__user__user").isDirectory());
        assertTrue(new File(testOutput, "multi_principal_test__admin__admin").isDirectory());

        assertThat(linesOf(new File(testOutput, "multi_principal_test__admin__admin/actorToOverride"))).containsExactly(
                "DECORATED Name: MultiPrincipalTest::admin::Admin",
                "Extra: extra",
                "FQName: MultiPrincipalTest::admin::Admin",
                "PlainName: multiprincipaltest__admin__admin",
                "Plain FQ: multiprincipaltest__admin__admin",
                "Path FQ: multi_principal_test__admin__admin",
                "ModelName FQ: MultiPrincipalTest",
                "Package Name FQ: Admin"
        );

        assertThat(linesOf(new File(testOutput, "multi_principal_test__admin__admin/actorReplaced"))).containsExactly(
                "REPLACED",
                "Name: MultiPrincipalTest::admin::Admin",
                "FQName: MultiPrincipalTest::admin::Admin",
                "PlainName: multiprincipaltest__admin__admin",
                "Plain FQ: multiprincipaltest__admin__admin",
                "Path FQ: multi_principal_test__admin__admin",
                "ModelName FQ: MultiPrincipalTest",
                "Package Name FQ: Admin"
        );

        assertThat(!new File(testOutput, "multi_principal_test__admin__admin/actorToReplace").exists());

        assertThat(!new File(testOutput, "multi_principal_test__admin__admin/actorToDelete").exists());

    }

    static <T> Stream<T> asStream(Iterator<T> sourceIterator, boolean parallel) {
        Iterable<T> iterable = () -> sourceIterator;
        return StreamSupport.stream(iterable.spliterator(), parallel);
    }

    <T> Stream<T> allUi() {
        return asStream((Iterator<T>) uiModel.getResourceSet().getAllContents(), false);
    }

    private <T> Stream<T> allUi(final Class<T> clazz) {
        return allUi().filter(e -> clazz.isAssignableFrom(e.getClass())).map(e -> (T) e);
    }

}
/*
@Slf4j
public class UiApplicationTest {

    public static final String NORTHWIND_TEST = "northwind-test";
    public static final String OVERRIDE_1 = "override1";
    public static final String OVERRIDE_2 = "override2";
    private final String TEST_SOURCE_MODEL_NAME = "urn:test.judo-meta-ui";
    private final String TEST = "northwind";
    private final String TARGET_TEST_CLASSES = "target/test-classes";

    UiModel uiModel;

    String testName;
    Map<EObject, List<EObject>> resolvedTrace;

    @BeforeEach
    void setUp() {
        uiModel = buildUiModel().uri(org.eclipse.emf.common.util.URI.createURI(TEST_SOURCE_MODEL_NAME)).name(TEST).build();
    }

    @AfterEach
    void tearDown() throws Exception {
        uiModel.saveUiModel(uiSaveArgumentsBuilder().file(new File(TARGET_TEST_CLASSES, testName + "-ui.model")));
    }

    @Test
    void testCreateApplication() throws Exception {
        testName = "Northwind";

        uiModel = new Demo().fullDemo();
        File testOutput =  new File(TARGET_TEST_CLASSES, NORTHWIND_TEST);

        LinkedHashMap uris = new LinkedHashMap();
        uris.put(new File(TARGET_TEST_CLASSES, OVERRIDE_1).toString(), new File(TARGET_TEST_CLASSES, OVERRIDE_1).toURI());
        uris.put(new File(TARGET_TEST_CLASSES, OVERRIDE_2).toString(), new File(TARGET_TEST_CLASSES, OVERRIDE_2).toURI());

        try (Log bufferedLog = new BufferedSlf4jLogger(log)) {
            UiGenerator.generateToDirectory(UiGeneratorParameter.uiGeneratorParameter()
                            .generatorContext(UiGenerator.createGeneratorContext(
                                    UiGenerator.CreateGeneratorContextArgument.builder()
                                            .uiModel(uiModel)
                                            .descriptorName("test-project")
                                            .uris(uris)
                                            .helpers(TemplateHelperFinder.collectHelpersAsClass(this.getClass().getClassLoader()))
                                            .build()))
                            .log(bufferedLog)
                            .targetDirectoryResolver(() -> testOutput)
                            .actorTypeTargetDirectoryResolver( a -> testOutput)
                            .extraContextVariables(() -> ImmutableMap.of("extra", "extra"))
                    );
        }


        final Optional<ActorType> application = allUi(ActorType.class)
                .findAny();
        assertTrue(application.isPresent());

        assertTrue(new File(testOutput, "ExternalUser").isDirectory());
        assertTrue(new File(testOutput, "InternalUser").isDirectory());

        assertThat(linesOf(new File(testOutput, "InternalUser/actorname"))).containsExactly(
                "DECORATED Name: InternalUser",
                "Extra: extra",
                "FQName: demo::InternalUser",
                "PlainName: internaluser",
                "Plain FQ: demo__internaluser",
                "Path FQ: demo__internal_user",
                "ModelName FQ: Demo",
                "Package Name FQ: ",
                ""
        );

        assertThat(linesOf(new File(testOutput, "InternalUser/actornameOverride1"))).containsExactly(
                "Name: InternalUser",
                "FQName: demo::InternalUser",
                "PlainName: internaluser",
                "Plain FQ: demo__internaluser",
                "Path FQ: demo__internal_user",
                "ModelName FQ: Demo",
                "Package Name FQ: ",
                ""
        );

    }

    static <T> Stream<T> asStream(Iterator<T> sourceIterator, boolean parallel) {
        Iterable<T> iterable = () -> sourceIterator;
        return StreamSupport.stream(iterable.spliterator(), parallel);
    }

    <T> Stream<T> allUi() {
        return asStream((Iterator<T>) uiModel.getResourceSet().getAllContents(), false);
    }

    private <T> Stream<T> allUi(final Class<T> clazz) {
        return allUi().filter(e -> clazz.isAssignableFrom(e.getClass())).map(e -> (T) e);
    }

}
*/