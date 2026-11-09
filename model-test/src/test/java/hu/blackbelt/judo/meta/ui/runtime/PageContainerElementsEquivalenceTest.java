package hu.blackbelt.judo.meta.ui.runtime;

/*-
 * #%L
 * Judo :: Ui :: Model :: Eclipse plugin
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

import hu.blackbelt.judo.meta.ui.ActionDefinition;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.Button;
import hu.blackbelt.judo.meta.ui.Link;
import hu.blackbelt.judo.meta.ui.NamedElement;
import hu.blackbelt.judo.meta.ui.PageContainer;
import hu.blackbelt.judo.meta.ui.Table;
import hu.blackbelt.judo.meta.ui.VisualElement;
import hu.blackbelt.judo.meta.ui.support.UiModelResourceSupport;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import static hu.blackbelt.judo.meta.ui.runtime.UiModel.LoadArguments.uiLoadArgumentsBuilder;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * JNG-6430: the derived {@code tables}/{@code links}/{@code buttons}/{@code allActionDefinitions} lists
 * ({@link PageContainerElements}) return the same elements, in the same name order, as the former
 * whole-application-scan bodies (copied below), on every UI model at hand.
 *
 * <p>Order is compared by fully qualified name: the former bodies went through a {@code HashSet}, so elements
 * with equal names had no defined order there.</p>
 */
class PageContainerElementsEquivalenceTest {

    /** Current-metamodel UI models of this repository (generator plugin test), plus the React itest models when the template checkout is a sibling. */
    private static final String[] MODEL_DIRS = {
            "../generator-maven-plugin-test/src/test/resources",
            "../../../template/judo-ui-react-template/judo-ui-react-itest",
    };

    @TestFactory
    Stream<DynamicTest> sameElementsAsFormerBodies() {
        List<File> models = new ArrayList<>();
        for (String dir : MODEL_DIRS) {
            collect(new File(dir), models);
        }
        assertFalse(models.isEmpty(), "no UI model found");
        return models.stream().map(f -> DynamicTest.dynamicTest(f.getName(), () -> check(f)));
    }

    private static void collect(File dir, List<File> out) {
        File[] files = dir.listFiles();
        if (files == null) {
            return;
        }
        Arrays.sort(files);
        for (File f : files) {
            if (f.isDirectory() && !f.getName().equals("target") && !f.getName().equals("node_modules")) {
                collect(f, out);
            } else if (f.getName().endsWith("-ui.model")) {
                out.add(f);
            }
        }
    }

    private static void check(File file) throws Exception {
        ResourceSet rs = UiModelResourceSupport.createUiResourceSet();
        UiModel model = UiModel.loadUiModel(uiLoadArgumentsBuilder().resourceSet(rs)
                .uri(URI.createFileURI(file.getAbsolutePath())).name("test").validateModel(false).build());
        List<Application> applications = new ArrayList<>();
        model.getResource().getAllContents().forEachRemaining(o -> {
            if (o instanceof Application a) {
                applications.add(a);
            }
        });
        assertFalse(applications.isEmpty(), "no application in " + file);
        int lists = 0;
        for (Application app : applications) {
            assertSame(app + " tables", formerApplication(app, Table.class), app.getTables());
            assertSame(app + " links", formerApplication(app, Link.class), app.getLinks());
            assertSame(app + " buttons", formerApplication(app, Button.class), app.getButtons());
            for (PageContainer pc : app.getPageContainers()) {
                assertSame(pc.getFQName() + " tables", formerContainer(pc, formerApplication(app, Table.class)), pc.getTables());
                assertSame(pc.getFQName() + " links", formerContainer(pc, formerApplication(app, Link.class)), pc.getLinks());
                assertSame(pc.getFQName() + " buttons", formerContainer(pc, formerApplication(app, Button.class)), pc.getButtons());
                assertSame(pc.getFQName() + " allActionDefinitions", formerAllActionDefinitions(pc), pc.getAllActionDefinitions());
                lists += 4;
            }
        }
        System.out.println(file.getName() + ": " + lists + " container lists equal");
    }

    @SuppressWarnings("unchecked")
    private static void assertSame(String what, Collection<? extends NamedElement> expected, Collection<?> actual) {
        Collection<NamedElement> act = (Collection<NamedElement>) actual;
        assertEquals(fqNames(expected), fqNames(act), what + ": order by name");
        assertEquals(new HashSet<>(expected), new HashSet<>(act), what + ": elements");
        assertEquals(expected.size(), act.size(), what + ": size");
    }

    private static List<String> fqNames(Collection<? extends NamedElement> elements) {
        return elements.stream().map(NamedElement::getFQName).collect(Collectors.toList());
    }

    // --- former bodies (ui.genmodel before JNG-6430) ---

    private static <T extends NamedElement> List<T> formerApplication(Application app, Class<T> type) {
        return app.getPageContainers().stream()
                .flatMap(p -> StreamSupport.stream(Spliterators.spliteratorUnknownSize(p.eAllContents(), Spliterator.ORDERED), false)
                        .filter(o -> type.equals(o.eClass().getInstanceClass())))
                .map(type::cast)
                .sorted(Comparator.comparing(NamedElement::getFQName))
                .collect(Collectors.toList());
    }

    private static <T extends NamedElement> List<T> formerContainer(PageContainer pc, List<T> applicationWide) {
        return new HashSet<>(applicationWide).stream()
                .filter(t -> ((VisualElement) t).getPageContainer().equals(pc))
                .sorted(Comparator.comparing(NamedElement::getFQName))
                .collect(Collectors.toList());
    }

    private static List<ActionDefinition> formerAllActionDefinitions(PageContainer pc) {
        Application app = (Application) pc.eContainer();
        List<ActionDefinition> list = new ArrayList<>();
        for (Link link : formerContainer(pc, formerApplication(app, Link.class))) {
            if (link.getAutocompleteRangeActionDefinition() != null) {
                list.add(link.getAutocompleteRangeActionDefinition());
            }
        }
        List<Button> buttons = formerContainer(pc, formerApplication(app, Button.class));
        buttons.stream().map(Button::getActionDefinition).forEach(list::add);
        buttons.stream().filter(t -> t.getPreFetchActionDefinition() != null).map(Button::getPreFetchActionDefinition).forEach(list::add);
        return list.stream().sorted(Comparator.comparing(NamedElement::getFQName)).collect(Collectors.toList());
    }
}
