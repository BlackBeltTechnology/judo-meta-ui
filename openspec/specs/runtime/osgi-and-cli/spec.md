# OSGi & CLI Integration Specification

## Purpose
Defines the OSGi bundle packaging for Apache Karaf deployment and CLI integration implementing the `judo-cli-api` service provider interfaces for model validation and FQN resolution. Covers bundle construction, model discovery, service registration, URI handling, integration testing, and the CLI validator/resolver implementations. Implemented in `osgi/`, `osgi-itest/`, and `model/src/main/java/hu/blackbelt/judo/meta/ui/cli/`.

## Source Files

- OSGi bundle: `osgi/pom.xml`
- OSGi tests: `osgi-itest/`
- CLI validator: `model/src/main/java/hu/blackbelt/judo/meta/ui/cli/UiValidatorImpl.java`
- FQN resolver: `model/src/main/java/hu/blackbelt/judo/meta/ui/cli/UiFqnResolverImpl.java`

## Requirements

### Requirement: OSGi Bundle Construction

The OSGi bundle (`hu.blackbelt.judo.meta.ui.osgi`) SHALL be built using Apache Felix Bundle Plugin, packaging type `bundle`. It SHALL export all `hu.blackbelt.judo.meta.ui*` packages and optional Epsilon runtime packages. It SHALL embed the UI metamodel (Ecore definitions from `../model/model`) and validation rules (EVL files from `../model/src/main/epsilon/validations`).

#### Scenario: Bundle exports core packages

**Given** the OSGi bundle is built from `osgi/pom.xml`
**When** the bundle manifest is inspected
**Then** all `hu.blackbelt.judo.meta.ui*` packages are exported
**And** Epsilon runtime packages are optionally exported
**And** the bundle contains embedded Ecore model files and EVL validation scripts

---

### Requirement: Model Discovery via Manifest Headers

OSGi bundles SHALL declare UI models via the manifest header `Ui-Models: name=<modelName>;file=model/<modelName>-ui.model`. A `BundleTrackerManager` SHALL scan for these headers and automatically load/register UI models as OSGi services.

#### Scenario: Discover model from bundle manifest

**Given** an OSGi bundle with manifest header `Ui-Models: name=test;file=model/test-ui.model`
**When** the bundle is installed and started in a Karaf container
**Then** the BundleTrackerManager detects the header, loads the model file, and creates a UiModel instance

---

### Requirement: Service Registration

Discovered UiModel instances SHALL be registered as OSGi services using `toDictionary()` properties (name, version, uri, resourceset), enabling service discovery via BundleContext and model isolation.

#### Scenario: Register model as OSGi service

**Given** a loaded UiModel with `name` `"test"` and `version` `"1.0.0"`
**When** the model is registered as an OSGi service
**Then** `bundleContext.registerService(UiModel.class, uiModel, uiModel.toDictionary())` is called
**And** the service properties contain the model's name, version, URI, and ResourceSet

#### Scenario: Inject model via declarative services

**Given** an OSGi component that depends on UiModel
**When** the model service is registered
**Then** the component receives the UiModel via `@Inject` or DS injection

---

### Requirement: URI Handling for OSGi

UiModelResourceSupport.setPrimaryUriHandler() SHALL install custom URI handlers for resolving bundle-relative URIs in OSGi environments.

#### Scenario: Resolve bundle-relative URIs

**Given** a ResourceSet in an OSGi environment
**When** `UiModelResourceSupport.setPrimaryUriHandler(resourceSet, bundleUriHandler)` is called
**Then** the custom URI handler resolves model references relative to the bundle location

---

### Requirement: OSGi Integration Testing

Integration tests SHALL use Apache Karaf 4.3.3, Pax Exam, and JUnit 4. Tests SHALL provision bundles with TinyBundles containing model files and Ui-Models manifest headers.

#### Scenario: Integration test loads model in Karaf

**Given** a Pax Exam test class with `@RunWith(PaxExam.class)` and a `@Configuration` method provisioning a TinyBundle with `Ui-Models` header and model file
**When** the test runs in the Karaf container
**Then** the `@Inject UiModel uiModel` field is populated with the loaded model
**And** `uiModel.getResourceSet()` is not null

---

### Requirement: CLI Validator Implementation

UiValidatorImpl SHALL implement the `judo-cli-api` `ModelValidator` interface, returning model type `"ui"`, casting the model to UiModel, delegating to `UiValidator.validateUi()`, and wrapping UiValidationException as CliValidationException.

#### Scenario: Validate UI model via CLI

**Given** a UiValidatorImpl instance and a valid UiModel
**When** `validate(logger, model)` is called
**Then** the model is cast to UiModel, `UiValidator.validateUi()` is invoked, and no exception is thrown

#### Scenario: Validation failure wrapped as CLI exception

**Given** a UiValidatorImpl instance and an invalid UiModel
**When** `validate(logger, model)` is called and UiValidator throws UiValidationException
**Then** the exception is wrapped as CliValidationException

#### Scenario: Model type identifier

**Given** a UiValidatorImpl instance
**When** `getModelType()` is called
**Then** the result is `"ui"`

---

### Requirement: CLI FQN Resolver Implementation

UiFqnResolverImpl SHALL implement the `judo-cli-api` `FqnResolver` interface, providing `resolve(String fqn)`, `getFqnCollection()`, and `getFqn(EObject)` with special resolution rules for different element types and lazy-loaded caching.

#### Scenario: Resolve Application FQN

**Given** a UiModel with an Application named `"MyApp"`
**When** `getFqn(application)` is called
**Then** the result is `"MyApp"` (simple name, no parent prefix)

#### Scenario: Resolve Theme FQN

**Given** a UiModel with Application `"MyApp"` containing a Theme
**When** `getFqn(theme)` is called
**Then** the result is `"MyApp::Theme"`

#### Scenario: Resolve Frame FQN

**Given** a Frame within a container named `"OrderContainer"`
**When** `getFqn(frame)` is called
**Then** the result is `"OrderContainer::Frame"`

#### Scenario: Resolve MimeType FQN

**Given** a MimeType with `type` `"image"` and `subType` `"png"`
**When** `getFqn(mimeType)` is called
**Then** the result is `"image/png"` (using `/` separator)

#### Scenario: Resolve NamedElement FQN

**Given** a Container named `"table"` inside PageDefinition `"OrderPage"` inside Application `"MyApp"`
**When** `getFqn(container)` is called
**Then** the result is `"MyApp::OrderPage::container::table"` (using `::` separator hierarchy)

#### Scenario: Fallback to XMI URI fragment

**Given** an EObject that is not a NamedElement, Theme, Frame, or MimeType
**When** `getFqn(eObject)` is called
**Then** the result is the XMI URI fragment (e.g., `#//element/@child.0`)

---

### Requirement: FQN Cache

The FQN resolver SHALL use a lazy-loaded FqnCache with bidirectional maps (`fqnToElement` and `elementToFqn`), populated on first access and supporting incremental updates.

#### Scenario: Cache populated on first access

**Given** a UiFqnResolverImpl with an unpopulated cache
**When** `getFqnCollection()` is called for the first time
**Then** the cache is populated by scanning all model elements
**And** subsequent calls use the cached data

## Cross-References

- UiModel and UiModelResourceSupport: see [model-api](../model-api/spec.md)
- Validation framework: see [evl-rules](../../validation/evl-rules/spec.md)
- Metamodel (what FQN resolver navigates): see all [metamodel specs](../../metamodel/)
