package hu.blackbelt.judo.meta.ui.runtime;

/*-
 * #%L
 * Judo :: Ui :: Model :: Test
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

import com.google.common.collect.ImmutableList;
import hu.blackbelt.epsilon.runtime.execution.ExecutionContext;
import hu.blackbelt.epsilon.runtime.execution.exceptions.EvlScriptExecutionException;
import hu.blackbelt.epsilon.runtime.execution.impl.BufferedSlf4jLogger;
import hu.blackbelt.judo.meta.ui.*;
import hu.blackbelt.judo.meta.ui.data.*;
import hu.blackbelt.judo.meta.ui.support.UiModelResourceSupport;
import hu.blackbelt.judo.meta.ui.validation.UiJavaValidator;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.common.util.URI;
import org.eclipse.epsilon.common.util.UriUtil;
import org.eclipse.epsilon.evl.execute.UnsatisfiedConstraint;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.*;

import static hu.blackbelt.epsilon.runtime.execution.ExecutionContext.executionContextBuilder;
import static hu.blackbelt.epsilon.runtime.execution.contexts.EvlExecutionContext.evlExecutionContextBuilder;
import static hu.blackbelt.epsilon.runtime.execution.model.emf.WrappedEmfModelContext.wrappedEmfModelContextBuilder;
import static hu.blackbelt.judo.meta.ui.data.util.builder.DataBuilders.*;
import static hu.blackbelt.judo.meta.ui.runtime.UiScriptUriProvider.calculateUiValidationScriptURI;
import static hu.blackbelt.judo.meta.ui.support.UiModelResourceSupport.uiModelResourceSupportBuilder;
import static hu.blackbelt.judo.meta.ui.util.builder.UiBuilders.*;
import static java.util.Collections.emptyList;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Validation tests for UI metamodel.
 * 
 * <p>Tests run with both EVL and Java validators using parameterized tests,
 * ensuring both produce identical results.</p>
 */
@Slf4j
public class UiValidationTest {

    /**
     * Validator type enum for parameterized tests.
     */
    public enum ValidatorType {
        EVL,
        JAVA
    }

    UiModelResourceSupport uiModelSupport;
    private final String createdSourceModelName = "urn:Ui.model";
    private UiModel uiModel;
    private ValidatorType validatorType;

    @BeforeEach
    void setUp() {
        uiModelSupport = uiModelResourceSupportBuilder()
                .uri(URI.createFileURI(createdSourceModelName))
                .build();

        uiModel = UiModel.buildUiModel()
                .uiModelResourceSupport(uiModelSupport)
                .name("test")
                .build();
    }

    /**
     * Run validation using the selected validator type.
     * 
     * @param expectedErrors expected error constraint names
     * @param expectedWarnings expected warning constraint names
     */
    private void runValidation(Collection<String> expectedErrors, Collection<String> expectedWarnings) throws Exception {
        if (validatorType == ValidatorType.JAVA) {
            runJavaValidation(expectedErrors, expectedWarnings);
        } else {
            runEvlValidation(expectedErrors, expectedWarnings);
        }
    }

    /**
     * Run EVL validation with constraint name matching.
     */
    private void runEvlValidation(Collection<String> expectedErrors, Collection<String> expectedWarnings) throws Exception {
        try (BufferedSlf4jLogger bufferedLog = new BufferedSlf4jLogger(log)) {
            Map<String, Object> contextValues = new HashMap<>();
            contextValues.put("uiUtils", new UiUtils());
            contextValues.put("ignoreRootElementValidation", false);

            ExecutionContext executionContext = executionContextBuilder()
                    .log(bufferedLog)
                    .resourceSet(uiModel.getResourceSet())
                    .metaModels(emptyList())
                    .modelContexts(Arrays.asList(
                            wrappedEmfModelContextBuilder()
                                    .log(bufferedLog)
                                    .name("UI")
                                    .validateModel(false)
                                    .useCache(true)
                                    .resource(uiModel.getResource())
                                    .build()))
                    .injectContexts(contextValues)
                    .build();

            Set<String> actualErrorNames = new HashSet<>();
            Set<String> actualWarningNames = new HashSet<>();

            try {
                executionContext.load();

                executionContext.executeProgram(
                        evlExecutionContextBuilder()
                                .source(UriUtil.resolve("ui.evl", calculateUiValidationScriptURI()))
                                .parallel(false)
                                .expectedErrors(Collections.emptyList())
                                .expectedWarnings(Collections.emptyList())
                                .build());

            } catch (EvlScriptExecutionException ex) {
                if (ex.getUnsatisfiedErrors() != null) {
                    for (UnsatisfiedConstraint uc : ex.getUnsatisfiedErrors()) {
                        actualErrorNames.add(uc.getConstraint().getName());
                    }
                }
                if (ex.getUnsatisfiedWarnings() != null) {
                    for (UnsatisfiedConstraint uc : ex.getUnsatisfiedWarnings()) {
                        actualWarningNames.add(uc.getConstraint().getName());
                    }
                }
            } finally {
                executionContext.commit();
                try {
                    executionContext.close();
                } catch (Exception e) {
                    // Ignore
                }
            }

            assertValidationResults(expectedErrors, expectedWarnings, actualErrorNames, actualWarningNames);
        }
    }

    /**
     * Run Java validation.
     */
    private void runJavaValidation(Collection<String> expectedErrors, Collection<String> expectedWarnings) throws Exception {
        UiJavaValidator.validateUi(log, uiModel, expectedErrors, expectedWarnings);
    }

    /**
     * Assert validation results match expectations.
     */
    private void assertValidationResults(
            Collection<String> expectedErrors,
            Collection<String> expectedWarnings,
            Set<String> actualErrors,
            Set<String> actualWarnings) {

        Set<String> expectedErrorSet = expectedErrors != null ? new HashSet<>(expectedErrors) : Collections.emptySet();
        Set<String> expectedWarningSet = expectedWarnings != null ? new HashSet<>(expectedWarnings) : Collections.emptySet();

        Set<String> unexpectedErrors = new HashSet<>(actualErrors);
        unexpectedErrors.removeAll(expectedErrorSet);

        Set<String> missingErrors = new HashSet<>(expectedErrorSet);
        missingErrors.removeAll(actualErrors);

        Set<String> missingWarnings = new HashSet<>(expectedWarningSet);
        missingWarnings.removeAll(actualWarnings);

        StringBuilder message = new StringBuilder();
        if (!unexpectedErrors.isEmpty()) {
            message.append("Unexpected errors: ").append(unexpectedErrors).append("\n");
        }
        if (!missingErrors.isEmpty()) {
            message.append("Expected errors not found: ").append(missingErrors).append("\n");
        }
        if (!missingWarnings.isEmpty()) {
            message.append("Expected warnings not found: ").append(missingWarnings).append("\n");
        }

        if (message.length() > 0) {
            message.append("\nActual errors: ").append(actualErrors);
            message.append("\nActual warnings: ").append(actualWarnings);
            fail(message.toString());
        }
    }

    @ParameterizedTest(name = "testFloatingButtonGroupOnTableProducesError [{0}]")
    @EnumSource(ValidatorType.class)
    void testFloatingButtonGroupOnTableProducesError(ValidatorType type) throws Exception {
        this.validatorType = type;

        ButtonGroup floatingOnTable = newButtonGroupBuilder().withName("floatingOnTable").withLabel("Actions").build();
        floatingOnTable.setIsFab(true);
        floatingOnTable.setAlignment(Alignment.BOTTOM_RIGHT);

        Table table = newTableBuilder().withName("testTable")
                .withColumns(newColumnBuilder().withName("col").withFormat("%s").withLabel("col").build())
                .withTableActionButtonGroup(floatingOnTable)
                .build();

        PageContainer pageContainer = newPageContainerBuilder().withName("page1").withCol(12).withRow(2).withDirection(Axis.HORIZONTAL).build();
        useFlex(pageContainer).withChildren(table).build();

        PageDefinition page = newPageDefinitionBuilder().withName("testPage").build();
        usePageDefinition(page).withContainer(pageContainer).build();

        Theme theme = newThemeBuilder().build();

        Application app = newApplicationBuilder()
                .withName("APP")
                .withTheme(theme)
                .withPages(page)
                .withPageContainers(pageContainer)
                .build();

        uiModel.addContent(app);

        runValidation(ImmutableList.of(
                        "FloatingOnlyOnContainerActionButtonGroups"
                ),
                ImmutableList.of());
    }

    @ParameterizedTest(name = "testFloatingButtonGroupOnLinkProducesError [{0}]")
    @EnumSource(ValidatorType.class)
    void testFloatingButtonGroupOnLinkProducesError(ValidatorType type) throws Exception {
        this.validatorType = type;

        ButtonGroup floatingOnLink = newButtonGroupBuilder().withName("floatingOnLink").withLabel("Actions").build();
        floatingOnLink.setIsFab(true);

        Link link = newLinkBuilder().withName("testLink")
                .withParts(newColumnBuilder().withName("col").withFormat("%s").withLabel("col").build())
                .withActionButtonGroup(floatingOnLink)
                .build();

        PageContainer pageContainer = newPageContainerBuilder().withName("page2").withCol(12).withRow(2).withDirection(Axis.HORIZONTAL).build();
        useFlex(pageContainer).withChildren(link).build();

        PageDefinition page = newPageDefinitionBuilder().withName("testPage2").build();
        usePageDefinition(page).withContainer(pageContainer).build();

        Theme theme = newThemeBuilder().build();

        Application app = newApplicationBuilder()
                .withName("APP")
                .withTheme(theme)
                .withPages(page)
                .withPageContainers(pageContainer)
                .build();

        uiModel.addContent(app);

        runValidation(ImmutableList.of(
                        "FloatingOnlyOnContainerActionButtonGroups"
                ),
                ImmutableList.of());
    }

    @ParameterizedTest(name = "testFloatingButtonGroupNonCornerPositionProducesWarning [{0}]")
    @EnumSource(ValidatorType.class)
    void testFloatingButtonGroupNonCornerPositionProducesWarning(ValidatorType type) throws Exception {
        this.validatorType = type;

        ButtonGroup floatingWithCenter = newButtonGroupBuilder().withName("floatingCenter").withLabel("Actions").build();
        floatingWithCenter.setIsFab(true);
        floatingWithCenter.setAlignment(Alignment.CENTER);

        PageContainer pageContainer = newPageContainerBuilder().withName("page3").withCol(12).withRow(2).withDirection(Axis.HORIZONTAL)
                .withActionButtonGroups(floatingWithCenter)
                .build();

        PageDefinition page = newPageDefinitionBuilder().withName("testPage3").build();
        usePageDefinition(page).withContainer(pageContainer).build();

        Theme theme = newThemeBuilder().build();

        Application app = newApplicationBuilder()
                .withName("APP")
                .withTheme(theme)
                .withPages(page)
                .withPageContainers(pageContainer)
                .build();

        uiModel.addContent(app);

        runValidation(ImmutableList.of(),
                ImmutableList.of(
                        "AlignmentMustBeCornerForFab"
                ));
    }

    @Test
    @Disabled("TODO: When small table fixed")
    void testSmallTables() throws Exception {
        validatorType = ValidatorType.EVL;
        
        StringType str = newStringTypeBuilder().withName("string").withMaxLength(8).build();
        AttributeType atr1 = newAttributeTypeBuilder().withName("atr1")
                .withDataType(str)
                .withMemberType(MemberType.STORED)
                .build();
        AttributeType atr2 = newAttributeTypeBuilder().withName("atr2")
                .withDataType(str)
                .withMemberType(MemberType.STORED)
                .build();
        AttributeType atr3 = newAttributeTypeBuilder().withName("atr3")
                .withDataType(str)
                .withMemberType(MemberType.STORED)
                .build();

        ClassType actor = newClassTypeBuilder().withName("Actor").withIsActor(true).build();
        ClassType class1 = newClassTypeBuilder().withName("class1").withAttributes(atr1).build();
        ClassType class2 = newClassTypeBuilder().withName("class2").withAttributes(atr2).build();
        ClassType class3 = newClassTypeBuilder().withName("class3").withAttributes(atr3).build();

        RelationType access = newRelationTypeBuilder().withName("access").withTarget(class1).withIsAccess(true).withIsCollection(true).build();
        RelationType associationRelation = newRelationTypeBuilder().withName("relation").withTarget(class2).withRelationKind(RelationKind.ASSOCIATION).withIsCollection(true).build();
        RelationType aggregationRelation = newRelationTypeBuilder().withName("aggregationRelation").withTarget(class3).withRelationKind(RelationKind.AGGREGATION).withIsCollection(true).build();

        Table accessTable = newTableBuilder().withName("accessTable").withColumns(
                        newColumnBuilder().withName("col").withFormat("%s").withLabel("col").withAttributeType(atr1).build()
                )
                .withDataElement(access)
                .withIsSmallTable(true)
                .build();
        Table associationRelationTable = newTableBuilder().withName("relationTable").withColumns(
                        newColumnBuilder().withName("col").withFormat("%s").withLabel("col").withAttributeType(atr2).build()
                )
                .withDataElement(associationRelation)
                .withIsSmallTable(true)
                .build();
        Table aggregationRelationTable = newTableBuilder().withName("aggregationRelationTable").withColumns(
                        newColumnBuilder().withName("col").withFormat("%s").withLabel("col").withAttributeType(atr3).build()
                )
                .withDataElement(aggregationRelation)
                .withIsSmallTable(true)
                .build();

        PageDefinition accessPage = newPageDefinitionBuilder().withName("accessPage").withDataElement(access).build();
        PageContainer accessPageContainer = newPageContainerBuilder().withName("pageFlex1").withCol(12).withRow(2).withDirection(Axis.HORIZONTAL).build();

        PageDefinition associationRelationPage = newPageDefinitionBuilder().withName("relationPage").withDataElement(access).build();
        PageContainer associationRelationPageContainer = newPageContainerBuilder().withName("pageFlex2").withCol(12).withRow(2).withDirection(Axis.HORIZONTAL).build();

        PageDefinition aggregationRelationPage = newPageDefinitionBuilder().withName("aggregationRelationPage").withDataElement(aggregationRelation).build();
        PageContainer aggregationRelationPageContainer = newPageContainerBuilder().withName("pageFlex3").withCol(12).withRow(2).withDirection(Axis.HORIZONTAL).build();

        useFlex(accessPageContainer).withChildren(accessTable).build();
        useFlex(associationRelationPageContainer).withChildren(associationRelationTable).build();
        useFlex(aggregationRelationPageContainer).withChildren(aggregationRelationTable).build();

        useClassType(actor).withRelations(access).build();
        useClassType(class2).withRelations(associationRelation).build();
        useClassType(class3).withRelations(aggregationRelation).build();

        usePageDefinition(accessPage)
                .withDataElement(access)
                .withContainer(accessPageContainer)
                .build();
        usePageDefinition(associationRelationPage)
                .withDataElement(associationRelation)
                .withContainer(associationRelationPageContainer)
                .build();
        usePageDefinition(aggregationRelationPage)
                .withDataElement(associationRelation)
                .withContainer(aggregationRelationPageContainer)
                .build();

        Theme theme = newThemeBuilder().build();

        Application app = newApplicationBuilder()
                .withName("APP")
                .withTheme(theme)
                .withDataTypes(str)
                .withDataElements(actor, class1, class2, class3)
                .withActor(actor)
                .withPages(accessPage, associationRelationPage, aggregationRelationPage)
                .withPageContainers(accessPageContainer, associationRelationPageContainer, aggregationRelationPageContainer)
                .build();

        uiModel.addContent(app);

        runValidation(
                ImmutableList.of("SmallTableApplicable", "SmallTableApplicable"),
                ImmutableList.of());
    }

    // ===== Parameterized Validation Tests =====

    @ParameterizedTest(name = "testButtonHasLabelOrIcon [{0}]")
    @EnumSource(ValidatorType.class)
    void testButtonHasLabelOrIcon(ValidatorType type) throws Exception {
        this.validatorType = type;

        Button invalidButton = newButtonBuilder().withName("InvalidButton").build();

        PageContainer container = newPageContainerBuilder()
                .withName("Container")
                .withChildren(invalidButton)
                .build();

        Application app = newApplicationBuilder()
                .withName("APP")
                .withPageContainers(container)
                .build();

        uiModel.addContent(app);

        runValidation(
                ImmutableList.of("ButtonHasLabelOrIcon"),
                ImmutableList.of()
        );
    }

    @ParameterizedTest(name = "testButtonWithLabelIsValid [{0}]")
    @EnumSource(ValidatorType.class)
    void testButtonWithLabelIsValid(ValidatorType type) throws Exception {
        this.validatorType = type;

        Button validButton = newButtonBuilder().withName("ValidButton").withLabel("Click me").build();

        PageContainer container = newPageContainerBuilder()
                .withName("Container")
                .withChildren(validButton)
                .build();

        Application app = newApplicationBuilder()
                .withName("APP")
                .withPageContainers(container)
                .build();

        uiModel.addContent(app);

        runValidation(
                ImmutableList.of(),
                ImmutableList.of()
        );
    }

    @ParameterizedTest(name = "testButtonGroupHasLabelOrIcon [{0}]")
    @EnumSource(ValidatorType.class)
    void testButtonGroupHasLabelOrIcon(ValidatorType type) throws Exception {
        this.validatorType = type;

        Button btn1 = newButtonBuilder().withName("Btn1").withLabel("B1").build();
        Button btn2 = newButtonBuilder().withName("Btn2").withLabel("B2").build();
        Button btn3 = newButtonBuilder().withName("Btn3").withLabel("B3").build();

        ButtonGroup invalidGroup = newButtonGroupBuilder()
                .withName("InvalidGroup")
                .withButtons(btn1, btn2, btn3)
                .withFeaturedActions(1)
                .build();

        PageContainer container = newPageContainerBuilder()
                .withName("Container")
                .withChildren(invalidGroup)
                .build();

        Application app = newApplicationBuilder()
                .withName("APP")
                .withPageContainers(container)
                .build();

        uiModel.addContent(app);

        runValidation(
                ImmutableList.of("ButtonGroupHasLabelOrIcon"),
                ImmutableList.of()
        );
    }

    @ParameterizedTest(name = "testColumnHasLabel [{0}]")
    @EnumSource(ValidatorType.class)
    void testColumnHasLabel(ValidatorType type) throws Exception {
        this.validatorType = type;

        StringType str = newStringTypeBuilder().withName("string").withMaxLength(100).build();

        Column invalidColumn = newColumnBuilder()
                .withName("InvalidColumn")
                .withFormat("%s")
                .build();

        Table table = newTableBuilder()
                .withName("TestTable")
                .withColumns(invalidColumn)
                .build();

        PageContainer container = newPageContainerBuilder()
                .withName("Container")
                .withChildren(table)
                .build();

        Application app = newApplicationBuilder()
                .withName("APP")
                .withDataTypes(str)
                .withPageContainers(container)
                .build();

        uiModel.addContent(app);

        runValidation(
                ImmutableList.of("ColumnHasLabel"),
                ImmutableList.of()
        );
    }

    @ParameterizedTest(name = "testIconImageHasIcon [{0}]")
    @EnumSource(ValidatorType.class)
    void testIconImageHasIcon(ValidatorType type) throws Exception {
        this.validatorType = type;

        IconImage invalidIconImage = newIconImageBuilder()
                .withName("InvalidIconImage")
                .build();

        PageContainer container = newPageContainerBuilder()
                .withName("Container")
                .withChildren(invalidIconImage)
                .build();

        Application app = newApplicationBuilder()
                .withName("APP")
                .withPageContainers(container)
                .build();

        uiModel.addContent(app);

        runValidation(
                ImmutableList.of("IconImageHasIcon"),
                ImmutableList.of()
        );
    }

    @ParameterizedTest(name = "testLabelHasLabelOrIcon [{0}]")
    @EnumSource(ValidatorType.class)
    void testLabelHasLabelOrIcon(ValidatorType type) throws Exception {
        this.validatorType = type;

        Label invalidLabel = newLabelBuilder()
                .withName("InvalidLabel")
                .build();

        PageContainer container = newPageContainerBuilder()
                .withName("Container")
                .withChildren(invalidLabel)
                .build();

        Application app = newApplicationBuilder()
                .withName("APP")
                .withPageContainers(container)
                .build();

        uiModel.addContent(app);

        runValidation(
                ImmutableList.of("LabelHasLabelOrIcon"),
                ImmutableList.of()
        );
    }

    @ParameterizedTest(name = "testNavigationItemHasLabelOrIcon [{0}]")
    @EnumSource(ValidatorType.class)
    void testNavigationItemHasLabelOrIcon(ValidatorType type) throws Exception {
        this.validatorType = type;

        ClassType actor = newClassTypeBuilder().withName("Actor").withIsActor(true).build();

        NavigationItem invalidNavItem = newNavigationItemBuilder()
                .withName("InvalidNavItem")
                .build();

        NavigationController navController = newNavigationControllerBuilder()
                .withName("NavController")
                .withItems(invalidNavItem)
                .build();

        Application app = newApplicationBuilder()
                .withName("APP")
                .withDataElements(actor)
                .withActor(actor)
                .withNavigationController(navController)
                .build();

        uiModel.addContent(app);

        runValidation(
                ImmutableList.of("NavigationItemHasLabelOrIcon"),
                ImmutableList.of()
        );
    }

    @ParameterizedTest(name = "testTabElementIsFlex [{0}]")
    @EnumSource(ValidatorType.class)
    void testTabElementIsFlex(ValidatorType type) throws Exception {
        this.validatorType = type;

        Button notFlex = newButtonBuilder().withName("NotFlex").withLabel("Button").build();

        Tab invalidTab = newTabBuilder()
                .withName("InvalidTab")
                .withElement(notFlex)
                .build();

        TabController tabController = newTabControllerBuilder()
                .withName("TabController")
                .withTabs(invalidTab)
                .build();

        PageContainer container = newPageContainerBuilder()
                .withName("Container")
                .withChildren(tabController)
                .build();

        Application app = newApplicationBuilder()
                .withName("APP")
                .withPageContainers(container)
                .build();

        uiModel.addContent(app);

        runValidation(
                ImmutableList.of("TabElementIsFlex"),
                ImmutableList.of()
        );
    }

    @ParameterizedTest(name = "testTabElementHasLabelOrIcon [{0}]")
    @EnumSource(ValidatorType.class)
    void testTabElementHasLabelOrIcon(ValidatorType type) throws Exception {
        this.validatorType = type;

        Flex flexWithoutLabel = newFlexBuilder()
                .withName("FlexWithoutLabel")
                .build();

        Tab invalidTab = newTabBuilder()
                .withName("InvalidTab")
                .withElement(flexWithoutLabel)
                .build();

        TabController tabController = newTabControllerBuilder()
                .withName("TabController")
                .withTabs(invalidTab)
                .build();

        PageContainer container = newPageContainerBuilder()
                .withName("Container")
                .withChildren(tabController)
                .build();

        Application app = newApplicationBuilder()
                .withName("APP")
                .withPageContainers(container)
                .build();

        uiModel.addContent(app);

        runValidation(
                ImmutableList.of("TabElementHasLabelOrIcon"),
                ImmutableList.of()
        );
    }

    @ParameterizedTest(name = "testNamedElementIsUniqueInItsContainer [{0}]")
    @EnumSource(ValidatorType.class)
    void testNamedElementIsUniqueInItsContainer(ValidatorType type) throws Exception {
        this.validatorType = type;

        Button button1 = newButtonBuilder().withName("DuplicateButton").withLabel("Label1").build();
        Button button2 = newButtonBuilder().withName("duplicatebutton").withLabel("Label2").build();

        PageContainer container = newPageContainerBuilder()
                .withName("Container")
                .withChildren(button1, button2)
                .build();

        Application app = newApplicationBuilder()
                .withName("APP")
                .withPageContainers(container)
                .build();

        uiModel.addContent(app);

        runValidation(
                ImmutableList.of("NamedElementIsUniqueInItsContainer"),
                ImmutableList.of()
        );
    }

    @ParameterizedTest(name = "testNamedElementHaveToBeInApplication [{0}]")
    @EnumSource(ValidatorType.class)
    void testNamedElementHaveToBeInApplication(ValidatorType type) throws Exception {
        this.validatorType = type;

        Button orphanButton = newButtonBuilder().withName("OrphanButton").withLabel("Label").build();

        uiModel.addContent(orphanButton);

        runValidation(
                ImmutableList.of("NamedElementHaveToBeInApplication"),
                ImmutableList.of()
        );
    }
}
