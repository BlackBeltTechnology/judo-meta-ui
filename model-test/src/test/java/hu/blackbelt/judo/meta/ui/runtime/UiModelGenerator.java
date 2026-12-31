package hu.blackbelt.judo.meta.ui.runtime;

/*-
 * #%L
 * Judo :: Ui :: Model :: Test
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

import hu.blackbelt.judo.meta.ui.*;
import hu.blackbelt.judo.meta.ui.data.*;
import hu.blackbelt.judo.meta.ui.support.UiModelResourceSupport;
import org.eclipse.emf.common.util.URI;

import java.util.ArrayList;
import java.util.List;

import static hu.blackbelt.judo.meta.ui.data.util.builder.DataBuilders.*;
import static hu.blackbelt.judo.meta.ui.support.UiModelResourceSupport.uiModelResourceSupportBuilder;
import static hu.blackbelt.judo.meta.ui.util.builder.UiBuilders.*;

/**
 * Generates synthetic UI models for performance testing.
 *
 * <p>The sizes follow real-world production models (e.g., RackInspect with 22,249 elements).</p>
 *
 * <p>The models have no Action and ActionDefinition elements, and the buttons have no action definition. So the rules
 * for actions are neither timed nor compared with these models.</p>
 *
 * <p>Element distribution of RackInspect, for comparison:
 * <ul>
 *   <li>Action: ~20.8%</li>
 *   <li>Icon: ~19.6%</li>
 *   <li>ActionDefinition: ~14.2%</li>
 *   <li>Button: ~14.0%</li>
 *   <li>Flex children: ~6.8%</li>
 *   <li>Column: ~3.1%</li>
 *   <li>Page: ~2.4%</li>
 *   <li>Flex: ~2.1%</li>
 *   <li>TextInput: ~1.4%</li>
 *   <li>Table: ~0.9%</li>
 *   <li>Tab: ~0.1%</li>
 * </ul>
 * </p>
 */
public class UiModelGenerator {

    public enum ModelSize {
        SMALL(1000),
        MEDIUM(5000),
        LARGE(20000),
        /**
         * About the size of the RackInspect production model (22,249 elements), but without its actions
         * and action definitions.
         */
        RACKINSPECT_LIKE(22000);

        private final int targetElements;

        ModelSize(int targetElements) {
            this.targetElements = targetElements;
        }

        public int getTargetElements() {
            return targetElements;
        }
    }

    private final ModelSize modelSize;
    private int elementCounter = 0;

    public UiModelGenerator(ModelSize modelSize) {
        this.modelSize = modelSize;
    }

    /**
     * Generate a UI model with the configured size.
     *
     * @return a UiModel populated with elements matching real-world distribution
     */
    public UiModel generate() {
        UiModelResourceSupport uiModelSupport = uiModelResourceSupportBuilder()
                .uri(URI.createFileURI("urn:generated-" + modelSize.name() + ".model"))
                .build();

        UiModel uiModel = UiModel.buildUiModel()
                .uiModelResourceSupport(uiModelSupport)
                .name("generated-" + modelSize.name())
                .build();

        Application app = buildApplication();
        uiModel.addContent(app);

        return uiModel;
    }

    private Application buildApplication() {
        int target = modelSize.getTargetElements();

        // RackInspect distribution analysis:
        // - Buttons with icons are ~34% of elements (14% buttons + 19.6% icons)
        // - Columns are ~3.1%
        // - Tables are ~0.9%
        // - Pages/containers are ~2.4%
        // - Flex containers with labels are ~4.2% (2.1% + labels)
        // - TextInputs are ~1.4%
        // - Navigation items with icons ~1%
        // - Tabs with flex content ~0.2%

        // Scale factor to reach target
        // Each "unit" creates approximately:
        // - 1 page + 1 container = 2
        // - 6 buttons with icons = 12
        // - 1 table with 3 columns = 4
        // - 2 flex with labels = 4
        // - 1 text input = 1
        // Total per page unit: ~23 elements

        int unitCount = Math.max(1, target / 23);

        // Data types
        StringType stringType = newStringTypeBuilder()
                .withName("String")
                .withMaxLength(255)
                .build();
        elementCounter++;

        NumericType numericType = newNumericTypeBuilder()
                .withName("Integer")
                .withPrecision(10)
                .withScale(0)
                .build();
        elementCounter++;

        // Actor and class types
        ClassType actor = newClassTypeBuilder()
                .withName("Actor")
                .withIsActor(true)
                .build();
        elementCounter++;

        List<ClassType> classTypes = new ArrayList<>();
        classTypes.add(actor);

        // Generate class types for tables (one per unit)
        int tableTypeCount = Math.min(unitCount, 200); // Cap at 200 entity types
        for (int i = 0; i < tableTypeCount; i++) {
            AttributeType attr = newAttributeTypeBuilder()
                    .withName("attr_" + i)
                    .withDataType(stringType)
                    .withMemberType(MemberType.STORED)
                    .build();
            elementCounter++;

            ClassType classType = newClassTypeBuilder()
                    .withName("Entity_" + i)
                    .withAttributes(attr)
                    .build();
            classTypes.add(classType);
            elementCounter++;
        }

        // Generate pages with containers
        List<PageDefinition> pages = new ArrayList<>();
        List<PageContainer> pageContainers = new ArrayList<>();

        for (int i = 0; i < unitCount; i++) {
            PageContainer container = buildPageContainer("Container_" + i, i);
            pageContainers.add(container);
            elementCounter++;

            PageDefinition page = newPageDefinitionBuilder()
                    .withName("Page_" + i)
                    .withContainer(container)
                    .build();
            pages.add(page);
            elementCounter++;
        }

        // Generate navigation controller
        int navItemCount = Math.max(5, unitCount / 10);
        NavigationController navController = buildNavigationController(navItemCount, pages);
        elementCounter++;

        // Generate tab controller
        int tabCount = Math.max(1, unitCount / 50);
        PageContainer tabContainer = buildTabController(tabCount);
        pageContainers.add(tabContainer);
        elementCounter++;

        // Build theme
        Theme theme = newThemeBuilder().build();
        elementCounter++;

        return newApplicationBuilder()
                .withName("GeneratedApp")
                .withTheme(theme)
                .withDataTypes(stringType, numericType)
                .withDataElements(classTypes.toArray(new ClassType[0]))
                .withActor(actor)
                .withPages(pages.toArray(new PageDefinition[0]))
                .withPageContainers(pageContainers.toArray(new PageContainer[0]))
                .withNavigationController(navController)
                .build();
    }

    private PageContainer buildPageContainer(String name, int index) {
        List<VisualElement> children = new ArrayList<>();

        // Add 6 buttons with icons (12 elements)
        for (int i = 0; i < 6; i++) {
            Icon icon = newIconBuilder()
                    .withName(name + "_btn_icon_" + i)
                    .withIconName("mdi-check")
                    .build();
            elementCounter++;

            Button button = newButtonBuilder()
                    .withName(name + "_btn_" + i)
                    .withLabel("Button " + i)
                    .withIcon(icon)
                    .build();
            children.add(button);
            elementCounter++;
        }

        // Add 1 text input (1 element)
        TextInput input = newTextInputBuilder()
                .withName(name + "_input")
                .withLabel("Input")
                .build();
        children.add(input);
        elementCounter++;

        // Add 1 table with 3 columns (4 elements)
        List<Column> columns = new ArrayList<>();
        for (int c = 0; c < 3; c++) {
            Column column = newColumnBuilder()
                    .withName(name + "_col_" + c)
                    .withLabel("Column " + c)
                    .withFormat("%s")
                    .build();
            columns.add(column);
            elementCounter++;
        }

        Table table = newTableBuilder()
                .withName(name + "_tbl")
                .withColumns(columns.toArray(new Column[0]))
                .build();
        children.add(table);
        elementCounter++;

        // Add 2 flex containers with labels (4 elements)
        for (int f = 0; f < 2; f++) {
            Label label = newLabelBuilder()
                    .withName(name + "_flex_" + f + "_lbl")
                    .withLabel("Label " + f)
                    .build();
            elementCounter++;

            Flex flex = newFlexBuilder()
                    .withName(name + "_flex_" + f)
                    .withLabel("Flex " + f)
                    .withChildren(label)
                    .build();
            children.add(flex);
            elementCounter++;
        }

        return newPageContainerBuilder()
                .withName(name)
                .withCol(12)
                .withRow(2)
                .withDirection(Axis.VERTICAL)
                .withChildren(children.toArray(new VisualElement[0]))
                .build();
    }

    private NavigationController buildNavigationController(int itemCount, List<PageDefinition> pages) {
        List<NavigationItem> items = new ArrayList<>();

        for (int i = 0; i < itemCount; i++) {
            Icon icon = newIconBuilder()
                    .withName("nav_icon_" + i)
                    .withIconName("mdi-home")
                    .build();
            elementCounter++;

            PageDefinition targetPage = pages.isEmpty() ? null : pages.get(i % pages.size());

            NavigationItem item = newNavigationItemBuilder()
                    .withName("NavItem_" + i)
                    .withLabel("Nav " + i)
                    .withIcon(icon)
                    .withTarget(targetPage)
                    .build();
            items.add(item);
            elementCounter++;
        }

        return newNavigationControllerBuilder()
                .withName("NavigationController")
                .withItems(items.toArray(new NavigationItem[0]))
                .build();
    }

    private PageContainer buildTabController(int tabCount) {
        List<Tab> tabs = new ArrayList<>();

        for (int i = 0; i < tabCount; i++) {
            // Tab element must be Flex with label
            Label label = newLabelBuilder()
                    .withName("tab_" + i + "_lbl")
                    .withLabel("Tab " + i + " Content")
                    .build();
            elementCounter++;

            Flex tabContent = newFlexBuilder()
                    .withName("tab_" + i + "_content")
                    .withLabel("Tab " + i)
                    .withChildren(label)
                    .build();
            elementCounter++;

            Tab tab = newTabBuilder()
                    .withName("Tab_" + i)
                    .withElement(tabContent)
                    .build();
            tabs.add(tab);
            elementCounter++;
        }

        TabController tabController = newTabControllerBuilder()
                .withName("TabController")
                .withTabs(tabs.toArray(new Tab[0]))
                .build();
        elementCounter++;

        return newPageContainerBuilder()
                .withName("TabControllerContainer")
                .withCol(12)
                .withRow(2)
                .withDirection(Axis.VERTICAL)
                .withChildren(tabController)
                .build();
    }

    /**
     * Get the approximate number of elements generated.
     */
    public int getElementCount() {
        return elementCounter;
    }
}
