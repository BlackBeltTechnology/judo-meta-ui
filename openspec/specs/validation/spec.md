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
The Java validation framework SHALL provide improved performance over EVL validation.

#### Scenario: Java validation is faster than EVL
- **WHEN** a model with 1000+ elements is validated
- **THEN** Java validation execution time SHALL be measurably faster than EVL validation
- **AND** the speedup factor SHALL be reported in performance test output

#### Scenario: Parallel execution for large models
- **WHEN** a model has more than 5000 elements
- **THEN** Java validation SHALL automatically use parallel execution
- **AND** validation results SHALL be identical to sequential execution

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

