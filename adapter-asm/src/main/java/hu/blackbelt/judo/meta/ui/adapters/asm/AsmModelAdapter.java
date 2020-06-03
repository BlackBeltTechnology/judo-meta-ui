package hu.blackbelt.judo.meta.ui.adapters.asm;

import hu.blackbelt.judo.meta.asm.runtime.AsmUtils;
import hu.blackbelt.judo.meta.ui.NamedElement;
import hu.blackbelt.judo.meta.ui.adapters.ModelAdapter;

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

import static java.util.stream.Collectors.toList;

/**
 * Model adapter for ASM models.
 */
public class AsmModelAdapter implements ModelAdapter {

    protected static final String NAMESPACE_SEPARATOR = "::";
    private static final Logger log = org.slf4j.LoggerFactory.getLogger(AsmModelAdapter.class);

    private final ResourceSet asmResourceSet;
    private final ResourceSet uiResourceSet;
    private final AsmUtils asmUtils;

    public AsmModelAdapter(final ResourceSet asmResourceSet, final ResourceSet uiResourceSet) {
        this.asmResourceSet = asmResourceSet;
        this.uiResourceSet = uiResourceSet;

        asmUtils = new AsmUtils(asmResourceSet);
    }

    public AsmUtils getAsmUtils() {
        return asmUtils;
    }

	@Override
	public Optional<? extends NamedElement> getUiModelNamedElementByAdaptedModelElement(EObject object) {
		return null;
	}

}
