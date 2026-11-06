package hu.blackbelt.judo.meta.ui.validation.extensions;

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

import hu.blackbelt.judo.meta.ui.NamedElement;
import hu.blackbelt.judo.zeta.annotation.Cached;
import hu.blackbelt.judo.zeta.annotation.ExtensionMethod;
import org.eclipse.emf.ecore.EObject;

/**
 * Extension methods for NamedElement.
 * Provides cached helper operations used in validation rules.
 */
@ExtensionMethod(NamedElement.class)
public class NamedElementExtensions {

    /**
     * Get the fully qualified name of a NamedElement.
     * Builds the FQN by traversing the container hierarchy.
     *
     * @param self the element
     * @return the fully qualified name
     */
    @Cached
    public String getFQName(NamedElement self) {
        StringBuilder fqName = new StringBuilder();
        buildFQName(self, fqName);
        return fqName.toString();
    }

    private void buildFQName(EObject element, StringBuilder fqName) {
        if (element == null) {
            return;
        }
        
        EObject container = element.eContainer();
        if (container instanceof NamedElement) {
            buildFQName(container, fqName);
            if (fqName.length() > 0) {
                fqName.append("::");
            }
        }
        
        if (element instanceof NamedElement) {
            String name = ((NamedElement) element).getName();
            fqName.append(name != null ? name : "<unnamed>");
        }
    }

    /**
     * Get the XMI ID of an element.
     *
     * @param self the element
     * @return the XMI resource ID, or null if not available
     */
    @Cached
    public String getId(NamedElement self) {
        if (self.eResource() != null) {
            return self.eResource().getURIFragment(self);
        }
        return null;
    }
}
