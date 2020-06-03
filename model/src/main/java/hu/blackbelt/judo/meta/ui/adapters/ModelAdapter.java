package hu.blackbelt.judo.meta.ui.adapters;

import hu.blackbelt.judo.meta.ui.NamedElement;

import java.util.Optional;

import org.eclipse.emf.ecore.EObject;

/**
 * UI model adapter. This interface is used to get the related meta model element by name.
 *
 * @param <ME>  Mapped model element type
 */
public interface ModelAdapter {


	/**
	 * Get the mapped UI model element of the given adapted model element or return Optional.empty() if there is no match.
	 * @param <ME>
	 * @param expectedType
	 * @param namedElement
	 * @return
	 */
	Optional<? extends NamedElement> getUiModelNamedElementByAdaptedModelElement(EObject object);
	
}
