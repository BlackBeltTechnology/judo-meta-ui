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

import hu.blackbelt.judo.meta.ui.Column;
import hu.blackbelt.judo.meta.ui.Table;
import hu.blackbelt.judo.zeta.annotation.Constraint;
import hu.blackbelt.judo.zeta.annotation.ValidationContext;
import hu.blackbelt.judo.zeta.validation.core.Severity;
import hu.blackbelt.judo.zeta.validation.core.ValidationResult;
import hu.blackbelt.judo.zeta.validation.core.ValidationRule;

/**
 * Validation rules for Column.
 * 
 * <p>Translates constraints from column.evl</p>
 */
@ValidationContext(Column.class)
public class ColumnValidations {

    // Constraint names
    public static final String CONSTRAINT_COLUMN_HAS_LABEL = "ColumnHasLabel";

    /**
     * Constraint: ColumnHasLabel
     * 
     * <p>Guard: container is Table</p>
     * <p>Check: has label</p>
     */
    @Constraint(
        name = CONSTRAINT_COLUMN_HAS_LABEL,
        message = "Column must have a label defined"
    )
    public ValidationRule columnHasLabel() {
        return (element, ctx) -> {
            Column self = (Column) element;
            
            // Guard: only check if container is Table
            if (!(self.eContainer() instanceof Table)) {
                return ValidationResult.pass();
            }
            
            String label = self.getLabel();
            boolean hasLabel = label != null && !label.trim().isEmpty();
            
            if (hasLabel) {
                return ValidationResult.pass();
            }
            
            String fqName = ctx.call(self, "getFQName");
            return ValidationResult.fail(
                CONSTRAINT_COLUMN_HAS_LABEL,
                "Column " + fqName + " must have a label defined.",
                Severity.ERROR,
                self
            );
        };
    }
}
