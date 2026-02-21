# Runtime Model API Specification

## Purpose
Defines the runtime API for programmatic access to the UI metamodel: `UiModel` (high-level entry point for loading, saving, validating, and inspecting UI models), `UiModelResourceSupport` (lower-level EMF resource management with 100+ typed stream accessors), and `UiUtils` (utility functions for layout calculations, navigation, and element ordering). Implemented in `model/src-gen/` and `model/src/main/java/`.

## Source Files

- UiModel: `model/src-gen/hu/blackbelt/judo/meta/ui/runtime/UiModel.java`
- UiModelResourceSupport: `model/src-gen/hu/blackbelt/judo/meta/ui/support/UiModelResourceSupport.java`
- UiUtils: `model/src/main/java/hu/blackbelt/judo/meta/ui/runtime/UiUtils.java`
- Tests: `model-test/src/test/java/hu/blackbelt/judo/meta/ui/runtime/`

## Requirements

### Requirement: UiModel Builder Pattern

UiModel SHALL support construction via a fluent builder with `name`, `version`, and `uri` parameters. Each UiModel instance SHALL have its own isolated ResourceSet.

#### Scenario: Build a new UiModel

**Given** the builder `UiModel.buildUiModel().name("myApp").version("1.0.0").uri(URI.createFileURI("myapp-ui.model"))`
**When** `.build()` is called
**Then** a UiModel is created with `name` `"myApp"`, `version` `"1.0.0"`, and the specified URI
**And** the UiModel has its own isolated ResourceSet

---

### Requirement: UiModel Loading

UiModel SHALL support loading from File URI, InputStream, or EMF URI with optional validation on load (`validateModel`, default true).

#### Scenario: Load model from file with validation

**Given** a model file at `"myapp-ui.model"` on the filesystem
**When** `UiModel.loadUiModel(LoadArguments.uiLoadArgumentsBuilder().uri(URI.createFileURI("myapp-ui.model")).name("myapp").version("1.0.0").validateModel(true).build())` is called
**Then** a UiModel is loaded with EMF validation performed on load
**And** the model's ResourceSet is populated from the file

#### Scenario: Load model without validation

**Given** a model file with known validation issues
**When** loading with `validateModel(false)`
**Then** the model is loaded without running EMF validation

---

### Requirement: UiModel Saving

UiModel SHALL support saving to File URI or OutputStream with optional validation before save. Default save options: UTF-8, XML declaration, schema location.

#### Scenario: Save model to file

**Given** a populated UiModel with a file URI
**When** `uiModel.saveUiModel(SaveArguments.uiSaveArgumentsBuilder().validateModel(true).build())` is called
**Then** the model is serialized to XML with UTF-8 encoding, XML declaration, and schema location
**And** EMF validation runs before saving

---

### Requirement: UiModel Validation and Diagnostics

UiModel SHALL provide `isValid()` (no ERROR diagnostics), `getDiagnostics()` (WARN and ERROR), `getDiagnosticsAsString()` (formatted report), and delegate to `UiValidator.validateUi()` for EVL validation.

#### Scenario: Check model validity

**Given** a UiModel with no ERROR-level diagnostics
**When** `isValid()` is called
**Then** the result is `true`

#### Scenario: Get diagnostic report

**Given** a UiModel with one WARNING and one ERROR diagnostic
**When** `getDiagnostics()` and `getDiagnosticsAsString()` are called
**Then** `getDiagnostics()` returns a Set containing both diagnostics
**And** `getDiagnosticsAsString()` returns a formatted text report

---

### Requirement: UiModel Content Management

UiModel SHALL provide `addContent(EObject)` to add elements to the model resource, `getResourceSet()` for direct ResourceSet access, `getResource()` for model resource access, `asString()` for XML serialization, and `toDictionary()` for OSGi service registration.

#### Scenario: Add content to model

**Given** an empty UiModel
**When** `addContent(application)` is called with an Application instance
**Then** the Application is added to the model's root Resource

#### Scenario: Serialize model to string

**Given** a populated UiModel
**When** `asString()` is called
**Then** the model is serialized to an XML string representation

---

### Requirement: Resource Isolation

Each UiModel instance SHALL have its own isolated ResourceSet ensuring no cross-model interference, thread-safe model access, independent lifecycle management, and clean serialization.

#### Scenario: Two models do not interfere

**Given** two UiModel instances loaded from different files
**When** elements are added to one model
**Then** the other model's ResourceSet is unaffected

---

### Requirement: UiModelResourceSupport Stream Accessors

UiModelResourceSupport SHALL provide 100+ typed stream methods that scan the entire ResourceSet and return Java Streams filtered by metamodel type (e.g., `getStreamOfUiApplication()`, `getStreamOfUiPageDefinition()`, `getStreamOfUiTable()`, `getStreamOfUiDataClassType()`).

#### Scenario: Query all tables in a model

**Given** a UiModel with 5 Table elements across multiple pages
**When** `uiModel.getUiModelResourceSupport().getStreamOfUiTable()` is called
**Then** a Stream of 5 Table instances is returned

#### Scenario: Query all class types in data model

**Given** a UiModel with 10 ClassType elements in the data package
**When** `getStreamOfUiDataClassType()` is called
**Then** a Stream of 10 ClassType instances is returned

---

### Requirement: UiModelResourceSupport Factory Methods

UiModelResourceSupport SHALL provide `createUiResourceSet()`, `getUiFactory()`, `getUiModelDefaultLoadOptions()`, `getUiModelDefaultSaveOptions()`, `setupRelativeUriRoot()`, and `setPrimaryUriHandler()`.

#### Scenario: Create isolated resource set

**Given** a need for a new ResourceSet with the UI metamodel registered
**When** `UiModelResourceSupport.createUiResourceSet()` is called
**Then** a new ResourceSet is created with the UI EPackage registered and UUID-based resource factory

#### Scenario: Install custom URI handler for OSGi

**Given** a ResourceSet in an OSGi environment with bundle-relative URIs
**When** `setPrimaryUriHandler(resourceSet, bundleUriHandler)` is called
**Then** the custom URI handler is installed for resolving bundle-relative URIs

---

### Requirement: UiUtils Layout Utilities

UiUtils SHALL provide `isVerticalFlex()`, `isHorizontalFlex()`, `getSumOfRows()`, `getMaxOfCols()`, and `organizeElements()` for layout calculations.

#### Scenario: Check flex direction

**Given** a Flex element with `direction` set to `VERTICAL`
**When** `UiUtils.isVerticalFlex(flex)` is called
**Then** the result is `true`
**And** `UiUtils.isHorizontalFlex(flex)` returns `false`

#### Scenario: Calculate flex layout dimensions

**Given** a vertical Flex with children having row spans of 2, 3, and 1
**When** `UiUtils.getSumOfRows(flex)` is called
**Then** the result is `6`

---

### Requirement: UiUtils Navigation Utilities

UiUtils SHALL provide `anchor(PageDefinition)` and `anchor(PageDefinition, String)` for URL anchor generation, and `setOrderForVisualElementOfPage()` for rendering order assignment.

#### Scenario: Generate URL anchor for a page

**Given** a PageDefinition named `"OrderDetailPage"`
**When** `UiUtils.anchor(pageDefinition)` is called
**Then** a URL anchor string is generated for the page

---

### Requirement: Builder Pattern for Metamodel Classes

The project SHALL generate fluent builders for all metamodel classes via MWE2 workflow, accessible through `UiBuilders.*` and `DataBuilders.*` static imports.

#### Scenario: Build a complete model programmatically

**Given** the static imports `UiBuilders.*` and `DataBuilders.*`
**When** `newApplicationBuilder().withName("MyApp").withPages(newPageDefinitionBuilder().withName("OrderPage").build()).build()` is called
**Then** an Application instance is created with the configured page

## Cross-References

- Metamodel classes (what the API provides access to): see all [metamodel specs](../../metamodel/)
- Validation: see [evl-rules](../../validation/evl-rules/spec.md)
- Generator engine (consumes UiModel): see [template-engine](../../generator/template-engine/spec.md)
- OSGi integration (toDictionary, service registration): see [osgi-and-cli](../osgi-and-cli/spec.md)
