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

import hu.blackbelt.epsilon.runtime.execution.api.Log;
import hu.blackbelt.epsilon.runtime.execution.exceptions.EvlScriptExecutionException;
import hu.blackbelt.epsilon.runtime.execution.impl.BufferedSlf4jLogger;
import hu.blackbelt.judo.meta.ui.*;
import hu.blackbelt.judo.meta.ui.data.*;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.common.util.EList;
import org.eclipse.emf.common.util.URI;
import org.junit.jupiter.api.*;

import java.util.Collections;
import java.util.Optional;

import static hu.blackbelt.judo.meta.ui.data.util.builder.DataBuilders.*;
import static hu.blackbelt.judo.meta.ui.util.builder.UiBuilders.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Slf4j
public class UiUtilTest {

    private final String createdSourceModelName = "urn:Ui.model";
    private UiModel uiModel;
    private final int rowHeight = 56;

    private void validateModel() throws Exception {
        try (Log bufferedLog = new BufferedSlf4jLogger(log)) {
            bufferedLog.info("UI diagnostics: " + uiModel.getDiagnosticsAsString());
            Assertions.assertTrue(uiModel.isValid());
            UiEpsilonValidator.validateUi(bufferedLog, uiModel, UiEpsilonValidator.calculateUiValidationScriptURI(),
                    Collections.emptyList(), Collections.emptyList());
        } catch (EvlScriptExecutionException ex) {
            log.error("EVL failed", ex);
            log.error("\u001B[31m - unexpected errors: {}\u001B[0m", ex.getUnexpectedErrors());
            log.error("\u001B[33m - unexpected warnings: {}\u001B[0m", ex.getUnexpectedWarnings());
        }
    }
    
    @BeforeEach
    void setUp() {
        uiModel = UiModel.buildUiModel().uri(URI.createURI(createdSourceModelName)).name("test").build();
    }

    @Test
    void testOrganizeElementsThreeLevels() throws Exception {

        ClassType actor = newClassTypeBuilder()
                .withName("Actor")
                .withIsActor(true)
                .build();
        ClassType type = newClassTypeBuilder()
                .withName("Type")
                .withIsActor(true)
                .build();
        RelationType relation = newRelationTypeBuilder()
                .withName("types")
                .withIsCollection(true)
                .withMemberType(MemberType.ACCESS)
                .withTarget(type)
                .build();
        useClassType(actor).withRelations(relation).build();
        
        //2*12 horizontal in 1*8 page
        LayoutType layoutType = newLayoutTypeBuilder()
                .withName("test")
                .withCols(8)
                .withOriginal(true)
                .build();
        PageDefinition page = newPageDefinitionBuilder()
                .withName("page")
                .withDataElement(relation)
                .withPageType(PageType.VIEW)
                .build();

        PageContainer pageContainer = newPageContainerBuilder()
                .withLayoutType(layoutType)
                .withName("pageFlex")
                .withCol(12)
                .withRow(2)
                .withDirection(Axis.HORIZONTAL)
                .build();

        usePageDefinition(page).withContainers(pageContainer).build();
        
        //3*6, 2*2, 4*8 vertical and horizontal children of pageFlex
        Flex pageFlexCh1 = newFlexBuilder()
                .withName("pageFlexCh1")
                .withCol(6)
                .withRow(3)
                .withDirection(Axis.HORIZONTAL)
                .build();
        Flex pageFlexCh2 = newFlexBuilder()
                .withName("pageFlexCh2")
                .withCol(2)
                .withRow(2)
                .withDirection(Axis.VERTICAL)
                .build();
        Flex pageFlexCh3 = newFlexBuilder()
                .withName("pageFlexCh3")
                .withCol(8)
                .withRow(4)
                .withDirection(Axis.HORIZONTAL)
                .build();
        
        useFlex(pageContainer).withChildren(pageFlexCh1,pageFlexCh2,pageFlexCh3).build();

        Application app = newApplicationBuilder().
                withName("APP")
                .withLayoutTypes(layoutType)
                .withDataElements(actor, type)
                .withActor(actor)
                .withPages(page)
                .withDashboard(page)
                .build();
        
        uiModel.addContent(app);

        validateModel();
        
        log.debug("Test model {} before organizing {}",uiModel.getName(),printElement(pageContainer));
        //organize invalid parent (first run)
        UiUtils.organizeElements(pageContainer, layoutType.getCols(), rowHeight);
        
        UiUtils.organizeApplication(app, "mobile", 4, rowHeight);
        UiUtils.organizeApplication(app, "tablet", 8, rowHeight);
        UiUtils.organizeApplication(app, "desktop", 12, rowHeight);
        
        log.debug("Test model {} after organizing {}",uiModel.getName(),printElement(pageContainer));
        
        assertEquals(7, pageContainer.getRow());
        assertEquals(8, pageContainer.getCol());
        
        assertEquals(4, page.getContainers().size());
        
        page.getContainers().stream().forEach(c -> {
            log.debug("Generated container {}: {}",c.getLayoutType().getName(),printElement(c));
        });
        
        double sumOfCols = pageContainer.getChildren().stream().map(c -> c.getCol()).mapToDouble(Double::valueOf).sum();
        double sumOfRows = pageContainer.getChildren().stream().map(c -> c.getRow()).mapToDouble(Double::valueOf).sum();
        
        assertTrue(sumOfCols <= pageContainer.getCol());
        assertTrue(sumOfRows <= pageContainer.getRow());
        
        assertEquals(7, pageContainer.getRow());
        assertEquals(8, pageContainer.getCol());
        
        sumOfCols = pageContainer.getChildren().stream().map(c -> c.getRow()).mapToDouble(Double::valueOf).sum();
        double maxRow = pageContainer.getChildren().stream().map(c -> c.getRow()).mapToDouble(Double::valueOf).max().orElse(pageContainer.getRow());
        assertTrue(sumOfCols <= pageContainer.getCol());
        assertTrue(maxRow <= pageContainer.getRow());
        
        assertEquals(1, pageContainer.getChildren().size());
        
        Optional<Flex> innerFlex = UiUtils.getAllContents(page, Flex.class).filter(f -> f.getName().equals(pageContainer.getName() + "#Inner")).findAny();
        assertTrue(innerFlex.isPresent());
        assertEquals(2, innerFlex.get().getChildren().size());
        assertEquals(innerFlex.get().getDirection(), Axis.VERTICAL);
        
        sumOfRows = innerFlex.get().getChildren().stream().map(c -> c.getRow()).mapToDouble(Double::valueOf).sum();
        double maxCol = innerFlex.get().getChildren().stream().map(c -> c.getCol()).mapToDouble(Double::valueOf).max().orElse(innerFlex.get().getRow());
        
        assertTrue(maxCol <= innerFlex.get().getCol());
        assertTrue(sumOfRows <= innerFlex.get().getRow());
        
        assertEquals(pageContainer.getName() + "#Group/1", innerFlex.get().getChildren().get(0).getName());
        assertEquals(pageContainer.getName() + "#Group/2", innerFlex.get().getChildren().get(1).getName());
        
        Flex group1 = (Flex) innerFlex.get().getChildren().get(0);
        Flex group2 = (Flex) innerFlex.get().getChildren().get(1);
        
        assertEquals(2, group1.getChildren().size());
        assertEquals(1, group2.getChildren().size());
        
        assertEquals(pageFlexCh1, group1.getChildren().get(0));
        assertEquals(pageFlexCh2, group1.getChildren().get(1));
        assertEquals(pageFlexCh3, group2.getChildren().get(0));

        log.debug("Test organized model {} before second organizing {}",uiModel.getName(),printElement(pageContainer));
        //organize organized parent (second run)
        UiUtils.organizeElements(pageContainer, layoutType.getCols(), rowHeight);

        UiUtils.organizeApplication(app, "mobile", 4, rowHeight);
        UiUtils.organizeApplication(app, "tablet", 8, rowHeight);
        UiUtils.organizeApplication(app, "desktop", 12, rowHeight);
        
        log.debug("Test organized model {} after second organizing {}",uiModel.getName(),printElement(pageContainer));

        assertEquals(4, page.getContainers().size());
        
        assertEquals(7, pageContainer.getRow());
        assertEquals(8, pageContainer.getCol());
        
        sumOfCols = pageContainer.getChildren().stream().map(c -> c.getCol()).mapToDouble(Double::valueOf).sum();
        sumOfRows = pageContainer.getChildren().stream().map(c -> c.getRow()).mapToDouble(Double::valueOf).sum();
        
        assertTrue(sumOfCols <= pageContainer.getCol());
        assertTrue(sumOfRows <= pageContainer.getRow());
        
        assertEquals(7, pageContainer.getRow());
        assertEquals(8, pageContainer.getCol());
        
        sumOfCols = pageContainer.getChildren().stream().map(c -> c.getCol()).mapToDouble(Double::valueOf).sum();
        maxRow = pageContainer.getChildren().stream().map(c -> c.getRow()).mapToDouble(Double::valueOf).max().orElse(pageContainer.getRow());
        assertTrue(sumOfCols <= pageContainer.getCol());
        assertTrue(maxRow <= pageContainer.getRow());
        
        assertEquals(1, pageContainer.getChildren().size());
        
        innerFlex = UiUtils.getAllContents(page, Flex.class).filter(f -> f.getName().equals(pageContainer.getName() + "#Inner")).findAny();
        assertTrue(innerFlex.isPresent());
        
        sumOfRows = innerFlex.get().getChildren().stream().map(c -> c.getRow()).mapToDouble(Double::valueOf).sum();
        maxCol = innerFlex.get().getChildren().stream().map(c -> c.getCol()).mapToDouble(Double::valueOf).max().orElse(innerFlex.get().getRow());
        
        assertTrue(maxCol <= innerFlex.get().getCol());
        assertTrue(sumOfRows <= innerFlex.get().getRow());
        
        assertTrue(sumOfCols <= innerFlex.get().getCol());
        assertTrue(sumOfRows <= innerFlex.get().getRow());
        
        assertEquals(pageContainer.getName() + "#Group/1", innerFlex.get().getChildren().get(0).getName());
        assertEquals(pageContainer.getName() + "#Group/2", innerFlex.get().getChildren().get(1).getName());
        
        group1 = (Flex) innerFlex.get().getChildren().get(0);
        group2 = (Flex) innerFlex.get().getChildren().get(1);
        
        assertEquals(2, group1.getChildren().size());
        assertEquals(1, group2.getChildren().size());
        
        assertEquals(pageFlexCh1, group1.getChildren().get(0));
        assertEquals(pageFlexCh2, group1.getChildren().get(1));
        assertEquals(pageFlexCh3, group2.getChildren().get(0));
    }
    
    @Test
    void testOrganizeElementsFourLevels() throws Exception {
        
        ClassType actor = newClassTypeBuilder()
                .withName("Actor")
                .withIsActor(true)
                .build();
        ClassType type = newClassTypeBuilder()
                .withName("Type")
                .withIsActor(true)
                .build();
        RelationType relation = newRelationTypeBuilder()
                .withName("types")
                .withIsCollection(true)
                .withMemberType(MemberType.ACCESS)
                .withTarget(type)
                .build();
        useClassType(actor).withRelations(relation).build();
        
        //2*12 horizontal in 1*8 page
        LayoutType layoutType = newLayoutTypeBuilder()
                .withName("test")
                .withCols(8)
                .withOriginal(true)
                .build();

        PageDefinition page = newPageDefinitionBuilder()
                .withName("page")
                .withActions(newSaveCreateActionBuilder()
                                    .withDataElement(relation)
                                    .withLabel("save")
                                    .withName("save")
                                    .build(),
                           newBackActionBuilder()
                                   .withDataElement(relation)
                                   .withLabel("back")
                                   .withName("back")
                                   .build())
                .withDataElement(relation)
                .withPageType(PageType.VIEW)
                .build();
        PageContainer pageContainer = newPageContainerBuilder()
                .withLayoutType(layoutType)
                .withName("pageFlex")
                .withCol(12)
                .withRow(2)
                .withDirection(Axis.HORIZONTAL)
                .build();
        
        usePageDefinition(page).withContainers(pageContainer).build();

        //3*6, 2*2, 4*8 vertical and horizontal children of pageFlex
        Flex pageFlexCh1 = newFlexBuilder()
                .withName("pageFlexCh1")
                .withCol(6)
                .withRow(3)
                .withDirection(Axis.HORIZONTAL)
                .build();
        Flex pageFlexCh2 = newFlexBuilder()
                .withName("pageFlexCh2")
                .withCol(2)
                .withRow(2)
                .withDirection(Axis.VERTICAL)
                .build();
        Flex pageFlexCh3 = newFlexBuilder()
                .withName("pageFlexCh3")
                .withCol(8)
                .withRow(4)
                .withDirection(Axis.HORIZONTAL)
                .build();
        
        useFlex(pageContainer).withChildren(pageFlexCh1,pageFlexCh2,pageFlexCh3).build();
        
        //child 1
        Text text1 = newTextBuilder()
                .withName("text1")
                .withRow(5)
                .withCol(8)
                .build();
        Divider divider1 = newDividerBuilder()
                .withName("divider1")
                .withRow(1)
                .withCol(12)
                .build();
        Text text2 = newTextBuilder()
                .withName("text2")
                .withRow(5)
                .withCol(8)
                .build();
        
        useFlex(pageFlexCh1).withChildren(text1,divider1,text2).build();
        
        //child 2
        Text text3 = newTextBuilder()
                .withName("text3")
                .withRow(5)
                .withCol(8)
                .build();
        Button button1 = newButtonBuilder()
                .withLabel("button")
                .withName("ok")
                .withDataElement(relation)
                .withAction(page.getActions().get(0))
                .withRow(2)
                .withCol(6)
                .build();
        Button button2 = newButtonBuilder()
                .withLabel("button")
                .withName("cancel")
                .withDataElement(relation)
                .withAction(page.getActions().get(1))
                .withRow(2)
                .withCol(6)
                .build();
        
        useFlex(pageFlexCh2).withChildren(text3,button1,button2).build();
        
        //child 3
        Formatted formatted1 = newFormattedBuilder()
                .withName("formatted1")
                .withFormat("format")
                .withRow(5)
                .withCol(10)
                .build();
        Spacer spacer = newSpacerBuilder()
                .withName("spacer")
                .withRow(5)
                .withCol(1)
                .build();
        Formatted formatted2 = newFormattedBuilder()
                .withName("formatted2")
                .withFormat("format")
                .withRow(5)
                .withCol(10)
                .build();
        
        useFlex(pageFlexCh3).withChildren(formatted1,spacer,formatted2).build();

        Application app = newApplicationBuilder()
                .withName("APP")
                .withLayoutTypes(layoutType)
                .withDataElements(actor, type)
                .withActor(actor)
                .withDataElements(actor)
                .withPages(page)
                .withDashboard(page)
                .build();

        uiModel.addContent(app);
        validateModel();
        
        log.debug("Test model {} before organizing {}",uiModel.getName(),printElement(pageContainer));
        //organize invalid parent (first run)
        UiUtils.organizeElements(pageContainer, layoutType.getCols(), rowHeight);

        UiUtils.organizeApplication(app, "mobile", 4, rowHeight);
        UiUtils.organizeApplication(app, "tablet", 8, rowHeight);
        UiUtils.organizeApplication(app, "desktop", 12, rowHeight);
        
        log.debug("Test model {} after organizing {}",uiModel.getName(),printElement(pageContainer));
        
        assertEquals(28, pageContainer.getRow());
        assertEquals(8, pageContainer.getCol());
        
        assertEquals(4, page.getContainers().size());
        
        page.getContainers().stream().forEach(c -> {
            log.debug("Generated container {}: {}",c.getLayoutType().getName(),printElement(c));
        });
        
        double sumOfCols = pageContainer.getChildren().stream().map(c -> c.getCol()).mapToDouble(Double::valueOf).sum();
        double sumOfRows = pageContainer.getChildren().stream().map(c -> c.getRow()).mapToDouble(Double::valueOf).sum();
        
        assertTrue(sumOfCols <= pageContainer.getCol());
        assertTrue(sumOfRows <= pageContainer.getRow());
        
        assertEquals(28, pageContainer.getRow());
        assertEquals(8, pageContainer.getCol());
        
        sumOfCols = pageContainer.getChildren().stream().map(c -> c.getCol()).mapToDouble(Double::valueOf).sum();
        double maxRow = pageContainer.getChildren().stream().map(c -> c.getRow()).mapToDouble(Double::valueOf).max().orElse(pageContainer.getRow());
        assertTrue(sumOfCols <= pageContainer.getCol());
        assertTrue(maxRow <= pageContainer.getRow());
        
        assertEquals(1, pageContainer.getChildren().size());
        
        Optional<Flex> innerFlex = UiUtils.getAllContents(page, Flex.class).filter(f -> f.getName().equals(pageContainer.getName() + "#Inner")).findAny();
        assertTrue(innerFlex.isPresent());
        assertEquals(2, innerFlex.get().getChildren().size());
        assertEquals(innerFlex.get().getDirection(), Axis.VERTICAL);
        
        sumOfRows = innerFlex.get().getChildren().stream().map(c -> c.getRow()).mapToDouble(Double::valueOf).sum();
        double maxCol = innerFlex.get().getChildren().stream().map(c -> c.getCol()).mapToDouble(Double::valueOf).max().orElse(innerFlex.get().getRow());
        
        assertTrue(maxCol <= innerFlex.get().getCol());
        assertTrue(sumOfRows <= innerFlex.get().getRow());
        
        assertEquals(pageContainer.getName() + "#Group/1", innerFlex.get().getChildren().get(0).getName());
        assertEquals(pageContainer.getName() + "#Group/2", innerFlex.get().getChildren().get(1).getName());
        
        Flex group1 = (Flex) innerFlex.get().getChildren().get(0);
        Flex group2 = (Flex) innerFlex.get().getChildren().get(1);
        
        assertEquals(2, group1.getChildren().size());
        assertEquals(1, group2.getChildren().size());
        
        Optional<Flex> innerFlex2 = UiUtils.getAllContents(page, Flex.class).filter(f -> f.getName().equals(pageFlexCh1.getName() + "#Inner")).findAny();
        assertTrue(innerFlex2.isPresent());
        assertEquals(3, innerFlex2.get().getChildren().size());
        assertEquals(innerFlex2.get().getDirection(), Axis.VERTICAL);
        
        sumOfRows = innerFlex2.get().getChildren().stream().map(c -> c.getRow()).mapToDouble(Double::valueOf).sum();
        maxCol = innerFlex2.get().getChildren().stream().map(c -> c.getCol()).mapToDouble(Double::valueOf).max().orElse(innerFlex2.get().getRow());
        
        assertTrue(maxCol <= innerFlex2.get().getCol());
        assertTrue(sumOfRows <= innerFlex2.get().getRow());
        
        innerFlex2.get().getChildren().stream().forEach(group -> {
            double sumOfChildrenCol = ((Container) group).getChildren().stream().map(c -> c.getCol()).mapToDouble(Double::valueOf).sum();
            double maxChildRow = ((Container) group).getChildren().stream().map(c -> c.getRow()).mapToDouble(Double::valueOf).max().orElse(group.getRow());
            assertTrue(sumOfChildrenCol <= group.getCol());
            assertTrue(maxChildRow <= group.getRow());
        });
        
        sumOfRows = pageFlexCh2.getChildren().stream().map(c -> c.getRow()).mapToDouble(Double::valueOf).sum();
        assertTrue(sumOfRows <= pageFlexCh2.getRow());
        
        Optional<Flex> innerFlex3 = UiUtils.getAllContents(page, Flex.class).filter(f -> f.getName().equals(pageFlexCh3.getName() + "#Inner")).findAny();
        assertTrue(innerFlex3.isPresent());
        assertEquals(3, innerFlex3.get().getChildren().size());
        assertEquals(innerFlex3.get().getDirection(), Axis.VERTICAL);
        
        sumOfRows = innerFlex3.get().getChildren().stream().map(c -> c.getRow()).mapToDouble(Double::valueOf).sum();
        maxCol = innerFlex3.get().getChildren().stream().map(c -> c.getCol()).mapToDouble(Double::valueOf).max().orElse(innerFlex2.get().getRow());
        
        assertTrue(maxCol <= innerFlex3.get().getCol());
        assertTrue(sumOfRows <= innerFlex3.get().getRow());
        
        innerFlex3.get().getChildren().stream().forEach(group -> {
            double sumOfChildrenCol = ((Container) group).getChildren().stream().map(c -> c.getCol()).mapToDouble(Double::valueOf).sum();
            double maxChildRow = ((Container) group).getChildren().stream().map(c -> c.getRow()).mapToDouble(Double::valueOf).max().orElse(group.getRow());
            assertTrue(sumOfChildrenCol <= group.getCol());
            assertTrue(maxChildRow <= group.getRow());
        });
        
        log.debug("Test model {} before organizing {}",uiModel.getName(),printElement(pageContainer));
        //organize organized parent (second run)
        //UiUtils.organizeElements(pageContainer, layoutType.getCols());

        UiUtils.organizeApplication(app, "mobile", 4, rowHeight);
        UiUtils.organizeApplication(app, "tablet", 8, rowHeight);
        UiUtils.organizeApplication(app, "desktop", 12, rowHeight);
        
        log.debug("Test model {} after organizing {}",uiModel.getName(),printElement(pageContainer));
        
        assertEquals(28, pageContainer.getRow());
        assertEquals(8, pageContainer.getCol());
        
        sumOfCols = pageContainer.getChildren().stream().map(c -> c.getCol()).mapToDouble(Double::valueOf).sum();
        sumOfRows = pageContainer.getChildren().stream().map(c -> c.getRow()).mapToDouble(Double::valueOf).sum();
        
        assertTrue(sumOfCols <= pageContainer.getCol());
        assertTrue(sumOfRows <= pageContainer.getRow());
        
        assertEquals(28, pageContainer.getRow());
        assertEquals(8, pageContainer.getCol());
        
        sumOfCols = pageContainer.getChildren().stream().map(c -> c.getCol()).mapToDouble(Double::valueOf).sum();
        maxRow = pageContainer.getChildren().stream().map(c -> c.getRow()).mapToDouble(Double::valueOf).max().orElse(pageContainer.getRow());
        assertTrue(sumOfCols <= pageContainer.getCol());
        assertTrue(maxRow <= pageContainer.getRow());
        
        assertEquals(1, pageContainer.getChildren().size());
        
        innerFlex = UiUtils.getAllContents(page, Flex.class).filter(f -> f.getName().equals(pageContainer.getName() + "#Inner")).findAny();
        assertTrue(innerFlex.isPresent());
        assertEquals(2, innerFlex.get().getChildren().size());
        assertEquals(innerFlex.get().getDirection(), Axis.VERTICAL);
        
        sumOfRows = innerFlex.get().getChildren().stream().map(c -> c.getRow()).mapToDouble(Double::valueOf).sum();
        maxCol = innerFlex.get().getChildren().stream().map(c -> c.getCol()).mapToDouble(Double::valueOf).max().orElse(innerFlex.get().getRow());
        
        assertTrue(maxCol <= innerFlex.get().getCol());
        assertTrue(sumOfRows <= innerFlex.get().getRow());
        
        assertEquals(pageContainer.getName() + "#Group/1", innerFlex.get().getChildren().get(0).getName());
        assertEquals(pageContainer.getName() + "#Group/2", innerFlex.get().getChildren().get(1).getName());
        
        group1 = (Flex) innerFlex.get().getChildren().get(0);
        group2 = (Flex) innerFlex.get().getChildren().get(1);
        
        assertEquals(2, group1.getChildren().size());
        assertEquals(1, group2.getChildren().size());
        
        innerFlex2 = UiUtils.getAllContents(page, Flex.class).filter(f -> f.getName().equals(pageFlexCh1.getName() + "#Inner")).findAny();
        assertTrue(innerFlex2.isPresent());
        assertEquals(3, innerFlex2.get().getChildren().size());
        assertEquals(innerFlex2.get().getDirection(), Axis.VERTICAL);
        
        sumOfRows = innerFlex2.get().getChildren().stream().map(c -> c.getRow()).mapToDouble(Double::valueOf).sum();
        maxCol = innerFlex2.get().getChildren().stream().map(c -> c.getCol()).mapToDouble(Double::valueOf).max().orElse(innerFlex2.get().getRow());
        
        assertTrue(maxCol <= innerFlex2.get().getCol());
        assertTrue(sumOfRows <= innerFlex2.get().getRow());
        
        innerFlex2.get().getChildren().stream().forEach(group -> {
            double sumOfChildrenCol = ((Container) group).getChildren().stream().map(c -> c.getCol()).mapToDouble(Double::valueOf).sum();
            double maxChildRow = ((Container) group).getChildren().stream().map(c -> c.getRow()).mapToDouble(Double::valueOf).max().orElse(group.getRow());
            assertTrue(sumOfChildrenCol <= group.getCol());
            assertTrue(maxChildRow <= group.getRow());
        });
        
        sumOfRows = pageFlexCh2.getChildren().stream().map(c -> c.getRow()).mapToDouble(Double::valueOf).sum();
        assertTrue(sumOfRows <= pageFlexCh2.getRow());
        
        innerFlex3 = UiUtils.getAllContents(page, Flex.class).filter(f -> f.getName().equals(pageFlexCh3.getName() + "#Inner")).findAny();
        assertTrue(innerFlex3.isPresent());
        assertEquals(3, innerFlex3.get().getChildren().size());
        assertEquals(innerFlex3.get().getDirection(), Axis.VERTICAL);
        
        sumOfRows = innerFlex3.get().getChildren().stream().map(c -> c.getRow()).mapToDouble(Double::valueOf).sum();
        maxCol = innerFlex3.get().getChildren().stream().map(c -> c.getCol()).mapToDouble(Double::valueOf).max().orElse(innerFlex2.get().getRow());
        
        assertTrue(maxCol <= innerFlex3.get().getCol());
        assertTrue(sumOfRows <= innerFlex3.get().getRow());
        
        innerFlex3.get().getChildren().stream().forEach(group -> {
            double sumOfChildrenCol = ((Container) group).getChildren().stream().map(c -> c.getCol()).mapToDouble(Double::valueOf).sum();
            double maxChildRow = ((Container) group).getChildren().stream().map(c -> c.getRow()).mapToDouble(Double::valueOf).max().orElse(group.getRow());
            assertTrue(sumOfChildrenCol <= group.getCol());
            assertTrue(maxChildRow <= group.getRow());
        });
    }
    
    @Test
    void testOrganizeElementsWithTabs() throws Exception {
        
        ClassType actor = newClassTypeBuilder()
                .withName("Actor")
                .withIsActor(true)
                .build();
        ClassType type = newClassTypeBuilder()
                .withName("Type")
                .withIsActor(true)
                .build();
        RelationType relation = newRelationTypeBuilder()
                .withName("types")
                .withIsCollection(true)
                .withMemberType(MemberType.ACCESS)
                .withTarget(type)
                .build();
        useClassType(actor).withRelations(relation).build();
        
        //2*12 horizontal in 1*8 page
        LayoutType layoutType = newLayoutTypeBuilder()
                .withName("test")
                .withCols(8)
                .withOriginal(true)
                .build();

        PageDefinition page = newPageDefinitionBuilder()
                .withName("page")
                .withDataElement(relation)
                .withPageType(PageType.VIEW)
                .build();
        PageContainer pageContainer = newPageContainerBuilder()
                .withLayoutType(layoutType)
                .withName("pageFlex")
                .withCol(12)
                .withRow(2)
                .withDirection(Axis.HORIZONTAL)
                .build();
        
        usePageDefinition(page).withContainers(pageContainer).build();
        
        //3*6, 2*2, 4*8 vertical and horizontal children of pageFlex
        Flex pageFlexCh1 = newFlexBuilder()
                .withName("pageFlexCh1")
                .withCol(6)
                .withRow(3)
                .withDirection(Axis.HORIZONTAL)
                .build();
        Flex pageFlexCh2 = newFlexBuilder()
                .withName("pageFlexCh2")
                .withCol(2)
                .withRow(2)
                .withDirection(Axis.VERTICAL)
                .build();
        Flex pageFlexCh3 = newFlexBuilder()
                .withName("pageFlexCh3")
                .withCol(8)
                .withRow(4)
                .withDirection(Axis.HORIZONTAL)
                .build();
        
        useFlex(pageContainer).withChildren(pageFlexCh1,pageFlexCh2,pageFlexCh3).build();
        
        //TabController 1 in child 1
        TabController tabController1 = newTabControllerBuilder()
                .withName("tabController1")
                .withRow(1)
                .withCol(9)
                .build();
        
        Flex flexForTab11 = newFlexBuilder()
                .withName("flexForTab11")
                .withLabel("tab1")
                .withCol(6)
                .withRow(3)
                .withDirection(Axis.VERTICAL)
                .build();
        Tab tab11 = newTabBuilder()
                .withName("tab11")
                .withElement(flexForTab11)
                .build();
        
        Flex flexForTab12 = newFlexBuilder()
                .withName("flexForTab12")
                .withLabel("tab2")
                .withCol(6)
                .withRow(3)
                .withDirection(Axis.HORIZONTAL)
                .build();
        Tab tab12 = newTabBuilder()
                .withName("tab12")
                .withElement(flexForTab12)
                .build();
        
        Flex flexForTab13 = newFlexBuilder()
                .withName("flexForTab13")
                .withLabel("tab3")
                .withCol(6)
                .withRow(3)
                .withDirection(Axis.VERTICAL)
                .build();
        Tab tab13 = newTabBuilder()
                .withName("tab13")
                .withElement(flexForTab13)
                .build();
        
        useTabController(tabController1).withTabs(tab11,tab12,tab13).build();
        
        Text text1 = newTextBuilder()
                .withName("text1")
                .withRow(5)
                .withCol(8)
                .build();
        Divider divider1 = newDividerBuilder()
                .withName("divider1")
                .withRow(1)
                .withCol(12)
                .build();
        
        Text text111 = newTextBuilder()
                .withName("text111")
                .withRow(5)
                .withCol(8)
                .build();
        Text text112 = newTextBuilder()
                .withName("text112")
                .withRow(50)
                .withCol(8)
                .build();
        
        Text text121 = newTextBuilder()
                .withName("text121")
                .withRow(8)
                .withCol(2)
                .build();
        Text text122 = newTextBuilder()
                .withName("text122")
                .withRow(5)
                .withCol(8)
                .build();
        
        Text text131 = newTextBuilder()
                .withName("text131")
                .withRow(5)
                .withCol(8)
                .build();
        Text text132 = newTextBuilder()
                .withName("text132")
                .withRow(5)
                .withCol(9)
                .build();
        
        useFlex(pageFlexCh1).withChildren(text1,divider1,tabController1).build();
        useFlex(flexForTab11).withChildren(text111,text112).build();
        useFlex(flexForTab12).withChildren(text121,text122).build();
        useFlex(flexForTab13).withChildren(text131,text132).build();
        
        //TabController 2 in Tab13
        TabController tabController2 = newTabControllerBuilder().withName("tabController2").withRow(1).withCol(9).build();
        
        Flex flexForTab21 = newFlexBuilder().withName("flexForTab21").withLabel("tab1").withCol(2).withRow(3).withDirection(Axis.VERTICAL).build();
        Tab tab21 = newTabBuilder().withName("tab21").withElement(flexForTab21).build();
        
        Flex flexForTab22 = newFlexBuilder().withName("flexForTab22").withLabel("tab2").withCol(1).withRow(3).withDirection(Axis.VERTICAL).build();
        Tab tab22 = newTabBuilder().withName("tab22").withElement(flexForTab22).build();
        
        Flex flexForTab23 = newFlexBuilder().withName("flexForTab23").withLabel("tab3").withCol(1).withRow(3).withDirection(Axis.VERTICAL).build();
        Tab tab23 = newTabBuilder().withName("tab23").withElement(flexForTab23).build();

        usePageDefinition(page).withActions(
                newBackActionBuilder().withName("button211").withLabel("button").withDataElement(relation).build(),
                newBackActionBuilder().withName("button212").withLabel("button").withDataElement(relation).build(),
                newBackActionBuilder().withName("button221").withLabel("button").withDataElement(relation).build(),
                newBackActionBuilder().withName("button222").withLabel("button").withDataElement(relation).build(),
                newBackActionBuilder().withName("button231").withLabel("button").withDataElement(relation).build(),
                newBackActionBuilder().withName("button232").withLabel("button").withDataElement(relation).build(),
                newSaveCreateActionBuilder().withName("save").withLabel("button").withDataElement(relation).build(),
                newBackActionBuilder().withName("back").withLabel("button").withDataElement(relation).build()
                ).build();
        
        Button button211 = newButtonBuilder().withName("button211")
                .withLabel("button")
                .withDataElement(relation)
                .withAction(page.getActions().get(0)).withRow(5).withCol(8).build();
        Button button212 = newButtonBuilder().withName("button212")
                .withLabel("button")
                .withDataElement(relation)
                .withAction(page.getActions().get(1)).withRow(50).withCol(8).build();
        
        Button button221 = newButtonBuilder().withName("button221")
                .withLabel("button")
                .withDataElement(relation)
                .withAction(page.getActions().get(2)).withRow(8).withCol(2).build();
        Button button222 = newButtonBuilder().withName("button222")
                .withLabel("button")
                .withDataElement(relation)
                .withAction(page.getActions().get(3)).withRow(5).withCol(8).build();
        
        Button button231 = newButtonBuilder().withName("button231")
                .withLabel("button")
                .withDataElement(relation)
                .withAction(page.getActions().get(4)).withRow(5).withCol(8).build();
        Button button232 = newButtonBuilder().withName("button232")
                .withLabel("button")
                .withDataElement(relation)
                .withAction(page.getActions().get(5)).withRow(5).withCol(9).build();
        
        useFlex(flexForTab21).withChildren(button211,button212).build();
        useFlex(flexForTab22).withChildren(button221,button222).build();
        useFlex(flexForTab23).withChildren(button231,button232).build();
        
        useTabController(tabController2).withTabs(tab21,tab22,tab23).build();
        useFlex(flexForTab13).withChildren(tabController2).build();
        
        //child 2
        Text text3 = newTextBuilder().withName("text3").withRow(5).withCol(8).build();
        Button button1 = newButtonBuilder().withName("ok")
                .withLabel("button")
                .withDataElement(relation)
                .withAction(page.getActions().get(6)).withRow(2).withCol(6).build();
        Button button2 = newButtonBuilder().withName("cancel")
                .withLabel("button")
                .withDataElement(relation)
                .withAction(page.getActions().get(7)).withRow(2).withCol(6).build();
        
        useFlex(pageFlexCh2).withChildren(text3,button1,button2).build();
        
        //child 3
        Formatted formatted1 = newFormattedBuilder().withName("formatted1").withFormat("format").withRow(5).withCol(10).build();
        Spacer spacer = newSpacerBuilder().withName("spacer").withRow(5).withCol(1).build();
        Formatted formatted2 = newFormattedBuilder().withName("formatted2").withFormat("format").withRow(5).withCol(10).build();
        
        useFlex(pageFlexCh3).withChildren(formatted1,spacer,formatted2).build();
        
        Application app = newApplicationBuilder()
                .withName("APP")
                .withDataElements(actor, type)
                .withActor(actor)
                .withLayoutTypes(layoutType)
                .withPages(page)
                .withDashboard(page)
                .build();
        uiModel.addContent(app);

        validateModel();
        
        log.debug("Test model {} before organizing {}",uiModel.getName(),printElement(pageContainer));
        //organize invalid parent (first run)
        UiUtils.organizeElements(pageContainer, layoutType.getCols(), rowHeight);

        UiUtils.organizeApplication(app, "mobile", 4, rowHeight);
        UiUtils.organizeApplication(app, "tablet", 8, rowHeight);
        UiUtils.organizeApplication(app, "desktop", 12, rowHeight);
        
        log.debug("Test model {} after organizing {}",uiModel.getName(),printElement(pageContainer));
        
        Optional<TabController> tabc1 = UiUtils.getAllContents(page, TabController.class).filter(c -> c.getName().equals(tabController1.getName())).findAny();
        assertTrue(tabc1.isPresent());
        
        double maxRow1 = tabc1.get().getTabs().stream().map(t -> t.getElement().getRow()).mapToDouble(Double::valueOf).max().orElse(tabc1.get().getRow());
        
        tabc1.get().getTabs().stream().forEach(t -> {
            assertTrue(t.getElement().getCol() == tabc1.get().getCol());
            assertTrue(t.getElement().getRow() == maxRow1);
        });
        
        Optional<Container> tabc1Container = UiUtils.getAllContents(page, Container.class).filter(c -> c.getChildren().contains(tabc1.get())).findAny();
        assertTrue(tabc1Container.isPresent());
        assertTrue(tabc1.get().getRow() <= tabc1Container.get().getRow());
        
        Optional<TabController> tabc2 = UiUtils.getAllContents(page, TabController.class).filter(c -> c.getName().equals(tabController2.getName())).findAny();
        assertTrue(tabc2.isPresent());
        
        double maxRow2 = tabc2.get().getTabs().stream().map(t -> t.getElement().getRow()).mapToDouble(Double::valueOf).max().orElse(tabc2.get().getRow());
        
        tabc2.get().getTabs().stream().forEach(t -> {
            assertTrue(t.getElement().getCol() == tabc2.get().getCol());
            assertTrue(t.getElement().getRow() == maxRow2);
        });
        
        Optional<Container> tabc2Container = UiUtils.getAllContents(page, Container.class).filter(c -> c.getChildren().contains(tabc2.get())).findAny();
        assertTrue(tabc2Container.isPresent());
        assertTrue(tabc2.get().getRow() <= tabc2Container.get().getRow());
        
        log.debug("Test model {} before organizing {}",uiModel.getName(),printElement(pageContainer));
        //organize organized parent (second run)
        //UiUtils.organizeElements(pageContainer, layoutType.getCols());

        UiUtils.organizeApplication(app, "mobile", 4, rowHeight);
        UiUtils.organizeApplication(app, "tablet", 8, rowHeight);
        UiUtils.organizeApplication(app, "desktop", 12, rowHeight);
        
        log.debug("Test model {} after organizing {}",uiModel.getName(),printElement(pageContainer));
        
        assertEquals(4, page.getContainers().size());
        
        page.getContainers().stream().forEach(c -> {
            log.debug("Generated container {}: {}",c.getLayoutType().getName(),printElement(c));
        });
        
        Optional<TabController> tabc21 = UiUtils.getAllContents(page, TabController.class).filter(c -> c.getName().equals(tabController1.getName())).findAny();
        assertTrue(tabc21.isPresent());
        
        double maxRow21 = tabc21.get().getTabs().stream().map(t -> t.getElement().getRow()).mapToDouble(Double::valueOf).max().orElse(tabc21.get().getRow());
        
        tabc21.get().getTabs().stream().forEach(t -> {
            assertTrue(t.getElement().getCol() == tabc21.get().getCol());
            assertTrue(t.getElement().getRow() == maxRow21);
        });
        
        tabc1Container = UiUtils.getAllContents(page, Container.class).filter(c -> c.getChildren().contains(tabc21.get())).findAny();
        assertTrue(tabc1Container.isPresent());
        assertTrue(tabc21.get().getRow() <= tabc1Container.get().getRow());
        
        Optional<TabController>  tabc22 = UiUtils.getAllContents(page, TabController.class).filter(c -> c.getName().equals(tabController2.getName())).findAny();
        assertTrue(tabc22.isPresent());
        
        double maxRow22 = tabc22.get().getTabs().stream().map(t -> t.getElement().getRow()).mapToDouble(Double::valueOf).max().orElse(tabc22.get().getRow());
        
        tabc22.get().getTabs().stream().forEach(t -> {
            assertTrue(t.getElement().getCol() == tabc22.get().getCol());
            assertTrue(t.getElement().getRow() == maxRow22);
        });
        
        tabc2Container = UiUtils.getAllContents(page, Container.class).filter(c -> c.getChildren().contains(tabc22.get())).findAny();
        assertTrue(tabc2Container.isPresent());
        assertTrue(tabc22.get().getRow() <= tabc2Container.get().getRow());
    }
    
    @SuppressWarnings("unchecked")
    @Test
    void testGetTables() throws Exception {

        ClassType actor = newClassTypeBuilder().withName("Actor").withIsActor(true).build();
        ClassType type = newClassTypeBuilder().withName("Type").withIsActor(true).build();
        RelationType relation = newRelationTypeBuilder().withName("types").withIsCollection(true).withMemberType(MemberType.ACCESS)
                .withTarget(type).build();
        useClassType(actor).withRelations(relation).build();
        
        //2*12 horizontal in 1*8 page
        LayoutType layoutType = newLayoutTypeBuilder().withName("test").withCols(8).withOriginal(true).build();

        PageDefinition page = newPageDefinitionBuilder().withName("page").withDataElement(relation).withPageType(PageType.VIEW).build();

        PageContainer pageContainer = newPageContainerBuilder().withLayoutType(layoutType).withName("pageFlex").withCol(12).withRow(2).withDirection(Axis.HORIZONTAL).build();

        usePageDefinition(page).withContainers(pageContainer).build();
        
        Flex pageFlexCh1 = newFlexBuilder().withName("pageFlexCh1").withCol(6).withRow(3).withDirection(Axis.HORIZONTAL).build();
        Flex pageFlexCh2 = newFlexBuilder().withName("pageFlexCh2").withCol(2).withRow(2).withDirection(Axis.VERTICAL).build();
        Flex pageFlexCh3 = newFlexBuilder().withName("pageFlexCh3").withCol(8).withRow(4).withDirection(Axis.HORIZONTAL).build();
        
        useFlex(pageContainer).withChildren(pageFlexCh1).build();
        useFlex(pageFlexCh1).withChildren(pageFlexCh2).build();
        useFlex(pageFlexCh2).withChildren(pageFlexCh3).build();
        
        Table table1 = newTableBuilder().withName("table").withColumns(
                newColumnBuilder().withName("col").withFormat("%s").withLabel("col").build())
                .withDataElement(relation)
                .build();
        Table table2 = newTableBuilder().withName("table").withColumns(
                newColumnBuilder().withName("col").withFormat("%s").withLabel("col").build())
                .withDataElement(relation)
                .build();
        Table table3 = newTableBuilder().withName("table").withColumns(
                newColumnBuilder().withName("col").withFormat("%s").withLabel("col").build())
                .withDataElement(relation)
                .build();
        useFlex(pageContainer).withChildren(table1).build();
        useFlex(pageFlexCh1).withChildren(table2).build();
        useFlex(pageFlexCh3).withChildren(table3).build();

        Application app = newApplicationBuilder().
                withName("APP")
                .withLayoutTypes(layoutType)
                .withDataElements(actor, type)
                .withActor(actor)
                .withPages(page)
                .withDashboard(page)
                .build();
        
        uiModel.addContent(app);

        validateModel();
        
        EList<Table> tablesOfLayout = layoutType.getTables();
        assertEquals(3, tablesOfLayout.size());
        EList<Table> tablesOfPageContainer = pageContainer.getTables();
        assertEquals(3, tablesOfPageContainer.size());
    }
    
    private static String printElement(VisualElement element) {
        StringBuilder sb = new StringBuilder();
        sb.append(print(element,0,false));
        return sb.toString();
    }
      
    private static String print(VisualElement element, double level, boolean isTab) {
        StringBuilder sb = new StringBuilder();
        for (double i = 0; i < level; ++i) sb.append("  ");
        if (isTab) sb.append("TAB: ");
        sb.append(element.getName());
        
        if(UiUtils.isHorizontalFlex(element)) {
          sb.append("---HORIZONTAL---");
          double sumCol = UiUtils.getSumOfCols((Container) element);
          double maxRow = UiUtils.getMaxOfRows((Container) element);
          sb.append(maxRow + " rows in " + element.getRow());
          if (maxRow <= element.getRow()) sb.append(" ***FITS*** //////// ");
          else sb.append(" ===WRONG=== //////// ");
          sb.append(sumCol + " cols in " + element.getCol());
          if (sumCol <= element.getCol()) sb.append(" ***FITS*** ");
          else sb.append(" ===WRONG=== ");
        }
        else if(UiUtils.isVerticalFlex(element)) {
          sb.append("|||VERTICAL||| ");
          double sumRow = UiUtils.getSumOfRows((Container) element);
          double maxCol = UiUtils.getMaxOfCols((Container) element);

          sb.append(sumRow + " rows in " + element.getRow());
          if (sumRow <= element.getRow()) sb.append(" ***FITS*** //////// ");
          else sb.append(" ===WRONG=== //////// ");
          
          sb.append(maxCol + " cols in " + element.getCol());
          if (maxCol <= element.getCol()) sb.append(" ***FITS*** ");
          else sb.append(" ===WRONG=== ");
        } else {
          sb.append(" (" + element.getRow() + "*" + element.getCol() + ")");
        }
        
        if (element instanceof Container) {
          sb.append("\n");
          for (VisualElement c : ((Container) element).getChildren()) sb.append(print(c,level+1,false));
        } else if (element instanceof TabController) {
            sb.append("\n");
            for (Tab c : ((TabController) element).getTabs()) sb.append(print(c.getElement(),level+1,true));
        } else {
          sb.append("\n");
        }
        return sb.toString();
    }
}
