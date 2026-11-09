# model Specification

## Purpose
Defines the JUDO UI metamodel as an Ecore model and generates all Java model code (interfaces, implementations, builders, helpers, runtime model support) via MWE2 workflows. Also provides validation, utility, and CLI integration classes.

## Architecture
The core metamodel is defined in `model/model/ui.ecore` with generation configuration in `ui.genmodel`. The MWE2 workflow (`src/workflow/generateModel.mwe2`) orchestrates four generation phases: EMF code generation, helper generation, builder generation, and runtime model generation — all writing to `src-gen/`.

Handwritten runtime classes in `src/main/java/` provide validation (`UiValidator`, `UiEpsilonValidatorExecutor`), utilities (`UiUtils`), reflective factory support (`ReflectiveUiValidatorFactory`), and CLI integration (`UiValidatorImpl`).

Epsilon EVL validation scripts in `src/main/epsilon/validations/` define model constraints.

### Key Metamodel Types
- `NamedElement` (abstract) — base type with `name`, `sourceId`, `getFQName()`, `getOwner()`
- `Application` — top-level container with page definitions and navigation items
- `PageDefinition` — page with container, data element, actions
- `VisualElement` (abstract) — base for UI elements with `col`, `row`, `label`
- `Container` → `Flex` — layout containers with children and axis direction
- `Table`, `Button`, `Input`, `Link`, `TabController` — concrete UI elements

## Requirements

### Requirement: EMF Code Generation
The MWE2 workflow SHALL generate all Java model code from `ui.ecore` and `ui.genmodel` into the `src-gen/` directory.

#### Scenario: Full code generation pipeline
- **GIVEN** the Ecore metamodel `ui.ecore` and generation model `ui.genmodel` exist in `model/model/`
- **WHEN** the MWE2 workflow `generateModel.mwe2` is executed
- **THEN** EMF interfaces, implementations, builder classes, helper classes, and runtime model support are generated into `src-gen/`

#### Scenario: Clean regeneration
- **GIVEN** previously generated code exists in `src-gen/`
- **WHEN** the MWE2 workflow executes
- **THEN** the `src-gen/` directory is cleaned before new code is generated

### Requirement: UI Model Validation
`UiValidator` SHALL validate a `UiModel` against Epsilon EVL constraints and report errors and warnings.

#### Scenario: Validate model with no errors
- **GIVEN** a valid `UiModel` instance
- **WHEN** `UiValidator.validateUi(logger, uiModel)` is called
- **THEN** no `UiValidationException` is thrown

#### Scenario: Validate model with expected errors
- **GIVEN** a `UiModel` with known constraint violations
- **WHEN** `UiValidator.validateUi(logger, uiModel, expectedErrors, expectedWarnings, false)` is called
- **THEN** the validator succeeds if actual errors/warnings match the expected collections

#### Scenario: Unexpected validation errors
- **GIVEN** a `UiModel` with constraint violations not listed in expected errors
- **WHEN** `UiValidator.validateUi(logger, uiModel, expectedErrors, expectedWarnings, false)` is called
- **THEN** a `UiValidationException` is thrown listing the unsatisfied constraints

### Requirement: Button Must Have Label or Icon
Every `Button` element SHALL have either a non-empty `label` or an `icon` defined.

#### Scenario: Button with label only
- **GIVEN** a Button with `label = "Submit"` and no icon
- **WHEN** the model is validated
- **THEN** no `ButtonHasLabelOrIcon` error is produced

#### Scenario: Button with neither label nor icon
- **GIVEN** a Button with empty label and no icon
- **WHEN** the model is validated
- **THEN** a `ButtonHasLabelOrIcon` error is produced

### Requirement: Named Element Uniqueness
Named elements SHALL have unique names (case-insensitive) within their container.

#### Scenario: Duplicate names in same container
- **GIVEN** two `VisualElement` children in the same `Container` with the same name (differing only in case)
- **WHEN** the model is validated
- **THEN** a `NamedElementIsUniqueInItsContainer` error is produced

### Requirement: Named Element Containment
Every `NamedElement` SHALL be contained within an `Application` or be an `Application` itself.

#### Scenario: Orphaned named element
- **GIVEN** a `NamedElement` that is not contained in any `Application`
- **WHEN** the model is validated with `ignoreRootElementValidation = false`
- **THEN** a `NamedElementHaveToBeInApplication` error is produced

### Requirement: Action Container Consistency
An `Action`'s container SHALL match its `ActionDefinition`'s page container.

#### Scenario: Action with mismatched container
- **GIVEN** an `Action` whose owning container differs from its `ActionDefinition`'s page container
- **WHEN** the model is validated
- **THEN** an `ActionContainerSameWithActionDefinition` error is produced

### Requirement: UI Layout Utilities
`UiUtils` SHALL provide layout organization methods for recursive element sizing and ordering.

#### Scenario: Organize elements in a flex container
- **GIVEN** a `Flex` container with `direction = HORIZONTAL` and multiple children with `col` values
- **WHEN** `UiUtils.organizeElements(flex, width, rowHeight)` is called
- **THEN** children are recursively assigned calculated dimensions based on their column/row proportions

#### Scenario: Set visual element order
- **GIVEN** a `PageDefinition` with nested containers and visual elements
- **WHEN** `UiUtils.setOrderForVisualElementOfPage(pageDefinition)` is called
- **THEN** all visual elements in the page are assigned sequential order values

### Requirement: CLI Validation Integration
`UiValidatorImpl` SHALL implement the `ModelValidator` interface for CLI-based model validation.

#### Scenario: CLI validates a UI model
- **GIVEN** a `UiModel` instance
- **WHEN** `UiValidatorImpl.validate(logger, uiModel)` is called
- **THEN** the model is validated using the Epsilon EVL executor and `CliValidationException` is thrown on failure

### Requirement: Derived page container element lists

`PageContainer.getTables()`, `getLinks()` and `getButtons()` SHALL return the elements of exactly that type whose `getPageContainer()` is the container, sorted by fully qualified name (ties in document order), computed from the container's own contents rather than an application-wide scan.

#### Scenario: Same result as the former application-wide implementation
- **WHEN** the derived lists are computed for every page container of the React itest UI models
- **THEN** each list has the same elements in the same fully-qualified-name order as the former application-wide scan

#### Scenario: Cost proportional to the container
- **WHEN** a generator calls `getTables()`, `getLinks()`, `getButtons()` or `getAllActionDefinitions()` once per page container
- **THEN** the total work is proportional to the model size, not to page containers × model size

### Requirement: Derived action definitions of a page container

`PageContainer.getAllActionDefinitions()` SHALL return the autocomplete range actions of the container's links and the actions and pre-fetch actions of its buttons, sorted by fully qualified name.

#### Scenario: Actions of links and buttons
- **WHEN** a container has a link with an autocomplete range action and a button with an action and a pre-fetch action
- **THEN** all three action definitions are returned, ordered by fully qualified name
