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
import hu.blackbelt.judo.meta.ui.UiPackage;
import hu.blackbelt.judo.meta.ui.VisualElement;
import org.eclipse.emf.common.util.ECollections;
import org.eclipse.emf.common.util.EList;
import org.eclipse.emf.common.util.TreeIterator;
import org.eclipse.emf.ecore.EObject;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * Implementations of the derived {@link PageContainer} / {@link Application} element lists
 * ({@code tables}, {@code links}, {@code buttons}, {@code allActionDefinitions}), called from the generated
 * model code (bodies in {@code ui.genmodel}).
 *
 * <p>Same result as the former bodies, at a fraction of the cost (JNG-6430):</p>
 * <ul>
 *     <li>A container's list is collected from its own contents only. The former body scanned every page container
 *     of the application and kept the elements whose {@link VisualElement#getPageContainer()} is this container;
 *     that is always a descendant of the container, so the result is the same, but each call no longer costs a
 *     whole-application scan.</li>
 *     <li>Sorting uses each element's fully qualified name computed once ({@link NamedElement#getFQName()} walks the
 *     container chain on every call). The sort is stable, so elements with equal names keep document order (the
 *     former bodies went through a {@code HashSet}, so their order was random).</li>
 * </ul>
 * Element types are matched exactly ({@code eClass().getInstanceClass() == type}), as before.
 */
public final class PageContainerElements {

    private PageContainerElements() {
    }

    /**
     * Elements of exactly {@code type} whose page container is {@code container}, sorted by fully qualified name.
     * As before, only containers held in {@link Application#getPageContainers()} have any.
     */
    public static <T extends VisualElement> EList<T> ofContainer(PageContainer container, Class<T> type) {
        List<T> result = new ArrayList<>();
        if (container.eContainingFeature() == UiPackage.Literals.APPLICATION__PAGE_CONTAINERS) {
            TreeIterator<EObject> contents = container.eAllContents();
            while (contents.hasNext()) {
                EObject o = contents.next();
                if (type.equals(o.eClass().getInstanceClass()) && ((VisualElement) o).getPageContainer() == container) {
                    result.add(type.cast(o));
                }
            }
        }
        return sortedByFqName(result);
    }

    /** Elements of exactly {@code type} in all page containers of the application, sorted by fully qualified name. */
    public static <T extends NamedElement> EList<T> ofApplication(Application application, Class<T> type) {
        List<T> result = new ArrayList<>();
        for (PageContainer container : application.getPageContainers()) {
            TreeIterator<EObject> contents = container.eAllContents();
            while (contents.hasNext()) {
                EObject o = contents.next();
                if (type.equals(o.eClass().getInstanceClass())) {
                    result.add(type.cast(o));
                }
            }
        }
        return sortedByFqName(result);
    }

    /**
     * Autocomplete range actions of the container's links, then the buttons' actions and pre-fetch actions,
     * sorted by fully qualified name.
     */
    public static EList<ActionDefinition> allActionDefinitions(PageContainer container) {
        List<ActionDefinition> result = new ArrayList<>();
        for (Link link : ofContainer(container, Link.class)) {
            if (link.getAutocompleteRangeActionDefinition() != null) {
                result.add(link.getAutocompleteRangeActionDefinition());
            }
        }
        EList<Button> buttons = ofContainer(container, Button.class);
        for (Button button : buttons) {
            result.add(button.getActionDefinition());
        }
        for (Button button : buttons) {
            if (button.getPreFetchActionDefinition() != null) {
                result.add(button.getPreFetchActionDefinition());
            }
        }
        return sortedByFqName(result);
    }

    private static <T extends NamedElement> EList<T> sortedByFqName(List<T> elements) {
        Map<NamedElement, String> names = new IdentityHashMap<>();
        for (T element : elements) {
            names.computeIfAbsent(element, NamedElement::getFQName);
        }
        elements.sort(Comparator.comparing(names::get));
        return ECollections.newBasicEList(elements);
    }
}
