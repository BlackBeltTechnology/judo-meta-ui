package hu.blackbelt.judo.meta.ui.cli;

import java.util.Optional;
import java.util.stream.Stream;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.util.EcoreUtil;

import hu.blackbelt.judo.cli.api.FqnCache;
import hu.blackbelt.judo.cli.api.FqnResolver;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.Frame;
import hu.blackbelt.judo.meta.ui.NamedElement;
import hu.blackbelt.judo.meta.ui.Theme;
import hu.blackbelt.judo.meta.ui.VisualElement;
import hu.blackbelt.judo.meta.ui.data.MimeType;

/**
 * UI FQN resolver implementation.
 * <p>
 * Implements {@link FqnResolver} from model-cli-api for type-safe FQN resolution.
 * Uses {@link FqnCache} for lazy loading - elements are only loaded when actually requested.
 * <p>
 * UI model elements extend {@link NamedElement} which provides {@code getFQName()} method.
 */
public class UiFqnResolverImpl implements FqnResolver {

    private ResourceSet resourceSet;
    private FqnCache cache;

    @Override
    public void bind(ResourceSet resourceSet) {
        this.resourceSet = resourceSet;
        this.cache = FqnCache.getCache(resourceSet, this::computeFqn);
    }

    @Override
    public void unbind() {
        if (resourceSet != null) {
            FqnCache.invalidate(resourceSet);
        }
        this.resourceSet = null;
        this.cache = null;
    }

    @Override
    public boolean isBound() {
        return resourceSet != null;
    }

    @Override
    public String getModelType() {
        return "ui";
    }

    @Override
    public Optional<EObject> resolve(String fqn) {
        if (cache == null) {
            return Optional.empty();
        }
        return cache.resolve(fqn);
    }

    @Override
    public Stream<String> getFqnCollection() {
        if (cache == null) {
            return Stream.empty();
        }
        return cache.getFqnCollection();
    }

    @Override
    public Optional<String> getFqn(EObject eObject) {
        if (cache == null) {
            return Optional.empty();
        }
        return cache.getFqn(eObject);
    }

    @Override
    public Stream<String> findByPattern(String pattern) {
        if (cache == null) {
            return Stream.empty();
        }
        return cache.findByPattern(pattern);
    }

    @Override
    public Optional<EObject> resolveByXmiId(String xmiId) {
        if (xmiId == null || resourceSet == null) {
            return Optional.empty();
        }
        // Try to find by URI fragment
        for (var resource : resourceSet.getResources()) {
            EObject obj = resource.getEObject(xmiId);
            if (obj != null) {
                return Optional.of(obj);
            }
        }
        return Optional.empty();
    }

    private Optional<String> computeFqn(EObject eObject) {
        // Application is top-level - just use its name
        if (eObject instanceof Application application) {
            return Optional.ofNullable(application.getName());
        }

        // MimeType uses type/subType format (similar to ESM)
        if (eObject instanceof MimeType mimeType) {
            String type = mimeType.getType();
            String subType = mimeType.getSubType();
            if (type != null && subType != null) {
                return Optional.of(type + "/" + subType);
            }
        }

        // Theme is contained in Application, has no name - use container's name
        if (eObject instanceof Theme) {
            EObject container = eObject.eContainer();
            if (container instanceof Application application) {
                String appName = application.getName();
                if (appName != null && !appName.isBlank()) {
                    return Optional.of(appName + "::Theme");
                }
            }
        }

        // Frame is contained in Flex (which extends NamedElement) - use container's FQN
        if (eObject instanceof Frame) {
            EObject container = eObject.eContainer();
            if (container instanceof NamedElement namedContainer) {
                String containerFqn = namedContainer.getFQName();
                if (containerFqn != null && !containerFqn.isBlank()) {
                    return Optional.of(containerFqn + "::Frame");
                }
            }
        }

        // All NamedElements have getFQName() which computes FQN by traversing containment
        if (eObject instanceof NamedElement namedElement) {
            String fqName = namedElement.getFQName();
            if (fqName != null && !fqName.isBlank()) {
                return Optional.of(fqName);
            }
            // Fallback to just name if getFQName() returned null/blank
            String name = namedElement.getName();
            if (name != null && !name.isBlank()) {
                return Optional.of(name);
            }
        }

        // VisualElement extends NamedElement, but keep this for safety
        if (eObject instanceof VisualElement visualElement) {
            String name = visualElement.getName();
            if (name != null && !name.isBlank()) {
                return Optional.of(name);
            }
        }

        // For elements without proper names (Size, Align, Theme, etc.),
        // fall back to xmi:id which allows tracing even if not queryable by FQN
        return Optional.of(EcoreUtil.getURI(eObject).toString());
    }
}
