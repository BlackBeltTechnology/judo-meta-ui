# EVL Validation Rules Specification

## Purpose
Defines the Epsilon Validation Language (EVL) rules that enforce structural integrity, naming uniqueness, and element accessibility constraints on the UI metamodel. Covers the validator API, EVL executor, rule files, and testing patterns. Implemented in `model/src/main/epsilon/validations/` and `model/src/main/java/hu/blackbelt/judo/meta/ui/runtime/`.

## Source Files

- EVL rules: `model/src/main/epsilon/validations/` (15 files)
- Validator API: `model/src/main/java/hu/blackbelt/judo/meta/ui/runtime/UiValidator.java`
- EVL executor: `model/src/main/java/hu/blackbelt/judo/meta/ui/runtime/UiEpsilonValidatorExecutor.java`
- Reflective factory: `model/src/main/java/hu/blackbelt/judo/meta/ui/runtime/ReflectiveUiValidatorFactory.java`
- Tests: `model-test/src/test/java/hu/blackbelt/judo/meta/ui/runtime/UiValidationTest.java`

## Requirements

### Requirement: Validation Entry Point

UiValidator SHALL provide static methods to validate a UiModel, throwing UiValidationException when unexpected errors are found. It SHALL support optional expected errors/warnings lists for testing.

#### Scenario: Validate a valid model

**Given** a UiModel with a properly structured Application, pages, and actions
**When** `UiValidator.validateUi(log, uiModel)` is called
**Then** no UiValidationException is thrown

#### Scenario: Validate a model with expected errors

**Given** a UiModel with a known validation error (e.g., Button without label)
**When** `UiValidator.validateUi(log, uiModel, expectedErrors, expectedWarnings, false)` is called with the error message in `expectedErrors`
**Then** no UiValidationException is thrown (error was expected)

#### Scenario: Validate a model with unexpected errors

**Given** a UiModel with a validation error not listed in `expectedErrors`
**When** `UiValidator.validateUi(log, uiModel, Collections.emptyList(), Collections.emptyList(), false)` is called
**Then** a UiValidationException is thrown

---

### Requirement: Reflective Validator Factory

ReflectiveUiValidatorFactory SHALL load UiEpsilonValidatorExecutor via reflection for graceful degradation when Epsilon dependencies are unavailable (e.g., OSGi environments with optional dependencies).

#### Scenario: Epsilon available at runtime

**Given** Epsilon runtime dependencies are on the classpath
**When** ReflectiveUiValidatorFactory creates a validator
**Then** UiEpsilonValidatorExecutor is loaded via reflection and used for validation

#### Scenario: Epsilon not available at runtime

**Given** Epsilon runtime dependencies are not on the classpath
**When** ReflectiveUiValidatorFactory attempts to create a validator
**Then** a fallback executor is used instead of throwing a ClassNotFoundException

---

### Requirement: NamedElement Uniqueness Rule

The `NamedElementIsUniqueInItsContainer` EVL rule SHALL enforce that NamedElements within the same container have unique names using case-insensitive comparison.

#### Scenario: Duplicate names in same container

**Given** a Flex container with two children named `"MyField"` and `"myfield"`
**When** EVL validation runs
**Then** an error is produced: "Named element {FQName} is not unique in its container {container.FQName}"

#### Scenario: Same name in different containers

**Given** two separate Flex containers each containing a child named `"label"`
**When** EVL validation runs
**Then** no uniqueness error is produced

---

### Requirement: NamedElement Containment Rule

The `NamedElementHaveToBeInApplication` EVL rule SHALL enforce that every NamedElement (except Application) is contained in a parent element.

#### Scenario: Orphaned named element

**Given** a NamedElement that is not contained in any parent and is not an Application
**When** EVL validation runs
**Then** an error is produced: "Named element {name} have to be presented in container"

---

### Requirement: Action Container Matching Rule

The `ActionContainerSameWithActionDefinition` EVL rule SHALL enforce that Actions are in a NavigationController OR their page container matches the action definition's page container.

#### Scenario: Action container mismatch

**Given** an Action in PageDefinition A whose `actionDefinition` is contained in PageContainer B (a different container)
**When** EVL validation runs
**Then** an error is produced: "Page Container of action ID: {id} Name: {FQName} have to match with the referenced actionDefinition's page container."

---

### Requirement: Tab Element Type Rule

The `TabElementIsFlex` EVL rule SHALL enforce that a Tab's `element` is of type Flex.

#### Scenario: Tab with non-Flex element

**Given** a Tab whose `element` is a Table (not a Flex)
**When** EVL validation runs
**Then** an error is produced: "Element of tab {name} must be of type Flex."

---

### Requirement: UI Accessibility Rules

EVL SHALL enforce that visually identifiable elements have labels or icons: ButtonHasLabelOrIcon, ButtonGroupHasLabelOrIcon (when hidden actions exist), ColumnHasLabel (in Tables), IconImageHasIcon, LabelHasLabelOrIcon, NavigationItemHasLabelOrIcon, and TabElementHasLabelOrIcon.

#### Scenario: Button without label or icon

**Given** a Button with empty `label` and no `icon`
**When** EVL validation runs
**Then** an error is produced: "Button {FQName} must either have a label or an icon defined."

#### Scenario: Column without label in table

**Given** a Column inside a Table with empty `label`
**When** EVL validation runs
**Then** an error is produced: "Column {FQName} must have a label defined."

#### Scenario: IconImage without icon reference

**Given** an IconImage with no `icon` reference
**When** EVL validation runs
**Then** an error is produced: "Icon image {FQName} must have an icon defined."

#### Scenario: Label without label text or icon

**Given** a Label with empty `label` and no `icon`
**When** EVL validation runs
**Then** an error is produced: "Label {FQName} must have a label or an icon defined."

#### Scenario: NavigationItem without label or icon

**Given** a NavigationItem with empty `label` and no `icon`
**When** EVL validation runs
**Then** an error is produced: "Navigation item {FQName} must either have a label or an icon."

#### Scenario: Tab Flex without label or icon

**Given** a Tab whose Flex element has no `label` and no `icon`
**When** EVL validation runs
**Then** an error is produced: "Tab group {FQName} must either have a label or an icon."

---

### Requirement: Disabled Rules Documentation

The following rules exist in source but are currently disabled (commented out): ActionHasLabelOrIcon, ActionsAreValid (Button, Link, Table), RowActionsAreValid, SmallTableApplicable (TODO: JNG-3508, JNG-3509).

#### Scenario: Disabled rules do not fire

**Given** a model that would violate the disabled `SmallTableApplicable` rule
**When** EVL validation runs
**Then** no error is produced for this rule (it is commented out)

---

### Requirement: EVL Native Class Registration

The `ui-plugin-validation.evl` file SHALL register `UiUtils` as a native class available to all EVL rules, initialized with the ResourceSet and validation flag.

#### Scenario: UiUtils available in EVL context

**Given** the EVL validation context is initialized
**When** `ui-plugin-validation.evl` is loaded
**Then** `UiUtils` is registered as a native class via `Native("hu.blackbelt.judo.meta.ui.runtime.UiUtils").init(resource.getResourceSet(), validating)`

## Cross-References

- NamedElement rules: see [core-elements](../metamodel/core-elements/spec.md)
- Button/ButtonGroup rules: see [action-system-core](../metamodel/action-system-core/spec.md)
- Column rules: see [table-component](../metamodel/table-component/spec.md)
- Tab rules: see [layout-system](../metamodel/layout-system/spec.md)
- NavigationItem rules: see [page-structure](../metamodel/page-structure/spec.md)
- Label/IconImage rules: see [display-components](../metamodel/display-components/spec.md)
- CLI integration: see [osgi-and-cli](../runtime/osgi-and-cli/spec.md)
