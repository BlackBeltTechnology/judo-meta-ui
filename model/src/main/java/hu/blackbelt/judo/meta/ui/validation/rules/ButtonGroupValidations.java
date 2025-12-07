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

import hu.blackbelt.judo.meta.ui.ButtonGroup;
import hu.blackbelt.judo.zeta.annotation.Constraint;
import hu.blackbelt.judo.zeta.annotation.ValidationContext;
import hu.blackbelt.judo.zeta.validation.core.Severity;
import hu.blackbelt.judo.zeta.validation.core.ValidationResult;
import hu.blackbelt.judo.zeta.validation.core.ValidationRule;

/**
 * Validation rules for ButtonGroup.
 * 
 * <p>Translates constraints from actionGroup.evl</p>
 */
@ValidationContext(ButtonGroup.class)
public class ButtonGroupValidations {

    // Constraint names
    public static final String CONSTRAINT_BUTTON_GROUP_HAS_LABEL_OR_ICON = "ButtonGroupHasLabelOrIcon";

    /**
     * Constraint: ButtonGroupHasLabelOrIcon
     * 
     * <p>Guard: featuredActions < buttons.size() (has hidden actions)</p>
     * <p>Check: has label or icon</p>
     */
    @Constraint(
        name = CONSTRAINT_BUTTON_GROUP_HAS_LABEL_OR_ICON,
        message = "Button Group has hidden actions, so it must either have a label or an icon defined"
    )
    public ValidationRule buttonGroupHasLabelOrIcon() {
        return (element, ctx) -> {
            ButtonGroup self = (ButtonGroup) element;
            
            // Guard: only check if there are hidden actions
            int featuredActions = self.getFeaturedActions();
            int totalButtons = self.getButtons().size();
            
            if (featuredActions >= totalButtons) {
                // No hidden actions, skip check
                return ValidationResult.pass();
            }
            
            // Check for label or icon
            String label = self.getLabel();
            boolean hasLabel = label != null && !label.trim().isEmpty();
            boolean hasIcon = self.getIcon() != null;
            
            if (hasLabel || hasIcon) {
                return ValidationResult.pass();
            }
            
            String fqName = ctx.call(self, "getFQName");
            return ValidationResult.fail(
                CONSTRAINT_BUTTON_GROUP_HAS_LABEL_OR_ICON,
                "Button Group " + fqName + " has hidden actions, so it must either have a label or an icon defined.",
                Severity.ERROR,
                self
            );
        };
    }
}
