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
import org.slf4j.Logger;
import hu.blackbelt.epsilon.runtime.execution.exceptions.EvlScriptExecutionException;
import hu.blackbelt.epsilon.runtime.execution.impl.BufferedSlf4jLogger;
import hu.blackbelt.judo.meta.ui.*;
import hu.blackbelt.judo.meta.ui.data.*;
import hu.blackbelt.judo.meta.ui.support.UiModelResourceSupport;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.common.util.URI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.Collection;

import static hu.blackbelt.judo.meta.ui.data.util.builder.DataBuilders.*;
import static hu.blackbelt.judo.meta.ui.support.UiModelResourceSupport.uiModelResourceSupportBuilder;
import static hu.blackbelt.judo.meta.ui.util.builder.UiBuilders.*;

@Slf4j
public class UiValidationTest {

    UiModelResourceSupport uiModelSupport;

    private final String createdSourceModelName = "urn:Ui.model";

    private UiModel uiModel;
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

    private void runEpsilon (Collection<String> expectedErrors, Collection<String> expectedWarnings) throws Exception {
        try (BufferedSlf4jLogger bufferedLog = new BufferedSlf4jLogger(log)) {
            // TODO JNG-3508
            // uiModel.saveUiModel(uiSaveArgumentsBuilder().file(new File("target/test-classes", uiModel.getName() + "-ui.model")));
            UiValidator.validateUi(bufferedLog,
                    uiModel,
                    expectedErrors,
                    expectedWarnings, false);
        }
    }

    @Test
    void testFloatingButtonGroupOnTableProducesError() throws Exception {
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

        runEpsilon(ImmutableList.of(
                        "FloatingOnlyOnContainerActionButtonGroups|Floating Button Group APP::page1::testTable::floatingOnTable is only valid on Container action button groups, not on Table or Link."
                ),
                ImmutableList.of());
    }

    @Test
    void testFloatingButtonGroupOnLinkProducesError() throws Exception {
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

        runEpsilon(ImmutableList.of(
                        "FloatingOnlyOnContainerActionButtonGroups|Floating Button Group APP::page2::testLink::floatingOnLink is only valid on Container action button groups, not on Table or Link."
                ),
                ImmutableList.of());
    }

    @Test
    void testFloatingButtonGroupNonCornerPositionProducesWarning() throws Exception {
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

        runEpsilon(ImmutableList.of(),
                ImmutableList.of(
                        "AlignmentMustBeCornerForFab|Floating Button Group APP::page3::floatingCenter has a non-corner alignment. It will default to BOTTOM_RIGHT."
                ));
    }

    @Test
    @Disabled("TODO: When small table fixed")
    void testSmallTables() throws Exception {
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

        runEpsilon(ImmutableList.of(
                        "SmallTableApplicable|Small Tables are only supported for non-access aggregation relations of table: APP::pageFlex1::accessTable",
                        "SmallTableApplicable|Small Tables are only supported for non-access aggregation relations of table: APP::pageFlex2::relationTable"
                ),
                ImmutableList.of());
    }
}
