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

import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.NamedElement;
import hu.blackbelt.judo.zeta.annotation.Constraint;
import hu.blackbelt.judo.zeta.annotation.ValidationContext;
import hu.blackbelt.judo.zeta.validation.core.Severity;
import hu.blackbelt.judo.zeta.validation.core.ValidationResult;
import hu.blackbelt.judo.zeta.validation.core.ValidationRule;
import org.eclipse.emf.ecore.EObject;

/**
 * Validation rules for NamedElement.
 * 
 * <p>Translates constraints from namedElement.evl</p>
 */
@ValidationContext(NamedElement.class)
public class NamedElementValidations {

    // Constraint names
    public static final String CONSTRAINT_NAMED_ELEMENT_IS_UNIQUE_IN_ITS_CONTAINER = "NamedElementIsUniqueInItsContainer";
    public static final String CONSTRAINT_NAMED_ELEMENT_HAVE_TO_BE_IN_APPLICATION = "NamedElementHaveToBeInApplication";

    /** Validation context attribute mirroring the EVL {@code ignoreRootElementValidation} variable. */
    public static final String IGNORE_ROOT_ELEMENT_VALIDATION = "ignoreRootElementValidation";

    /**
     * Constraint: NamedElementIsUniqueInItsContainer
     * 
     * <p>Guard: element has a container</p>
     * <p>Check: no other NamedElement in container has the same name (case-insensitive)</p>
     */
    @Constraint(
        name = CONSTRAINT_NAMED_ELEMENT_IS_UNIQUE_IN_ITS_CONTAINER,
        message = "Named element is not unique in its container"
    )
    public ValidationRule namedElementIsUniqueInItsContainer() {
        return (element, ctx) -> {
            NamedElement self = (NamedElement) element;
            
            // Guard: must have container
            if (self.eContainer() == null) {
                return ValidationResult.pass();
            }
            
            String selfName = self.getName();
            if (selfName == null) {
                return ValidationResult.pass();
            }
            String selfNameLower = selfName.toLowerCase();
            
            // Check for duplicates in container
            for (EObject sibling : self.eContainer().eContents()) {
                if (sibling == self) {
                    continue;
                }
                if (sibling instanceof NamedElement) {
                    NamedElement other = (NamedElement) sibling;
                    String otherName = other.getName();
                    if (otherName != null && otherName.toLowerCase().equals(selfNameLower)) {
                        String selfFQName = ctx.call(self, "getFQName");
                        String containerFQName = ctx.call((NamedElement) self.eContainer(), "getFQName");
                        return ValidationResult.fail(
                            CONSTRAINT_NAMED_ELEMENT_IS_UNIQUE_IN_ITS_CONTAINER,
                            "Named element " + selfFQName + " is not unique in its container " + containerFQName,
                            Severity.ERROR,
                            self
                        );
                    }
                }
            }
            
            return ValidationResult.pass();
        };
    }

    /**
     * Constraint: NamedElementHaveToBeInApplication
     * 
     * <p>Check: has container OR is Application OR context attribute
     * {@value #IGNORE_ROOT_ELEMENT_VALIDATION} is true (EVL: {@code ignoreRootElementValidation ?: false})</p>
     */
    @Constraint(
        name = CONSTRAINT_NAMED_ELEMENT_HAVE_TO_BE_IN_APPLICATION,
        message = "Named element have to be presented in container"
    )
    public ValidationRule namedElementHaveToBeInApplication() {
        return (element, ctx) -> {
            NamedElement self = (NamedElement) element;
            
            // Pass if has container or is Application, or root-element validation is switched off
            if (self.eContainer() != null || self instanceof Application
                    || Boolean.TRUE.equals(ctx.getAttribute(IGNORE_ROOT_ELEMENT_VALIDATION))) {
                return ValidationResult.pass();
            }
            
            return ValidationResult.fail(
                CONSTRAINT_NAMED_ELEMENT_HAVE_TO_BE_IN_APPLICATION,
                "Named element " + self.getName() + " have to be presented in container",
                Severity.ERROR,
                self
            );
        };
    }
}
