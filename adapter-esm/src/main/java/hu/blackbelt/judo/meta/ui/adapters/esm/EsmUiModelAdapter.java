package hu.blackbelt.judo.meta.ui.adapters.esm;

import hu.blackbelt.judo.meta.esm.measure.Measure;
import hu.blackbelt.judo.meta.esm.measure.MeasuredType;
import hu.blackbelt.judo.meta.esm.measure.Unit;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.NamedElement;
import hu.blackbelt.judo.meta.esm.namespace.Namespace;
import hu.blackbelt.judo.meta.esm.namespace.NamespaceElement;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.*;
import hu.blackbelt.judo.meta.esm.type.*;
import hu.blackbelt.judo.meta.ui.ElementName;
import hu.blackbelt.judo.meta.ui.TypeName;
import hu.blackbelt.judo.meta.ui.adapters.UiModelAdapter;
import hu.blackbelt.judo.meta.ui.util.builder.TypeNameBuilder;
import hu.blackbelt.judo.meta.ui.util.builder.UiBuilders;

import org.eclipse.emf.common.notify.Notifier;
import org.eclipse.emf.common.util.ECollections;
import org.eclipse.emf.common.util.EList;
import org.eclipse.emf.common.util.UniqueEList;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.slf4j.Logger;

import java.lang.Class;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import static java.util.stream.Collectors.toList;

/**
 * UI Model adapter for ESM models.
 */
public class EsmUiModelAdapter implements UiModelAdapter<NamespaceElement, NamedElement, Primitive, PrimitiveTypedElement, EnumerationType, hu.blackbelt.judo.meta.esm.structure.Class, TransferObjectType, ReferenceTypedElement, Sequence> {

    private static final String NAMESPACE_SEPARATOR = "::";
    private static final Logger log = org.slf4j.LoggerFactory.getLogger(EsmUiModelAdapter.class);

    private final ResourceSet esmResourceSet;
    private final ResourceSet uiResourceSet;

    public EsmUiModelAdapter(final ResourceSet esmResourceSet, final ResourceSet uiResourceSet) {
        this.esmResourceSet = esmResourceSet;
        this.uiResourceSet = uiResourceSet;
    }


    @Override
    public Optional<TypeName> buildTypeNameFromNamedElement(final NamedElement namedElement) {
    	EObject current = namedElement;
    	NamespaceElement found = null;
    	String name = "";
    	while (current != null && found == null && current.eContainer() != null) {
    		if (current instanceof NamespaceElement) {
    			found = (NamespaceElement) current;
    		} else { 
    			if (!(current instanceof NamedElement)) {
    	            log.warn("Not a named element: {}", current.toString());
    			}
    			name =  ((NamedElement) current).getName() + (name.equals("") ? "" : ".") + name;
    			current = current.eContainer();
    		}
    	}
    	if (found == null) {
    		return Optional.empty();
    	}
    	final NamespaceElement namespaceElement = found;
    	final String namedTypeName = name;
    	    	
    	//return Optional.of(UiBuilders.newTypeNameBuilder().withNamespace(getNamespaceFQName(namespaceElement)).withName(namedTypeName));
    	return getEsmElement(Namespace.class)
                .filter(ns -> ns.getElements().contains(namespaceElement))
                .map(ns -> UiBuilders.newTypeNameBuilder().withNamespace(getNamespaceFQName(ns)).withName(namespaceElement.getName() + (namedTypeName.equals("") ? "" : ".") + namedTypeName ).build())
                .findAny();
    }

    @Override
    public Optional<TypeName> buildTypeName(final NamespaceElement namespaceElement) {
        return getEsmElement(Namespace.class)
                .filter(ns -> ns.getElements().contains(namespaceElement))
                .map(ns -> UiBuilders.newTypeNameBuilder().withNamespace(getNamespaceFQName(ns)).withName(namespaceElement.getName()).build())
                .findAny();
    }

    
    @Override
    public Optional<? extends NamespaceElement> get(ElementName elementName) {
    	final Optional<Namespace> namespace = getEsmElement(Namespace.class)
                .filter(p -> Objects.equals(getNamespaceFQName(p), 
                		elementName.getNamespace() != null ? elementName.getNamespace().replace(".", NAMESPACE_SEPARATOR) : ""))
                .findAny();

        if (namespace.isPresent()) {
            return namespace.get().getElements().stream()
                    .filter(e -> Objects.equals(e.getName(), elementName.getName()))
                    .findAny();
        } else {
            log.warn("Namespace not found: {}", elementName.getNamespace());
            return Optional.empty();
        }
    }

    public String getNamespaceFQName(Namespace namespace) {
        if (namespace instanceof NamespaceElement) {
            return EsmUtils.getNamespaceElementFQName((NamespaceElement) namespace);
        } else if (namespace instanceof Model) {
            return ((Model) namespace).getName();
        } else {
            return String.join(NAMESPACE_SEPARATOR, namespace.getElements().stream().map(NamedElement::getName).collect(toList()));
        }
    }

    @Override
    public boolean isObjectType(NamespaceElement namespaceElement) {
        return namespaceElement instanceof hu.blackbelt.judo.meta.esm.structure.Class;
    }

    @Override
    public Optional<? extends ReferenceTypedElement> getReference(hu.blackbelt.judo.meta.esm.structure.Class clazz, String referenceName) {
        // collect all classes that can have the given reference, ie. itself and all its parents
        EList<Generalization> generalizations = getAllGeneralizations(clazz);
        List<hu.blackbelt.judo.meta.esm.structure.Class> base = generalizations.stream().map(Generalization::getTarget).collect(toList());
        base.add(clazz);
        Optional<Optional<RelationFeature>> relation = base.stream()
                .filter(e -> e.getRelations().stream().anyMatch(r -> Objects.equals(referenceName, r.getName())))
                .map(e -> e.getRelations().stream().filter(r -> Objects.equals(referenceName, r.getName())).findFirst())
                .findFirst();
        return relation.orElse(Optional.empty());
    }

    private EList<Generalization> getAllGeneralizations(hu.blackbelt.judo.meta.esm.structure.Class type) {
        EList<Generalization> generalizations = new UniqueEList<>();
        generalizations.addAll(type.getGeneralizations());
        int index = 0;
        while (index < generalizations.size()) {
            for (Generalization parent : generalizations.get(index).getTarget().getGeneralizations()) {
                if (!generalizations.contains(parent)) {
                    generalizations.add(parent);
                }
            }
            index++;
        }
        return generalizations;
    }

    @Override
    public Optional<? extends PrimitiveTypedElement> getAttribute(hu.blackbelt.judo.meta.esm.structure.Class clazz, String attributeName) {
        EList<Generalization> generalizations = getAllGeneralizations(clazz);
        List<hu.blackbelt.judo.meta.esm.structure.Class> base = generalizations.stream().map(Generalization::getTarget).collect(toList());
        base.add(clazz);
        Optional<Optional<DataFeature>> attribute = base.stream()
                .filter(e -> e.getAttributes().stream().anyMatch(a -> Objects.equals(attributeName, a.getName()))) // classes having the attribute
                .map(e -> e.getAttributes().stream().filter(a -> Objects.equals(attributeName, a.getName())).findFirst()) // get the first matching attribute
                .findFirst();
        return attribute.orElse(Optional.empty());
    }

    @Override
    public Optional<? extends Primitive> getAttributeType(PrimitiveTypedElement attribute) {
        return Optional.ofNullable(attribute.getDataType());
    }

    @Override
    public Optional<? extends Primitive> getAttributeType(hu.blackbelt.judo.meta.esm.structure.Class clazz, String attributeName) {
        return getAttribute(clazz, attributeName).map(PrimitiveTypedElement::getDataType);
    }

    @Override
    public boolean isCollectionReference(ReferenceTypedElement reference) {
        return reference.getUpper() == -1 || reference.getUpper() > 1;
    }

    @Override
    public hu.blackbelt.judo.meta.esm.structure.Class getTarget(ReferenceTypedElement reference) {
        return reference.getTarget();
    }

    @Override
    public Collection<? extends hu.blackbelt.judo.meta.esm.structure.Class> getSuperTypes(hu.blackbelt.judo.meta.esm.structure.Class clazz) {
        return getAllGeneralizations(clazz).stream().map(Generalization::getTarget).collect(Collectors.toList());
    }

    @Override
    public boolean isNumeric(Primitive primitive) {
        return primitive instanceof NumericType;
    }

    @Override
    public boolean isInteger(Primitive primitive) {
        return isNumeric(primitive) && ((NumericType) primitive).getScale() == 0;
    }

    @Override
    public boolean isDecimal(Primitive primitive) {
        return isNumeric(primitive) && ((NumericType) primitive).getScale() > 0;
    }

    @Override
    public boolean isBoolean(Primitive primitive) {
        return primitive instanceof BooleanType;
    }

    @Override
    public boolean isString(Primitive primitive) {
        return primitive instanceof StringType;
    }

    @Override
    public boolean isEnumeration(Primitive primitive) {
        return primitive instanceof EnumerationType;
    }

    @Override
    public boolean isDate(Primitive primitive) {
        return primitive instanceof DateType;
    }

    @Override
    public boolean isTimestamp(Primitive primitive) {
        return primitive instanceof TimestampType;
    }

    @Override
    public boolean isCustom(Primitive primitive) {
        return !isBoolean(primitive)
                && !isNumeric(primitive)
                && !isString(primitive)
                && !isEnumeration(primitive)
                && !isDate(primitive)
                && !isTimestamp(primitive);
    }

    @Override
    public boolean contains(EnumerationType enumeration, String memberName) {
        return enumeration.getMembers().stream().filter(member -> Objects.equals(member.getName(), memberName)).findAny().isPresent();
    }

    @Override
    public EList<hu.blackbelt.judo.meta.esm.structure.Class> getAllEntityTypes() {
        return ECollections.asEList(getEsmElement(hu.blackbelt.judo.meta.esm.structure.EntityType.class).collect(toList()));
    }

    @Override
    public EList<EnumerationType> getAllEnums() {
        return ECollections.asEList(getEsmElement(EnumerationType.class).collect(toList()));
    }

    @Override
    public EList<NamespaceElement> getAllStaticSequences() {
        return ECollections.asEList(getEsmElement(NamespaceSequence.class).collect(toList()));
    }

    @Override
    public Optional<? extends Sequence> getSequence(hu.blackbelt.judo.meta.esm.structure.Class clazz, String sequenceName) {
    	if (clazz instanceof EntityType) {
    		return ((EntityType) clazz).getSequences().stream().filter(s -> Objects.equals(s.getName(), sequenceName)).findAny();
    	} else {
    		return Optional.empty();
    	}
    }

    @Override
    public boolean isSequence(NamespaceElement namespaceElement) {
        return namespaceElement instanceof Sequence;
    }

    @Override
    public boolean isDerivedAttribute(PrimitiveTypedElement attribute) {
        return attribute instanceof DataMember && ((DataMember) attribute).getMemberType() == MemberType.DERIVED;
    }

    @Override
    public Optional<String> getAttributeGetter(PrimitiveTypedElement attribute) {
        Optional<String> result = Optional.empty();
        if (isDerivedAttribute(attribute)) {
            result = Optional.of(((DataMember) attribute).getGetterExpression());
        }
        return result;
    }

    @Override
    public boolean isDerivedReference(ReferenceTypedElement reference) {
        if (reference instanceof OneWayRelationMember) {
            return ((OneWayRelationMember) reference).getMemberType() == MemberType.DERIVED;
        } else {
            return false;
        }
    }

    @Override
    public Optional<String> getReferenceGetter(ReferenceTypedElement reference) {
        Optional<String> result = Optional.empty();
        if (isDerivedReference(reference)) {
            if (reference instanceof StaticNavigation) {
                result = Optional.of(((StaticNavigation) reference).getGetterExpression());
            } else if (reference instanceof OneWayRelationMember) {
                result = Optional.of(((OneWayRelationMember) reference).getGetterExpression());
            }
        }
        return result;
    }

    <T> Stream<T> getEsmElement(final Class<T> clazz) {
        final Iterable<Notifier> esmContents = esmResourceSet::getAllContents;
        return StreamSupport.stream(esmContents.spliterator(), true)
                .filter(e -> clazz.isAssignableFrom(e.getClass())).map(e -> (T) e);
    }

    Optional<Unit> getUnit(final hu.blackbelt.judo.meta.esm.structure.Class objectType, final String attributeName) {
        final Optional<Optional<Unit>> unit = objectType.getAttributes().stream()
                .filter(a -> Objects.equals(a.getName(), attributeName))
                .map(a -> getUnit(a))
                .findAny();
        if (unit.isPresent()) {
            return unit.get();
        } else {
            log.error("Attribute not found: {}", attributeName);
            return Optional.empty();
        }
    }

    Optional<Unit> getUnit(final DataFeature attribute) {
        if (attribute.getDataType() instanceof MeasuredType) {
            return Optional.ofNullable(((MeasuredType) attribute.getDataType()).getStoreUnit());
        } else {
            return Optional.empty();
        }
    }

    @Override
    public EList<hu.blackbelt.judo.meta.esm.structure.Class> getContainerTypesOf(hu.blackbelt.judo.meta.esm.structure.Class clazz) {
        return ECollections.asEList(getEsmElement(hu.blackbelt.judo.meta.esm.structure.Class.class)
                .filter(
                        container -> container.getRelations().stream()
                                .anyMatch(relation -> (relation instanceof OneWayRelationMember)
                                        && ((OneWayRelationMember) relation).isComposition()
                                        && EcoreUtil.equals(relation.getTarget(), clazz)))
                .flatMap(
                        container -> Stream.concat(
                                getAllGeneralizations(container).stream().map(Generalization::getTarget),
                                Collections.singleton(container).stream()))
                .collect(toList()));
    }

    @Override
    public EList<TransferObjectType> getAllTransferObjectTypes() {
        return ECollections.asEList(getEsmElement(TransferObjectType.class).collect(toList()));
    }
    
	@Override
	public Optional<hu.blackbelt.judo.meta.esm.structure.Class> getEntityTypeOfTransferObjectRelationTarget(hu.blackbelt.judo.meta.ui.NamedElement transferObjectName,
			String transferObjectRelationName) {
		
		Optional<? extends NamespaceElement> transferObjectType = get(transferObjectName.getBinding());
		
		if (!transferObjectType.isPresent()) {
			return Optional.empty();
		} else if (transferObjectType.get() instanceof hu.blackbelt.judo.meta.esm.structure.Class) {
			
			 Optional<? extends ReferenceTypedElement> transferObjectRelation = getReference((hu.blackbelt.judo.meta.esm.structure.Class)transferObjectType.get(), transferObjectRelationName);
			 
			 if (!transferObjectRelation.isPresent()) {
				 return Optional.empty();
			 } else {
				 TransferObjectType transferObjectRelationTarget = (TransferObjectType)getTarget(transferObjectRelation.get());
				 if (transferObjectRelationTarget.isMapped()) {
					 return Optional.of(transferObjectRelationTarget.getMapping().getTarget());
				 } else {
					 return Optional.empty();
				 }
			 }
		} else {
			return Optional.empty();
		}
	}

	@Override
	public boolean isCollectionReference(hu.blackbelt.judo.meta.ui.NamedElement elementName, String referenceName) {
		Optional<? extends NamespaceElement> element = this.get(elementName.getBinding());
		
		if (element.isPresent()) {
			if (element.get() instanceof hu.blackbelt.judo.meta.esm.structure.Class) {
				Optional<? extends ReferenceTypedElement> reference = getReference((hu.blackbelt.judo.meta.esm.structure.Class)element.get(), referenceName);
				if (reference.isPresent()) {
					return isCollectionReference(reference.get());
				} else {
					return false;
				}
			} else {
				return false;
			}
		} else {
			return false;
		}
	}	
}
