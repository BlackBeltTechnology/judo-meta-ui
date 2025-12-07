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

import hu.blackbelt.judo.meta.ui.IconImage;
import hu.blackbelt.judo.zeta.annotation.Constraint;
import hu.blackbelt.judo.zeta.annotation.ValidationContext;
import hu.blackbelt.judo.zeta.validation.core.Severity;
import hu.blackbelt.judo.zeta.validation.core.ValidationResult;
import hu.blackbelt.judo.zeta.validation.core.ValidationRule;

/**
 * Validation rules for IconImage.
 * 
 * <p>Translates constraints from iconImage.evl</p>
 */
@ValidationContext(IconImage.class)
public class IconImageValidations {

    // Constraint names
    public static final String CONSTRAINT_ICON_IMAGE_HAS_ICON = "IconImageHasIcon";

    /**
     * Constraint: IconImageHasIcon
     * 
     * <p>Check: has icon defined</p>
     */
    @Constraint(
        name = CONSTRAINT_ICON_IMAGE_HAS_ICON,
        message = "Icon image must have an icon defined"
    )
    public ValidationRule iconImageHasIcon() {
        return (element, ctx) -> {
            IconImage self = (IconImage) element;
            
            if (self.getIcon() != null) {
                return ValidationResult.pass();
            }
            
            String fqName = ctx.call(self, "getFQName");
            return ValidationResult.fail(
                CONSTRAINT_ICON_IMAGE_HAS_ICON,
                "Icon image " + fqName + " must have an icon defined.",
                Severity.ERROR,
                self
            );
        };
    }
}
