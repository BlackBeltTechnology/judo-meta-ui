## ADDED Requirements

### Requirement: Column Relation Representation Consistency Rule

The `ColumnRepresentationOfRelationRequiresRepresentsRelation` EVL rule SHALL enforce that when a Column has `representationOfRelation` set, it MUST also have `representsRelation` set. This ensures inline aggregation columns are properly configured with both the relation reference and its display representation.

#### Scenario: Column with representationOfRelation but no representsRelation

- **WHEN** a Column has `representationOfRelation` referencing an AttributeType but `representsRelation` is null
- **THEN** an error is produced: "Column {FQName} has representationOfRelation set but representsRelation is not defined. A column with a representation of a relation must also reference the relation it represents."

#### Scenario: Column with both representationOfRelation and representsRelation set

- **WHEN** a Column has both `representationOfRelation` and `representsRelation` set
- **THEN** no error is produced for this rule

#### Scenario: Column with neither representationOfRelation nor representsRelation

- **WHEN** a Column has neither `representationOfRelation` nor `representsRelation` set (a plain attribute column)
- **THEN** no error is produced for this rule

### Requirement: FAB ButtonGroup Must Have Buttons Rule

The `FabButtonGroupMustHaveButtons` EVL rule SHALL enforce that when a ButtonGroup has `isFab` set to true, it MUST contain at least one Button. A floating action button with no actions is invalid.

#### Scenario: FAB ButtonGroup with no buttons

- **WHEN** a ButtonGroup has `isFab` set to `true` and contains zero buttons
- **THEN** an error is produced: "Button Group {FQName} is marked as FAB but has no buttons defined."

#### Scenario: FAB ButtonGroup with buttons

- **WHEN** a ButtonGroup has `isFab` set to `true` and contains one or more buttons
- **THEN** no error is produced for this rule

#### Scenario: Non-FAB ButtonGroup with no buttons

- **WHEN** a ButtonGroup has `isFab` set to `false` and contains zero buttons
- **THEN** no error is produced for this rule (non-FAB groups may be empty)

### Requirement: Non-FAB Alignment Warning Rule

The `NonFabButtonGroupShouldUseDefaultAlignment` EVL rule SHALL produce a warning when a ButtonGroup has `isFab` set to false but `alignment` is set to a non-default value (anything other than `BOTTOM_RIGHT`). This indicates a likely modeling error since alignment positioning only applies to FAB rendering.

#### Scenario: Non-FAB ButtonGroup with non-default alignment

- **WHEN** a ButtonGroup has `isFab` set to `false` and `alignment` set to `TOP_LEFT`
- **THEN** a warning is produced: "Button Group {FQName} has a non-default alignment but is not marked as FAB. Alignment only applies to FAB button groups."

#### Scenario: Non-FAB ButtonGroup with default alignment

- **WHEN** a ButtonGroup has `isFab` set to `false` and `alignment` set to `BOTTOM_RIGHT` (or not explicitly set)
- **THEN** no warning is produced for this rule

#### Scenario: FAB ButtonGroup with non-default alignment

- **WHEN** a ButtonGroup has `isFab` set to `true` and `alignment` set to `TOP_LEFT`
- **THEN** no warning is produced for this rule (alignment is meaningful for FABs)
