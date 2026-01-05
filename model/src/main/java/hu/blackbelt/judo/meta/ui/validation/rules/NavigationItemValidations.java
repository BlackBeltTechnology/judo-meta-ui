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

import hu.blackbelt.judo.meta.ui.NavigationItem;
import hu.blackbelt.judo.zeta.annotation.Constraint;
import hu.blackbelt.judo.zeta.annotation.ValidationContext;
import hu.blackbelt.judo.zeta.validation.core.Severity;
import hu.blackbelt.judo.zeta.validation.core.ValidationResult;
import hu.blackbelt.judo.zeta.validation.core.ValidationRule;

/**
 * Validation rules for NavigationItem.
 * 
 * <p>Translates constraints from navigationItem.evl</p>
 */
@ValidationContext(NavigationItem.class)
public class NavigationItemValidations {

    // Constraint names
    public static final String CONSTRAINT_NAVIGATION_ITEM_HAS_LABEL_OR_ICON = "NavigationItemHasLabelOrIcon";

    /**
     * Constraint: NavigationItemHasLabelOrIcon
     * 
     * <p>Check: has label or icon</p>
     */
    @Constraint(
        name = CONSTRAINT_NAVIGATION_ITEM_HAS_LABEL_OR_ICON,
        message = "Navigation item must either have a label or an icon"
    )
    public ValidationRule navigationItemHasLabelOrIcon() {
        return (element, ctx) -> {
            NavigationItem self = (NavigationItem) element;
            
            String label = self.getLabel();
            boolean hasLabel = label != null && !label.trim().isEmpty();
            boolean hasIcon = self.getIcon() != null;
            
            if (hasLabel || hasIcon) {
                return ValidationResult.pass();
            }
            
            String fqName = ctx.call(self, "getFQName");
            return ValidationResult.fail(
                CONSTRAINT_NAVIGATION_ITEM_HAS_LABEL_OR_ICON,
                "Navigation item " + fqName + " must either have a label or an icon.",
                Severity.ERROR,
                self
            );
        };
    }
}
