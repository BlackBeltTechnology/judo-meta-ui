package hu.blackbelt.judo.meta.ui.validation.rules;

/*-
 * #%L
 * Judo :: Ui :: Model :: OSGi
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

import hu.blackbelt.judo.meta.ui.Flex;
import hu.blackbelt.judo.meta.ui.Tab;
import hu.blackbelt.judo.meta.ui.VisualElement;
import hu.blackbelt.judo.zeta.annotation.Constraint;
import hu.blackbelt.judo.zeta.annotation.ValidationContext;
import hu.blackbelt.judo.zeta.validation.core.Severity;
import hu.blackbelt.judo.zeta.validation.core.ValidationResult;
import hu.blackbelt.judo.zeta.validation.core.ValidationRule;

/**
 * Validation rules for Tab.
 * 
 * <p>Translates constraints from tab.evl</p>
 */
@ValidationContext(Tab.class)
public class TabValidations {

    // Constraint names
    public static final String CONSTRAINT_TAB_ELEMENT_IS_FLEX = "TabElementIsFlex";
    public static final String CONSTRAINT_TAB_ELEMENT_HAS_LABEL_OR_ICON = "TabElementHasLabelOrIcon";

    /**
     * Constraint: TabElementIsFlex
     * 
     * <p>Check: element is Flex type</p>
     */
    @Constraint(
        name = CONSTRAINT_TAB_ELEMENT_IS_FLEX,
        message = "Element of tab must be of type Flex"
    )
    public ValidationRule tabElementIsFlex() {
        return (element, ctx) -> {
            Tab self = (Tab) element;
            
            VisualElement tabElement = self.getElement();
            
            if (tabElement instanceof Flex) {
                return ValidationResult.pass();
            }
            
            return ValidationResult.fail(
                CONSTRAINT_TAB_ELEMENT_IS_FLEX,
                "Element of tab " + self.getName() + " must be of type Flex.",
                Severity.ERROR,
                self
            );
        };
    }

    /**
     * Constraint: TabElementHasLabelOrIcon
     * 
     * <p>Check: element has label or icon</p>
     */
    @Constraint(
        name = CONSTRAINT_TAB_ELEMENT_HAS_LABEL_OR_ICON,
        message = "Tab group must either have a label or an icon"
    )
    public ValidationRule tabElementHasLabelOrIcon() {
        return (element, ctx) -> {
            Tab self = (Tab) element;
            
            VisualElement tabElement = self.getElement();
            if (tabElement == null) {
                return ValidationResult.pass();
            }
            
            String label = tabElement.getLabel();
            boolean hasLabel = label != null && !label.trim().isEmpty();
            boolean hasIcon = tabElement.getIcon() != null;
            
            if (hasLabel || hasIcon) {
                return ValidationResult.pass();
            }
            
            String fqName = ctx.call(self, "getFQName");
            return ValidationResult.fail(
                CONSTRAINT_TAB_ELEMENT_HAS_LABEL_OR_ICON,
                "Tab group " + fqName + " must either have a label or an icon.",
                Severity.ERROR,
                self
            );
        };
    }
}
