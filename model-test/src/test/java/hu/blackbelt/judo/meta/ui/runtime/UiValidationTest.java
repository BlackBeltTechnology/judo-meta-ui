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
            UiEpsilonValidator.validateUi(bufferedLog,
                    uiModel,
                    UiEpsilonValidator.calculateUiValidationScriptURI(),
                    expectedErrors,
                    expectedWarnings);
        } catch (EvlScriptExecutionException ex) {
            log.error("EVL failed", ex);
            log.error("\u001B[31m - expected errors: {}\u001B[0m", expectedErrors);
            log.error("\u001B[31m - unexpected errors: {}\u001B[0m", ex.getUnexpectedErrors());
            log.error("\u001B[31m - errors not found: {}\u001B[0m", ex.getErrorsNotFound());
            log.error("\u001B[33m - expected warnings: {}\u001B[0m", expectedWarnings);
            log.error("\u001B[33m - unexpected warnings: {}\u001B[0m", ex.getUnexpectedWarnings());
            log.error("\u001B[33m - warnings not found: {}\u001B[0m", ex.getWarningsNotFound());
            throw ex;
        }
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
