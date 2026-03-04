# osgi Specification

## Purpose
Repackages the UI metamodel as a standalone OSGi bundle, enabling use outside Eclipse in transformation pipelines and other OSGi-based environments. Provides automatic discovery and registration of `UiModel` instances from OSGi bundles.

## Architecture
The module wraps the `model` module's packages and exports them as an OSGi bundle. The central component is `UiModelBundleTracker`, an OSGi Declarative Services component that monitors bundles for a `Ui-Models` manifest header and automatically loads and registers UI models as OSGi services.

Key classes:
- `UiModelBundleTracker` — OSGi component that tracks bundles, loads models, and registers/unregisters services
- Inner classes: `UiBundlePredicate`, `UiRegisterCallback`, `UiUnregisterCallback`

## Requirements

### Requirement: Bundle-Based Model Discovery
`UiModelBundleTracker` SHALL automatically discover bundles containing UI models via the `Ui-Models` manifest header.

#### Scenario: Bundle with Ui-Models header arrives
- **GIVEN** an OSGi bundle with a `Ui-Models` manifest header containing model file paths and names
- **WHEN** the bundle is activated in the OSGi container
- **THEN** `UiModelBundleTracker` detects the bundle and reads its `Ui-Models` header entries

### Requirement: Automatic Model Loading
`UiModelBundleTracker` SHALL load `UiModel` instances from discovered bundles using `UiModel.loadUiModel()`.

#### Scenario: Load model from bundle entry
- **GIVEN** a bundle with `Ui-Models` header specifying `name=myModel;file=model/ui.model`
- **WHEN** the bundle tracker processes the bundle
- **THEN** `UiModel.loadUiModel()` is called with the bundle's InputStream and the model is cached by name

#### Scenario: Duplicate model name
- **GIVEN** a model with name "myModel" is already loaded
- **WHEN** another bundle provides a model with the same name "myModel"
- **THEN** an error is logged and the duplicate is not loaded

### Requirement: OSGi Service Registration
Loaded `UiModel` instances SHALL be registered as OSGi services with metadata properties.

#### Scenario: Register model as service
- **GIVEN** a `UiModel` successfully loaded from a bundle
- **WHEN** loading completes
- **THEN** the model is registered as an OSGi `ServiceRegistration<UiModel>` with properties from `toDictionary()`

### Requirement: Bundle Removal Cleanup
When a bundle providing a UI model is removed, `UiModelBundleTracker` SHALL unregister the corresponding OSGi service and remove the model from its cache.

#### Scenario: Bundle with model is stopped
- **GIVEN** a bundle that previously contributed a `UiModel` registered as an OSGi service
- **WHEN** the bundle is stopped or uninstalled
- **THEN** the `ServiceRegistration` is unregistered and the model is removed from the internal cache

### Requirement: Package Export
The OSGi bundle SHALL export all `hu.blackbelt.judo.meta.ui.*` packages for consumption by other bundles.

#### Scenario: External bundle imports UI model packages
- **GIVEN** the `osgi` bundle is active in the container
- **WHEN** another bundle declares an `Import-Package` for `hu.blackbelt.judo.meta.ui`
- **THEN** the package is resolved successfully from this bundle
