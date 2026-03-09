# model-test Specification

## Purpose
Provides unit tests for the UI metamodel runtime behavior, covering model loading, in-memory model construction via builders, Epsilon EVL validation, and layout utility functions.

## Architecture
Test classes live in `hu.blackbelt.judo.meta.ui.runtime` and exercise the handwritten runtime classes from the `model` module. Tests use JUnit 5 and construct UI models programmatically using the generated builder API (`UiBuilders`, `DataBuilders`).

Key test classes:
- `UiModelLoaderTest` — file-based model loading
- `UiExecutionContextTest` — in-memory model construction via builders
- `UiValidationTest` — Epsilon EVL constraint verification
- `UiUtilTest` — layout organization and element sizing

## Requirements

### Requirement: Model Loading from File
The test suite SHALL verify that `UiModel` instances can be loaded from file URIs.

#### Scenario: Load model from file
- **GIVEN** a UI model file on disk and a `UiModelResourceSupport` resource set
- **WHEN** `UiModel.loadUiModel(uiLoadArgumentsBuilder().resourceSet(rs).uri(fileUri).name("test").build())` is called
- **THEN** the `UiModel` is loaded successfully with the specified name

### Requirement: In-Memory Model Construction
The test suite SHALL verify that `UiModel` instances can be built in memory using the builder API.

#### Scenario: Build model with resource support
- **GIVEN** a `UiModelResourceSupport` created via `uiModelResourceSupportBuilder().uri(uri).build()`
- **WHEN** `UiModel.buildUiModel().uiModelResourceSupport(support).name("test").build()` is called
- **THEN** a valid `UiModel` is created with the builder API

### Requirement: Validation Constraint Testing
The test suite SHALL verify that Epsilon EVL validation correctly identifies constraint violations.

#### Scenario: Validate model with expected constraint violations
- **GIVEN** a `UiModel` constructed with known constraint violations (e.g., small table on non-aggregation relation)
- **WHEN** `UiValidator.validateUi(logger, uiModel, expectedErrors, expectedWarnings, false)` is called
- **THEN** the validation passes when expected errors match actual constraint violations

### Requirement: Layout Utility Testing
The test suite SHALL verify that `UiUtils.organizeElements()` correctly calculates dimensions for nested UI structures.

#### Scenario: Organize page with nested flex containers
- **GIVEN** a `PageDefinition` with nested `Flex` containers, each having children with `col` and `row` values
- **WHEN** `UiUtils.organizeElements(container, width, rowHeight)` is called
- **THEN** each child element has correctly calculated dimensions based on proportional column/row allocation
