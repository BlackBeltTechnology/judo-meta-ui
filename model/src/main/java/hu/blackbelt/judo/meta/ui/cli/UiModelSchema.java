package hu.blackbelt.judo.meta.ui.cli;

import java.util.Optional;
import java.util.stream.Stream;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.slf4j.Logger;

import hu.blackbelt.judo.cli.api.ModelSchema;
import hu.blackbelt.judo.meta.ui.runtime.UiModel;
import hu.blackbelt.judo.meta.ui.UiPackage;

/**
 * UI model schema implementation.
 * <p>
 * Implements {@link ModelSchema} interface for cross-model GraphQL querying.
 * <p>
 * Provides:
 * <ul>
 *   <li>FQN resolution via {@link #resolve(String)}</li>
 *   <li>Model validation via {@link #validate(Logger)}</li>
 *   <li>EPackage access via {@link #getEPackages()}</li>
 * </ul>
 */
public class UiModelSchema implements ModelSchema {

    private static final UiModelSchema INSTANCE = new UiModelSchema();
    private static final String MODEL_TYPE = "ui";

    // Resolver and validator instances
    private UiFqnResolverImpl fqnResolver;
    private UiValidatorImpl validator;

    // Reference to the loaded model
    private static UiModel sharedModel;

    // Bound resource set
    private ResourceSet boundResourceSet;

    private UiModelSchema() {}

    public static UiModelSchema getInstance() {
        return INSTANCE;
    }

    /**
     * Sets the shared model instance.
     */
    public static void setSharedModel(UiModel model) {
        sharedModel = model;
    }

    /**
     * Gets the shared model instance.
     */
    public static UiModel getSharedModel() {
        return sharedModel;
    }

    // =========================================================================
    // ModelSchema interface implementation
    // =========================================================================

    @Override
    public String getModelType() {
        return MODEL_TYPE;
    }

    @Override
    public boolean isAvailable() {
        return sharedModel != null;
    }

    @Override
    public boolean supportsMutations() {
        return false;
    }

    @Override
    public void bind(ResourceSet resourceSet) {
        this.boundResourceSet = resourceSet;
        if (fqnResolver == null) {
            fqnResolver = new UiFqnResolverImpl();
        }
        fqnResolver.bind(resourceSet);
    }

    @Override
    public void unbind() {
        this.boundResourceSet = null;
        if (fqnResolver != null) {
            fqnResolver.unbind();
        }
    }

    @Override
    public boolean isBound() {
        return fqnResolver != null && fqnResolver.isBound();
    }

    @Override
    public Optional<EObject> resolve(String fqn) {
        if (fqnResolver == null) {
            return Optional.empty();
        }
        return fqnResolver.resolve(fqn);
    }

    @Override
    public Optional<String> getFqn(EObject eObject) {
        if (fqnResolver == null) {
            return Optional.empty();
        }
        return fqnResolver.getFqn(eObject);
    }

    @Override
    public Stream<String> getFqnCollection() {
        if (fqnResolver == null) {
            return Stream.empty();
        }
        return fqnResolver.getFqnCollection();
    }

    @Override
    public ValidationResult validate(Logger logger) {
        if (validator == null) {
            validator = new UiValidatorImpl();
        }
        try {
            validator.validateModel(logger, sharedModel);
            return ValidationResult.success(MODEL_TYPE);
        } catch (Exception e) {
            return ValidationResult.failure(MODEL_TYPE, e.getMessage(), e);
        }
    }

    @Override
    public ResourceSet getResourceSet() {
        return boundResourceSet;
    }

    @Override
    public Resource getResource() {
        if (sharedModel != null && sharedModel.getResourceSet() != null) {
            ResourceSet rs = sharedModel.getResourceSet();
            if (!rs.getResources().isEmpty()) {
                return rs.getResources().get(0);
            }
        }
        return ModelSchema.super.getResource();
    }

    @Override
    public Stream<EPackage> getEPackages() {
        return Stream.of(UiPackage.eINSTANCE);
    }

    // =========================================================================
    // Legacy methods for backwards compatibility
    // =========================================================================

    /**
     * Returns the FQN resolver instance.
     * @deprecated Use {@link #resolve(String)} instead
     */
    public Object getFqnResolverInstance() {
        if (fqnResolver == null) {
            fqnResolver = new UiFqnResolverImpl();
        }
        return fqnResolver;
    }

    /**
     * Returns the validator instance.
     * @deprecated Use {@link #validate(Logger)} instead
     */
    public Object getValidatorInstance() {
        if (validator == null) {
            validator = new UiValidatorImpl();
        }
        return validator;
    }
}
