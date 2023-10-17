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

import hu.blackbelt.judo.meta.ui.Axis;
import hu.blackbelt.judo.meta.ui.Button;
import hu.blackbelt.judo.meta.ui.Container;
import hu.blackbelt.judo.meta.ui.CrossAxisAlignment;
import hu.blackbelt.judo.meta.ui.Flex;
import hu.blackbelt.judo.meta.ui.Input;
import hu.blackbelt.judo.meta.ui.Link;
import hu.blackbelt.judo.meta.ui.MainAxisAlignment;
import hu.blackbelt.judo.meta.ui.PageDefinition;
import hu.blackbelt.judo.meta.ui.TabController;
import hu.blackbelt.judo.meta.ui.Table;
import hu.blackbelt.judo.meta.ui.VisualElement;

import static hu.blackbelt.judo.meta.ui.util.builder.UiBuilders.*;

import java.util.Arrays;
import java.util.ListIterator;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import org.eclipse.emf.common.notify.Notifier;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.ResourceSet;

public class UiUtils {

    public static final double MARGIN_DEFAULT = 4.0;
    public static final double PADDING_DEFAULT = 0.0;
    public static final double EPSILON = 0.01;
    public static final String SPACER = "Spacer";
    public static final String WRAPPER = "Wrapper";
    public static final String INNER = "Inner";
    public static final String VERTICAL_LAYOUT = "VerticalLayout";
    public static final String GROUP = "Group";

    /**
     * Check whether a visual element is a Flex object with vertical direction
     *
     * @param element visual element
     * @return true if the element is a Flex object with vertical direction, false otherwise
     */
    public static boolean isVerticalFlex(VisualElement element) {
        return (element instanceof Flex) && ((Flex) element).getDirection().equals(Axis.VERTICAL);
    }

    /**
     * Check whether a visual element is a Flex object with horizontal direction
     *
     * @param element visual element
     * @return true if the element is a Flex object with horizontal direction, false otherwise
     */
    public static boolean isHorizontalFlex(VisualElement element) {
        return (element instanceof Flex) && ((Flex) element).getDirection().equals(Axis.HORIZONTAL);
    }

    /**
     * Get the sum of the row values of a Container's children
     *
     * @param element a Container object
     * @return the sum of the row values of element's children
     */
    public static double getSumOfRows(Container element) {
        double sum = element.getChildren().stream().map(c -> c.getRow()).mapToDouble(Double::valueOf).sum();
        return sum > 0 ? sum : element.getRow();
    }

    /**
     * Get the maximum of the row values of a Container's children
     *
     * @param element a Container object
     * @return the maximum of the row values of element's children
     */
    public static double getMaxOfRows(Container element) {
        return element.getChildren().stream().map(c -> c.getRow()).mapToDouble(Double::valueOf).max().orElse(element.getRow());
    }

    /**
     * Get the sum of the col values of a Container's children
     *
     * @param element a Container object
     * @return the sum of the col values of element's children
     */
    public static double getSumOfCols(Container element) {
        double sum = element.getChildren().stream().map(c -> c.getCol()).mapToDouble(Double::valueOf).sum();
        return sum > 0 ? sum : element.getCol();
    }

    /**
     * Get the maximum of the col values of a Container's children
     *
     * @param element a Container object
     * @return the maximum of the col values of element's children
     */
    public static double getMaxOfCols(Container element) {
        return element.getChildren().stream().map(c -> c.getCol()).mapToDouble(Double::valueOf).max().orElse(element.getCol());
    }

    /**
     * Resets the col value of an element if the given value is less than the current col value.
     *
     * @param element a VisualElement object
     * @param width the desired col value of the element (if the actual col value is greater, the desired value will be set)
     */
    private static void shrinkColSize(VisualElement element, double width) {
        if (element.getCol() > width) {
            element.setCol(width);
        }
    }

    /**
     * Resets the row value of an element if the current row value is less than the given value.
     *
     * @param element a VisualElement object
     * @param height the desired row value of the element (if the actual row value is less, the desired value will be set)
     */
    private static void extendRowSize(VisualElement element, double height) {
        if (element.getRow() < height) {
            element.setRow(height);
        }
    }

    /**
     * Decides whether the given visual element should be reorganized horizontally, meaning that its contained elements do not fit inside the element.
     *
     * @param element a VisualElement object
     * @return true if the element is a Flex object with horizontal direction and the sum of the col values of its children is greater than its own col value, false otherwise
     */
    private static boolean mustOrganizeHorizontally(VisualElement element) {
        if (isHorizontalFlex(element)) {
            double sum = getSumOfCols((Container) element);
            double width = element.getCol();
            return sum > width;
        } else {
            return false;
        }
    }

    private static double getExtendedRow(VisualElement element, int rowHeight) {
        return (element instanceof Flex && ((Flex)element).isCard()) ?
                element.getRow() + MARGIN_DEFAULT/rowHeight + MARGIN_DEFAULT/rowHeight : element.getRow();
    }

    public static String anchor(String str, String... anchor) {
        String ret = str;
        if (anchor.length > 0) {
            ret += "#" + anchor[0];
            if (anchor.length > 1) {
                ret += "/" + Arrays.stream(anchor).skip(1).collect(Collectors.joining("/"));
            }
        }
        return ret;
    }

    /**
     * Recursively regroups child elements of a container Visual Element, if they don't fit horizontally within the container element,
     * at the same time recalculates row value of the containers, if the children don't fit vertically.
     * Tab Elements of a TabController are first resized horizontally to match the TabController size. Tab elements are than reorganized recursively, then the row values are set to the biggest row value of all elements.
     *
     * @param element a VisualElement object
     * @param width the requested col size of the application
     * @param rowHeight pixels of one row
     */
    public static void organizeElements(VisualElement element, double width, int rowHeight) {
        if ((element instanceof Container)) {

            element.setCol(width);
            ListIterator<VisualElement> childIterator = ((Container) element).getChildren().listIterator();

            if (mustOrganizeHorizontally(element)) {
                Flex inner = newFlexBuilder()
                        .withName(anchor(element.getName(), INNER))
                        .withDirection(Axis.VERTICAL)
                        .withMainAxisAlignment(MainAxisAlignment.CENTER)
                        .withCrossAxisAlignment(CrossAxisAlignment.CENTER)
                        .withStretch(((Flex)element).getStretch())
                        .withCol(width)
                        .withRow(element.getRow())
                        .build();
                int groupCounter = 1;
                Flex group = newFlexBuilder()
                        .withName(anchor(element.getName(), GROUP, String.valueOf((groupCounter++))))
                        .withDirection(Axis.HORIZONTAL)
                        .withMainAxisAlignment(((Flex)element).getMainAxisAlignment())
                        .withCrossAxisAlignment(((Flex)element).getCrossAxisAlignment())
                        .withStretch(((Flex)element).getStretch())
                        .withCol(width)
                        .withRow(element.getRow())
                        .build();
                inner.getChildren().add(group);
                double columnCounter = 0;

                while (childIterator.hasNext()) {
                    VisualElement child = childIterator.next();
                    shrinkColSize(child, width);

                    if (width < columnCounter + child.getCol()) {

                        group = newFlexBuilder().withName(anchor(element.getName(), GROUP, String.valueOf((groupCounter++))))
                                .withDirection(Axis.HORIZONTAL)
                                .withMainAxisAlignment(((Flex)element).getMainAxisAlignment())
                                .withCrossAxisAlignment(((Flex)element).getCrossAxisAlignment())
                                .withStretch(((Flex)element).getStretch())
                                .withCol(width)
                                .withRow(element.getRow())
                                .build();
                        inner.getChildren().add(group);
                        inner.setRow(inner.getRow() + group.getRow());
                        columnCounter = 0;
                    }

                    childIterator.remove();
                    group.getChildren().add(child);
                    columnCounter += child.getCol();

                    organizeElements(child, child.getCol(), rowHeight);

                    double row = getExtendedRow(child, rowHeight);

                    if (group.getRow() < row) {
                        inner.setRow(inner.getRow() - group.getRow());
                        group.setRow(row);
                        inner.setRow(inner.getRow() + group.getRow());
                    }
                }
                ((Container) element).getChildren().add(inner);

                extendRowSize(element, inner.getRow());

            } else if (isVerticalFlex(element)) {

                double row = 0;

                while(childIterator.hasNext()) {
                    VisualElement child = childIterator.next();
                    shrinkColSize(child, width);
                    organizeElements(child, child.getCol(), rowHeight);
                    row = row + getExtendedRow(child, rowHeight);
                }

                extendRowSize(element, row);

            } else if (isHorizontalFlex(element)){

                double height = 0;

                while(childIterator.hasNext()) {
                    VisualElement child = childIterator.next();
                    shrinkColSize(child, width);
                    organizeElements(child, child.getCol(), rowHeight);
                    double row = getExtendedRow(child, rowHeight);
                    if (height < row) {
                        height = row;
                    }
                }
                extendRowSize(element, height);
            }
        } else if (element instanceof TabController) {

            ((TabController) element).getTabs().stream().forEach(t -> {
                t.getElement().setCol(width);
                organizeElements(t.getElement(), width, rowHeight);
                double row = getExtendedRow(t.getElement(), rowHeight);
                if (element.getRow() < row) {
                    element.setRow(row);
                }
            });

            ((TabController) element).getTabs().stream().forEach(t -> {
                t.getElement().setRow(element.getRow());
            });

            element.setRow(element.getRow() + ((TabController) element).getControllerRow());
        }
    }


    /**
     * Get all contents with a type from resource set of a given EObject.
     *
     * @param eObject EObject in the resource set
     * @param clazz   type class for filtering
     * @param <T>     type for filtering
     * @return stream of contents
     */
    @SuppressWarnings("unchecked")
    public static <T> Stream<T> getAllContents(final EObject eObject, final Class<T> clazz) {
        if (eObject.eResource() == null) {
            throw new IllegalStateException("No object added to resource - " + eObject.eClass().toString());
        }
        final ResourceSet resourceSet = eObject.eResource().getResourceSet();
        if (resourceSet == null) {
            throw new IllegalStateException("No resource in resourceset");
        }
        final Iterable<Notifier> uiContents = resourceSet::getAllContents;
        return StreamSupport.stream(uiContents.spliterator(), true).filter(e -> clazz.isAssignableFrom(e.getClass()))
                .map(e -> (T) e);
    }


    public static void setOrderForVisualElementOfPage(final PageDefinition page) {
        setVisualElementOrder(page.getContainer(), new AtomicInteger(0));
    }

    private static void setVisualElementOrder(final VisualElement visualElement, AtomicInteger order) {
        if (visualElement instanceof Container) {
            ((Container) visualElement).getChildren().forEach(child -> setVisualElementOrder(child, order));
        } else if (visualElement instanceof TabController) {
            order.set(order.intValue() + 1);
            visualElement.setOrder(order.intValue());
            ((TabController) visualElement).getTabs().forEach(tab -> setVisualElementOrder(tab.getElement(), order));
        } else if (visualElement instanceof Button) {
            order.set(order.intValue() + 1);
            visualElement.setOrder(order.intValue());
        } else if (visualElement instanceof Input) {
            order.set(order.intValue() + 1);
            visualElement.setOrder(order.intValue());
        } else if (visualElement instanceof Link) {
            order.set(order.intValue() + 1);
            visualElement.setOrder(order.intValue());
        } else if (visualElement instanceof Table) {
            order.set(order.intValue() + 1);
            visualElement.setOrder(order.intValue());
        }
    }    
}
