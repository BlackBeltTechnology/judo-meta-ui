package hu.blackbelt.judo.meta.ui.adapters;

import hu.blackbelt.judo.meta.ui.ElementName;
import hu.blackbelt.judo.meta.ui.NamedElement;
import hu.blackbelt.judo.meta.ui.TypeName;

import java.util.Collection;
import java.util.Optional;

import org.eclipse.emf.common.util.EList;
import org.eclipse.emf.ecore.EObject;

/**
 * UI model adapter. This interface is used to resolve UI element meta informations on specific metamodels.
 *
 * @param <NSE>  name space element element
 * @param <NE>  named element element
 * @param <P>   primitive
 * @param <PTE> primitive typed element (ie. attribute)
 * @param <E>   enumeration
 * @param <C>   class
 * @param <AP>  transfer object type
 * @param <RTE> reference typed element (ie. reference)
 * @param <S> sequence
 */
public interface UiModelAdapter<NSE, NE, P extends NSE, PTE, E extends P, C extends NSE, AP extends NSE, RTE, S> {


    /**
     * Get type name (defined by ui metamodel) of a given named element (in underlying data model). Type name
     * won't be added to any resource.
     *
     * @param namedelement namespace element
     * @return type name
     */
    Optional<TypeName> buildTypeNameFromNamedElement(NE namedElement);

    /**
     * Get type name (defined by ui metamodel) of a given namespace element (in underlying data model). Type name
     * won't be added to any resource.
     *
     * @param namespaceElement namespace element
     * @return type name
     */
    Optional<TypeName> buildTypeName(NSE namespaceElement);

    /**
     * Get a namespace element by element name.
     *
     * @param elementName element name
     * @return namespace element
     */
    Optional<? extends NSE> get(ElementName elementName);

    /**
     * Check of a given namespace element represents an object (in binding).
     *
     * @param namespaceElement namespace element
     * @return <code>true</code> if namespace element is an object (ie. entity type), <code>false</code> otherwise
     */
    boolean isObjectType(NSE namespaceElement);

    /**
     * Get reference of a given (object) type by name.
     *
     * @param clazz         object type
     * @param referenceName reference name
     * @return reference
     */
    Optional<? extends RTE> getReference(C clazz, String referenceName);

    /**
     * Check multiplicity of a reference typed element.
     *
     * @param reference reference
     * @return <code>true</code> if reference is collection, <code>false</code> otherwise
     */
    boolean isCollectionReference(RTE reference);

    /**
     * Get target (object) type of a reference.
     *
     * @param reference reference
     * @return object type
     */
    C getTarget(RTE reference);

    /**
     * Get attribute of a given (object) type by name.
     *
     * @param clazz         object type
     * @param attributeName attribute name
     * @return attribute
     */
    Optional<? extends PTE> getAttribute(C clazz, String attributeName);

    /**
     * Get (primitive) type of an attribute.
     *
     * @param attribute     attribute
     * @return attribute type
     */
    Optional<? extends P> getAttributeType(PTE attribute);

    /**
     * Get (primitive) type of an attribute.
     *
     * @param clazz         object type
     * @param attributeName attribute name
     * @return attribute type
     */
    Optional<? extends P> getAttributeType(C clazz, String attributeName);

    /**
     * Get super types of a(n object) type. Empty collection is returned in case of no supertypes.
     *
     * @param clazz object type
     * @return super types
     */
    Collection<? extends C> getSuperTypes(C clazz);

    /**
     * Check if a primitive type is numeric.
     *
     * @param primitive primitive type
     * @return <code>true</code> if type is numeric, <code>false</code> otherwise
     */
    boolean isNumeric(P primitive);

    /**
     * Check if a primitive type is integer.
     *
     * @param primitive primitive type
     * @return <code>true</code> if type is integer, <code>false</code> otherwise
     */
    boolean isInteger(P primitive);

    /**
     * Check if a primitive type is decimal.
     *
     * @param primitive primitive type
     * @return <code>true</code> if type is decimal, <code>false</code> otherwise
     */
    boolean isDecimal(P primitive);

    /**
     * Check if a primitive type is boolean.
     *
     * @param primitive primitive type
     * @return <code>true</code> if type is boolean, <code>false</code> otherwise
     */
    boolean isBoolean(P primitive);

    /**
     * Check if a primitive type is string.
     *
     * @param primitive primitive type
     * @return <code>true</code> if type is string, <code>false</code> otherwise
     */
    boolean isString(P primitive);

    /**
     * Check if a primitive type is enumeration.
     *
     * @param primitive primitive type
     * @return <code>true</code> if type is enumeration, <code>false</code> otherwise
     */
    boolean isEnumeration(P primitive);

    /**
     * Check if a primitive type is date.
     *
     * @param primitive primitive type
     * @return <code>true</code> if type is date, <code>false</code> otherwise
     */
    boolean isDate(P primitive);

    /**
     * Check if a primitive type is timestamp.
     *
     * @param primitive primitive type
     * @return <code>true</code> if type is timestamp, <code>false</code> otherwise
     */
    boolean isTimestamp(P primitive);

    /**
     * Check if a primitive type is custom (has no build-in support by UI).
     *
     * @param primitive primitive
     * @return <code>true</code> if type is custom, <code>false</code> otherwise
     */
    boolean isCustom(P primitive);

    /**
     * Check if an enumeration contains a member (by name)
     * @param enumeration enumeration
     * @param memberName  member name
     * @return <code>true</code> if enumeration contains member, <code>false</code> otherwise
     */
    boolean contains(E enumeration, String memberName);

    /**
     * Get all element names that can be used as container of clazz.
     *
     * @param clazz containment class
     * @return all possible container classes
     */
    EList<C> getContainerTypesOf(C clazz);

    /**
     * Get all classes that can be types in expression.
     *
     * @return list of classes
     */
    EList<C> getAllEntityTypes();

    EList<E> getAllEnums();

    EList<NSE> getAllStaticSequences();

    EList<AP> getAllTransferObjectTypes();

    /**
     * Get object sequence by name.
     *
     * @param clazz         object type
     * @param sequenceName attribute name
     * @return the sequence
     */
    Optional<? extends S> getSequence(C clazz, String sequenceName);

    boolean isSequence(NSE namespaceElement);

    boolean isDerivedAttribute(PTE attribute);

    Optional<String> getAttributeGetter(PTE attribute);

    boolean isDerivedReference(RTE reference);

    Optional<String> getReferenceGetter(RTE reference);
    
    /**
     * Get the referenced (object) type. Returns the referenced class in case of referenced typed element, and returns the mapped class in case of transfer relation.
     *
     * @param elementName type name
     * @param referenceName name of referenced typed element or transfer relation
     * @return class
     */
    Optional<C> getEntityTypeOfTransferObjectRelationTarget(NamedElement transferObjectTypeName, String transferObjectRelationName);
    
    /**
     * Check multiplicity of the reference of the given element.
     *
     * @param elementName type name
     * @param referenceName name of referenced typed element or transfer relation
     * @return class
     */
    boolean isCollectionReference(NamedElement elementName, String referenceName);
}
