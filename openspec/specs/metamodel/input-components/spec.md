# input-components Specification

## Purpose
Defines the 14+ input component types for data entry. All inputs extend the abstract Input class (VisualElement + AttributeBased), binding to an AttributeType. Implemented in `model/model/ui.ecore`.

## Requirements

### Requirement: Text Input with Constraints

TextInput SHALL support single-line text entry with optional `maxLength`, `mask`, `regExp`, and `isTypeAhead`.

#### Scenario: Create constrained text input

**Given** a TextInput built with `maxLength = 50`, `regExp = "^[A-Z].*"`, `mask = "(###) ###-####"`
**And** `attributeType` referencing a StringType attribute
**When** the model is constructed
**Then** all constraint properties are available for code generation

#### Scenario: Enable type-ahead

**Given** a TextInput built with `isTypeAhead = true`
**When** the model is queried
**Then** `isTypeAhead` returns `true`

---

### Requirement: Text Area

TextArea SHALL support multi-line text entry with `lines`, `maxLength`, and optional `isCharacterCounterDisplayed`.

#### Scenario: Create text area with counter

**Given** a TextArea built with `lines = 5`, `maxLength = 500`, `isCharacterCounterDisplayed = true`
**When** the model is constructed
**Then** all properties are set for multi-line input with character counting

---

### Requirement: Numeric Input with Precision and Dynamic Bounds

NumericInput SHALL support `scale`/`precision` control and dynamic min/max bindings via `minValueBy`/`maxValueBy` AttributeType references.

#### Scenario: Set precision

**Given** a NumericInput built with `scale = 2` and `precision = 10`
**When** bound to a NumericType attribute
**Then** the input constrains values to 10 digits with 2 decimal places

#### Scenario: Bind dynamic bounds

**Given** a NumericInput with `minValueBy` → `"minPrice"` and `maxValueBy` → `"maxPrice"`
**When** the model is constructed
**Then** both value-bound references are available for code generation

---

### Requirement: Date and Time Inputs

DateInput SHALL support min/max bindings. DateTimeInput and TimeInput SHALL support a `baseUnit` (DurationUnit: NANOSECOND through YEAR).

#### Scenario: Create date input with range

**Given** a DateInput with `minValueBy` → `"startDate"` and `maxValueBy` → `"endDate"`
**When** the model is constructed
**Then** both range references are available

#### Scenario: Create datetime with minute precision

**Given** a DateTimeInput built with `baseUnit = MINUTE`
**When** queried
**Then** `baseUnit` returns `MINUTE`

---

### Requirement: Boolean Inputs

Checkbox and Switch SHALL support boolean input with configurable `valueLabelPlacement` (TOP, BOTTOM, START, END, DEFAULT).

#### Scenario: Create checkbox with placement

**Given** a Checkbox built with `valueLabelPlacement = END`
**When** bound to a BooleanType attribute
**Then** `valueLabelPlacement` returns `END`

---

### Requirement: Enumeration Inputs

EnumerationRadio, EnumerationCombo, and EnumerationToggleButtonbar SHALL present enumeration values via contained Option elements referencing EnumerationMember.

#### Scenario: Create radio from enumeration

**Given** an EnumerationRadio with three Options each referencing a distinct EnumerationMember
**When** bound to an EnumerationType attribute
**Then** the `options` list contains three elements with member references

#### Scenario: Create combo dropdown

**Given** an EnumerationCombo with Options for all members of an EnumerationType
**When** the model is constructed
**Then** the options are available for dropdown rendering

---

### Requirement: Trinary Logic

TrinaryLogicCombo SHALL support tri-state selection (true/false/null) for nullable boolean values.

#### Scenario: Create trinary combo

**Given** a TrinaryLogicCombo bound to an optional BooleanType attribute
**When** the model is constructed
**Then** the element represents a three-state selector

---

### Requirement: Binary File Upload

BinaryTypeInput SHALL support file upload, with constraints from the associated BinaryType (MIME types, max file size).

#### Scenario: Create binary upload

**Given** a BinaryTypeInput bound to a BinaryType attribute with `maxFileSize = 10485760` and MimeTypes `["image/png"]`
**When** the model is constructed
**Then** constraints are available via the AttributeType's BinaryType reference

---

### Requirement: Password Input

PasswordInput SHALL support masked text entry for PasswordType attributes.

#### Scenario: Create password field

**Given** a PasswordInput bound to a PasswordType attribute
**When** the model is constructed
**Then** the input is configured for masked entry

---

### Requirement: Custom Implementation Override

All inputs SHALL support an optional `customImplementation` string for alternative component implementations.

#### Scenario: Override with custom component

**Given** a TextInput built with `customImplementation = "RichTextEditor"`
**When** code generation processes the element
**Then** the value `"RichTextEditor"` is available to the template
