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

import static hu.blackbelt.judo.meta.ui.data.util.builder.DataBuilders.*;
import static hu.blackbelt.judo.meta.ui.util.builder.UiBuilders.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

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

        Theme theme = newThemeBuilder().build();

        Application app = newApplicationBuilder().
                withName("APP")
                .withTheme(theme)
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
