# validation Specification

## Purpose
TBD - created by archiving change add-zeta-java-validation. Update Purpose after archive.
## Requirements
### Requirement: Java Validation Framework Integration
The UI metamodel validation system SHALL support both EVL and Java-based validation through the Zeta framework.

#### Scenario: Java validation produces identical results to EVL
- **WHEN** a UI model is validated using Java validation
- **AND** the same model is validated using EVL validation
- **THEN** both validation methods SHALL produce identical error messages
- **AND** both validation methods SHALL produce identical warning messages

#### Scenario: Parameterized tests run dual validation
- **WHEN** a validation test is executed
- **THEN** the test SHALL run with EVL validation
- **AND** the test SHALL run with Java validation
- **AND** both executions SHALL pass with the same expected results

### Requirement: Java Validation Rules for UI Elements
The system SHALL provide Java validation rules for all active EVL constraints in the UI metamodel.

#### Scenario: NamedElement uniqueness validation
- **WHEN** a NamedElement has a container
- **AND** another NamedElement with the same name (case-insensitive) exists in the same container
- **THEN** validation SHALL fail with constraint `NamedElementIsUniqueInItsContainer`

#### Scenario: NamedElement container validation
- **WHEN** a NamedElement is not an Application
- **AND** the element has no container
- **THEN** validation SHALL fail with constraint `NamedElementHaveToBeInApplication`

#### Scenario: Action container validation
- **WHEN** an Action's container is a PageDefinition
- **AND** the actionDefinition's container does not match the Action's page container
- **THEN** validation SHALL fail with constraint `ActionContainerSameWithActionDefinition`

#### Scenario: ButtonGroup label/icon validation
- **WHEN** a ButtonGroup has hidden actions (featuredActions < buttons.size)
- **AND** the ButtonGroup has no label and no icon
- **THEN** validation SHALL fail with constraint `ButtonGroupHasLabelOrIcon`

#### Scenario: Button label/icon validation
- **WHEN** a Button has no label (or empty label)
- **AND** the Button has no icon
- **THEN** validation SHALL fail with constraint `ButtonHasLabelOrIcon`

#### Scenario: Column label validation
- **WHEN** a Column is inside a Table
- **AND** the Column has no label (or empty label)
- **THEN** validation SHALL fail with constraint `ColumnHasLabel`

#### Scenario: IconImage icon validation
- **WHEN** an IconImage has no icon defined
- **THEN** validation SHALL fail with constraint `IconImageHasIcon`

#### Scenario: Label label/icon validation
- **WHEN** a Label has no label text (or empty)
- **AND** the Label has no icon
- **THEN** validation SHALL fail with constraint `LabelHasLabelOrIcon`

#### Scenario: NavigationItem label/icon validation
- **WHEN** a NavigationItem has no label (or empty)
- **AND** the NavigationItem has no icon
- **THEN** validation SHALL fail with constraint `NavigationItemHasLabelOrIcon`

#### Scenario: Tab element type validation
- **WHEN** a Tab's element is not of type Flex
- **THEN** validation SHALL fail with constraint `TabElementIsFlex`

#### Scenario: Tab element label/icon validation
- **WHEN** a Tab's element has no label (or empty)
- **AND** the Tab's element has no icon
- **THEN** validation SHALL fail with constraint `TabElementHasLabelOrIcon`

### Requirement: Validation Performance Improvement
The Java validation framework SHALL provide improved performance over EVL validation with reproducible benchmark evidence.

#### Scenario: Java validation is faster than EVL
- **WHEN** a model with 1000+ elements is validated
- **THEN** Java validation execution time SHALL be measurably faster than EVL validation
- **AND** the speedup factor SHALL be reported in performance test output
- **AND** the speedup SHALL be at least 2x on average

#### Scenario: Parallel execution for large models
- **WHEN** a model has more than 5000 elements
- **THEN** Java validation SHALL automatically use parallel execution
- **AND** validation results SHALL be identical to sequential execution
- **AND** parallel execution SHALL provide additional speedup over sequential

#### Scenario: Performance benchmark with synthetic models
- **WHEN** performance benchmark tests are executed
- **THEN** synthetic UI models SHALL be generated with configurable sizes (1K, 5K, 20K elements)
- **AND** element distribution SHALL match real-world production model patterns
- **AND** multiple iterations SHALL be run to ensure statistical significance
- **AND** warmup iterations SHALL be performed before measurement

#### Scenario: Validation equivalence with real-world model
- **WHEN** a real-world production UI model is available
- **THEN** both EVL and Java validation SHALL be executed on the model
- **AND** both validators SHALL produce identical sets of error constraint names
- **AND** both validators SHALL produce identical sets of warning constraint names
- **AND** execution times for both validators SHALL be reported

### Requirement: Extension Methods for UI Validation
The system SHALL provide cached extension methods for common UI element operations used in validation.

#### Scenario: getFQName extension method
- **WHEN** `getFQName()` is called on a NamedElement
- **THEN** the fully qualified name SHALL be computed by traversing the container hierarchy
- **AND** the result SHALL be cached for subsequent calls on the same element

#### Scenario: getId extension method
- **WHEN** `getId()` is called on any UI element
- **THEN** the XMI resource ID SHALL be returned
- **AND** the result SHALL be cached for subsequent calls on the same element

### Requirement: Synthetic Model Generation for Testing
The system SHALL provide a model generator that creates realistic UI models for testing purposes.

#### Scenario: Generate model with configurable size
- **WHEN** a test requests a synthetic UI model
- **AND** a target element count is specified (e.g., 1000, 5000, 20000)
- **THEN** the generator SHALL create a complete UI model with approximately that many elements
- **AND** the model SHALL be valid according to UI metamodel constraints

#### Scenario: Generate model matching real-world distribution
- **WHEN** a synthetic UI model is generated
- **THEN** the element type distribution SHALL approximate real-world patterns:
  - Actions: ~20% of elements
  - Icons: ~20% of elements
  - ActionDefinitions: ~14% of elements
  - Buttons: ~14% of elements
  - Other elements: remaining percentage
- **AND** generated models SHALL include all major UI element types:
  - Application, Pages, PageContainers
  - Flex containers with nested children
  - Tables with Columns
  - Buttons and ButtonGroups
  - Actions and ActionDefinitions
  - NavigationController with NavigationItems
  - TabController with Tabs

#### Scenario: Generated model passes validation
- **WHEN** a synthetic UI model is generated for performance testing
- **THEN** the model SHALL pass both EVL and Java validation without errors
- **AND** generated elements SHALL have valid labels and icons where required

