package hu.blackbelt.judo.meta.ui.adapters.asm;

import hu.blackbelt.judo.meta.asm.runtime.AsmUtils;
import hu.blackbelt.judo.meta.ui.ElementName;
import hu.blackbelt.judo.meta.ui.NamedElement;
import hu.blackbelt.judo.meta.ui.TypeName;
import hu.blackbelt.judo.meta.ui.adapters.UiModelAdapter;
import hu.blackbelt.judo.meta.ui.util.builder.UiBuilders;

import org.eclipse.emf.common.notify.Notifier;
import org.eclipse.emf.common.util.ECollections;
import org.eclipse.emf.common.util.EList;
import org.eclipse.emf.ecore.*;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.slf4j.Logger;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import javax.xml.stream.events.Namespace;

import static java.util.stream.Collectors.toList;

/**
 * Model adapter for ASM models.
 */
public class AsmUiModelAdapter implements UiModelAdapter<EClassifier, EClassifier, EDataType, EAttribute, EEnum, EClass, EClass, EReference, EClassifier> {

    protected static final String NAMESPACE_SEPARATOR = "::";
    private static final Logger log = org.slf4j.LoggerFactory.getLogger(AsmUiModelAdapter.class);

    private final ResourceSet asmResourceSet;
    private final ResourceSet uiResourceSet;
    private final AsmUtils asmUtils;

    public AsmUiModelAdapter(final ResourceSet asmResourceSet, final ResourceSet uiResourceSet) {
        this.asmResourceSet = asmResourceSet;
        this.uiResourceSet = uiResourceSet;

        asmUtils = new AsmUtils(asmResourceSet);
    }

    @Override
    public Optional<TypeName> buildTypeNameFromNamedElement(final EClassifier namedElement) {
    	final EClassifier namespaceElement = namedElement;
    	return getAsmElement(EPackage.class)
                .filter(ns -> ns.getEClassifiers().contains(namespaceElement))
                .map(ns -> UiBuilders.newTypeNameBuilder().withNamespace(AsmUtils.getPackageFQName(ns).replace(".", NAMESPACE_SEPARATOR)).withName(namespaceElement.getName()).build())
                .findAny();
    }

    @Override
    public Optional<TypeName> buildTypeName(final EClassifier namespaceElement) {
        return getAsmElement(EPackage.class)
                .filter(ns -> ns.getEClassifiers().contains(namespaceElement))
                .map(ns -> UiBuilders.newTypeNameBuilder().withNamespace(AsmUtils.getPackageFQName(ns).replace(".", NAMESPACE_SEPARATOR)).withName(namespaceElement.getName()).build())
                .findAny();
    }

    @Override
    public Optional<? extends EClassifier> get(final ElementName elementName) {
    	final Optional<EPackage> namespace = getAsmElement(EPackage.class)
                .filter(p -> Objects.equals(AsmUtils.getPackageFQName(p), elementName.getNamespace().replace(NAMESPACE_SEPARATOR, ".")))
                .findAny();

        if (namespace.isPresent()) {
            return namespace.get().getEClassifiers().stream()
                    .filter(e -> Objects.equals(e.getName(), elementName.getName()))
                    .findAny();
        } else {
            log.warn("Namespace not found: {}", elementName.getNamespace());
            return Optional.empty();
        }
    }

    @Override
    public boolean isObjectType(final EClassifier namespaceElement) {
        return namespaceElement instanceof EClass;
    }

    @Override
    public Optional<? extends EReference> getReference(final EClass clazz, final String referenceName) {
        return clazz.getEAllReferences().stream().filter(r -> Objects.equals(r.getName(), referenceName)).findAny();
    }

    @Override
    public boolean isCollectionReference(EReference reference) {
        return reference.isMany();
    }

    @Override
    public EClass getTarget(final EReference reference) {
        return reference.getEReferenceType();
    }

    @Override
    public Optional<? extends EAttribute> getAttribute(final EClass clazz, final String attributeName) {
        return clazz.getEAllAttributes().stream().filter(r -> Objects.equals(r.getName(), attributeName)).findAny();
    }

    @Override
    public Optional<? extends EDataType> getAttributeType(EAttribute attribute) {
        return Optional.ofNullable(attribute.getEAttributeType());
    }

    @Override
    public Optional<? extends EDataType> getAttributeType(final EClass clazz, final String attributeName) {
        return getAttribute(clazz, attributeName).map(EAttribute::getEAttributeType);
    }

    @Override
    public Collection<? extends EClass> getSuperTypes(final EClass clazz) {
        return clazz.getEAllSuperTypes();
    }

    @Override
    public boolean isNumeric(final EDataType primitive) {
        return AsmUtils.isNumeric(primitive);
    }

    @Override
    public boolean isInteger(final EDataType primitive) {
        return AsmUtils.isInteger(primitive);
    }

    @Override
    public boolean isDecimal(final EDataType primitive) {
        return AsmUtils.isDecimal(primitive);
    }

    @Override
    public boolean isBoolean(final EDataType primitive) {
        return AsmUtils.isBoolean(primitive);
    }

    @Override
    public boolean isString(final EDataType primitive) {
        return AsmUtils.isString(primitive);
    }

    @Override
    public boolean isEnumeration(final EDataType primitive) {
        return AsmUtils.isEnumeration(primitive);
    }

    @Override
    public boolean isDate(EDataType primitive) {
        return AsmUtils.isDate(primitive);
    }

    @Override
    public boolean isTimestamp(EDataType primitive) {
        return AsmUtils.isTimestamp(primitive);
    }

    @Override
    public boolean isCustom(EDataType primitive) {
        return !AsmUtils.isBoolean(primitive)
                && !AsmUtils.isNumeric(primitive)
                && !AsmUtils.isString(primitive)
                && !AsmUtils.isEnumeration(primitive)
                && !AsmUtils.isDate(primitive)
                && !AsmUtils.isTimestamp(primitive);
    }

    @Override
    public boolean contains(final EEnum enumeration, final String memberName) {
        return enumeration.getELiterals().stream().filter(l -> Objects.equals(l.getLiteral(), memberName)).findAny().isPresent();
    }

    @Override
    public EList<EClass> getAllEntityTypes() {
        return ECollections.asEList(getAsmElement(EClass.class)
                .filter(c -> AsmUtils.isEntityType(c))
                .collect(toList()));
    }

    @Override
    public EList<EEnum> getAllEnums() {
        return ECollections.asEList(getAsmElement(EEnum.class)
                .filter(e -> AsmUtils.isEnumeration(e))
                .collect(toList()));
    }

    @Override
    public EList<EClassifier> getAllStaticSequences() {
        // TODO
        return ECollections.emptyEList();
    }

    @Override
    public Optional<? extends EClassifier> getSequence(EClass clazz, String sequenceName) {
        // TODO
        return Optional.empty();
    }

    @Override
    public boolean isSequence(EClassifier namespaceElement) {
        // TODO
        return false;
    }

    @Override
    public boolean isDerivedAttribute(EAttribute attribute) {
        return attribute.isDerived();
    }

    @Override
    public Optional<String> getAttributeGetter(EAttribute attribute) {
        return AsmUtils.getExtensionAnnotationCustomValue(attribute, "expression", "getter", false);
    }

    @Override
    public boolean isDerivedReference(EReference reference) {
        return reference.isDerived();
    }

    @Override
    public Optional<String> getReferenceGetter(EReference reference) {
        return AsmUtils.getExtensionAnnotationCustomValue(reference, "expression", "getter", false);
    }

    protected <T> Stream<T> getAsmElement(final Class<T> clazz) {
        final Iterable<Notifier> asmContents = asmResourceSet::getAllContents;
        return StreamSupport.stream(asmContents.spliterator(), true)
                .filter(e -> clazz.isAssignableFrom(e.getClass())).map(e -> (T) e);
    }

    @Override
    public EList<EClass> getContainerTypesOf(final EClass clazz) {
        return ECollections.asEList(asmUtils.all(EClass.class)
                .filter(container -> container.getEAllContainments().stream().anyMatch(c -> EcoreUtil.equals(c.getEReferenceType(), clazz)))
                .flatMap(container -> Stream.concat(container.getEAllSuperTypes().stream(), Collections.singleton(container).stream()))
                .collect(toList()));
    }

    @Override
    public EList<EClass> getAllTransferObjectTypes() {
        return ECollections.asEList(getAsmElement(EClass.class)
                .filter(c -> !AsmUtils.isEntityType(c) || asmUtils.isMappedTransferObjectType(c))
                .collect(toList()));
    }

    public AsmUtils getAsmUtils() {
        return asmUtils;
    }

	@Override
	public Optional<EClass> getEntityTypeOfTransferObjectRelationTarget(NamedElement transferObjectTypeName,
			String transferObjectRelationName) {

		Optional<? extends EClassifier> transferObjectType = this.get(transferObjectTypeName.getBinding());

		if (!transferObjectType.isPresent()) {
			
			return Optional.empty();
			
		} else if (transferObjectType.get() instanceof EClass) {

			Optional<? extends EReference> eReference = this.getReference((EClass) transferObjectType.get(),
					transferObjectRelationName);

			if (!eReference.isPresent()) {
				return Optional.empty();
			} else {
				EClass referenceTarget = getTarget(eReference.get());

				if (asmUtils.isEntityType(referenceTarget)) {
					
					return Optional.of(referenceTarget);
					
				} else if (asmUtils.isMappedTransferObjectType(referenceTarget)) {
					
					return asmUtils.getMappedEntityType(referenceTarget);
					
				} else {
					return Optional.empty();
				}
			}
			
		} else {
			return Optional.empty();
		}
	}

	@Override
	public boolean isCollectionReference(NamedElement namedElement, String referenceName) {
		
		Optional<? extends EClassifier> element = this.get(namedElement.getBinding());

		if (element.isPresent() && element.get() instanceof EClass) {
			
			Optional<? extends EReference> reference = getReference((EClass) element.get(), referenceName);
			
			if (reference.isPresent()) {
				return isCollectionReference(reference.get());
			} else {
				return false;
			}
		} else {
			return false;
		}
	}
}
