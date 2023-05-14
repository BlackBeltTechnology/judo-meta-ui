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
import hu.blackbelt.judo.meta.ui.Container;
import hu.blackbelt.judo.meta.ui.Flex;
import hu.blackbelt.judo.meta.ui.MaskRelation;
import hu.blackbelt.judo.meta.ui.PageDefinition;
import hu.blackbelt.judo.meta.ui.VisualElement;
import hu.blackbelt.judo.meta.ui.data.AttributeType;
import hu.blackbelt.judo.meta.ui.data.DataElement;
import hu.blackbelt.judo.meta.ui.data.RelationType;


import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import org.eclipse.emf.common.notify.Notifier;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.ResourceSet;

public class UiUtils {

    public static final double EPSILON = 0.01;
    public static final String MASK = "Mask";
    public static final String MASK_RELATION = "MaskRelation";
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

    public static String getFormattedMaskStringForPageDefinition(final PageDefinition page) {
        if (page.getMask() == null) return "{}";

        String formattedMask = "{";

        formattedMask += getFormattedMaskAttributes(page.getMask().getAttributeTypes());

        if (page.getMask().getMaskRelations().isEmpty()) {
            formattedMask += "}";
            return formattedMask;
        } else {
            formattedMask += ",";
        }

        for(int i=0; i < page.getMask().getMaskRelations().size(); i++) {
            formattedMask += page.getMask().getMaskRelations().get(i).getRelationType().getName();

            formattedMask += "{";
            formattedMask += getFormattedMaskAttributes(page.getMask().getMaskRelations().get(i).getAttributeTypes());
            formattedMask += "}";

            if (i != page.getMask().getMaskRelations().size() - 1) {
                formattedMask += ",";
            }
        }

        formattedMask += "}";
        return formattedMask;
    }

    public static String getFormattedMaskString(final DataElement relation, final PageDefinition page) {
        if (page.getMask() == null) return "{}";

        MaskRelation targetMaskRelation =
        page.getMask().getMaskRelations().stream()
            .filter(maskRelation -> ((RelationType) relation).equals(maskRelation.getRelationType()))
            .findFirst()
            .orElse(null);

        if (targetMaskRelation == null) return "{}";

        String formattedMask = "{";

        formattedMask += getFormattedMaskAttributes(targetMaskRelation.getAttributeTypes());

        formattedMask += "}";
        return formattedMask;
    }

    private static String getFormattedMaskAttributes(final List<AttributeType> attributes) {
        return attributes.stream().map(attribute -> attribute.getName()).collect(Collectors.joining(","));
    }

    public static String getFormattedMaskStringForRange(final DataElement relation, final PageDefinition page) {
        if (page.getMask() == null) return "{}";

        MaskRelation targetMaskRelation =
            page.getMask().getMaskRelations().stream()
                .filter(maskRelation -> relation.equals(maskRelation.getRelationType()))
                .findFirst()
                .orElse(null);

        if (targetMaskRelation == null) return "{}";

        String formattedMask = "{";

        String attributes = getFormattedMaskAttributes(targetMaskRelation.getAttributeTypes());
        formattedMask += attributes;

        if (relation instanceof RelationType && !((RelationType) relation).isIsOptional()) {
            formattedMask += getRequiredRelationsFormattedMask(((RelationType) relation), attributes.isEmpty());
        }

        formattedMask += "}";
        return formattedMask;
    }

    private static String getFormattedMaskRequiredParts(final RelationType relation) {
        String formattedMask = relation.getName() + "{";

        if (relation.getIsRelationKindComposition()) {
            String attributes = getFormattedMaskAttributes(
                relation.getTarget().getAttributes().stream().filter(attribute -> attribute.isIsRequired()).collect(Collectors.toList())
            );

            formattedMask += attributes;
            formattedMask += getRequiredRelationsFormattedMask(relation, attributes.isEmpty());
        }

        return formattedMask + "}";
    }

    private static String getRequiredRelationsFormattedMask(RelationType relation, boolean isAttributesStringEmpty) {
        var requiredRelations = relation.getTarget().getRelations().stream().filter(rel -> !rel.isIsOptional()).collect(Collectors.toList());

        String formattedMask = "";
        for (int i = 0; i < requiredRelations.size(); i++) {
            if (i != 0 || !isAttributesStringEmpty) {
                formattedMask += ",";
            }
            formattedMask += getFormattedMaskRequiredParts(requiredRelations.get(i));
        }

        return formattedMask;
    }
}
