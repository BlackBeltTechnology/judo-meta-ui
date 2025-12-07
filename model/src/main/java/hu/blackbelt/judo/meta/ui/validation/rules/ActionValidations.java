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

import hu.blackbelt.judo.meta.ui.*;
import hu.blackbelt.judo.zeta.annotation.Constraint;
import hu.blackbelt.judo.zeta.annotation.ValidationContext;
import hu.blackbelt.judo.zeta.validation.core.Severity;
import hu.blackbelt.judo.zeta.validation.core.ValidationResult;
import hu.blackbelt.judo.zeta.validation.core.ValidationRule;
import org.eclipse.emf.ecore.EObject;

/**
 * Validation rules for Action.
 * 
 * <p>Translates constraints from action.evl</p>
 */
@ValidationContext(Action.class)
public class ActionValidations {

    // Constraint names
    public static final String CONSTRAINT_ACTION_CONTAINER_SAME_WITH_ACTION_DEFINITION = "ActionContainerSameWithActionDefinition";

    /**
     * Constraint: ActionContainerSameWithActionDefinition
     * 
     * <p>Check: action container must match actionDefinition's container</p>
     */
    @Constraint(
        name = CONSTRAINT_ACTION_CONTAINER_SAME_WITH_ACTION_DEFINITION,
        message = "Page Container of action must match with the referenced actionDefinition's page container"
    )
    public ValidationRule actionContainerSameWithActionDefinition() {
        return (element, ctx) -> {
            Action self = (Action) element;
            EObject container = self.eContainer();
            
            // If container is NavigationController, pass
            if (container instanceof NavigationController) {
                return ValidationResult.pass();
            }
            
            // If container is PageDefinition, check matching
            if (container instanceof PageDefinition) {
                PageDefinition pageDefinition = (PageDefinition) container;
                ActionDefinition actionDefinition = self.getActionDefinition();
                
                if (actionDefinition == null) {
                    return ValidationResult.pass();
                }
                
                EObject actionDefContainer = actionDefinition.eContainer();
                PageContainer pageContainer = pageDefinition.getContainer();
                
                // Check if containers match
                if (pageContainer == actionDefContainer) {
                    return ValidationResult.pass();
                }
                
                // Check if actionDefinition's container's pageContainer matches
                if (actionDefContainer instanceof PageContainer) {
                    PageContainer actionDefPageContainer = (PageContainer) actionDefContainer;
                    if (pageContainer == actionDefPageContainer) {
                        return ValidationResult.pass();
                    }
                }
                
                // Try to get the page container of action definition's container
                PageContainer actionDefPageContainerIndirect = getPageContainer(actionDefContainer);
                if (pageContainer == actionDefPageContainerIndirect) {
                    return ValidationResult.pass();
                }
                
                String selfId = ctx.call(self, "getId");
                String selfFQName = ctx.call(self, "getFQName");
                String pageContainerName = pageContainer != null ? pageContainer.getName() : "<null>";
                String actionDefPageContainerName = actionDefPageContainerIndirect != null 
                    ? actionDefPageContainerIndirect.getName() : "<null>";
                
                return ValidationResult.fail(
                    CONSTRAINT_ACTION_CONTAINER_SAME_WITH_ACTION_DEFINITION,
                    "Page Container of action ID: " + selfId + " Name: " + selfFQName + 
                    " have to match with the referenced actionDefinition's page container. (" +
                    pageContainerName + " -- " + actionDefPageContainerName + ")",
                    Severity.ERROR,
                    self
                );
            }
            
            return ValidationResult.pass();
        };
    }

    /**
     * Helper to get the PageContainer from an element by traversing up the hierarchy.
     */
    private PageContainer getPageContainer(EObject element) {
        if (element == null) {
            return null;
        }
        if (element instanceof PageContainer) {
            return (PageContainer) element;
        }
        return getPageContainer(element.eContainer());
    }
}
