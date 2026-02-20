# core-elements Specification

## Purpose
Defines the abstract base classes that all UI metamodel elements inherit from: naming, containment hierarchy, FQName resolution, labeling, visual layout properties, state control, and data binding foundations. Implemented in `model/model/ui.ecore` (root `ui` package).

## Requirements

### Requirement: Named Element Identity and Hierarchy

Every model element SHALL have a name and support fully qualified name (FQName) resolution via containment hierarchy using `::` as separator.

#### Scenario: Resolve fully qualified name through containment

**Given** an Application named `"MyApp"` containing a PageDefinition named `"OrderPage"` containing a Container named `"mainFlex"`
**When** `getFQName()` is called on the Container
**Then** the result is `"MyApp::OrderPage::mainFlex"`

#### Scenario: Resolve owner element

**Given** a TextInput named `"nameField"` contained in a Flex named `"formLayout"`
**When** `getOwner()` is called on the TextInput
**Then** the result is the Flex element `"formLayout"`

---

### Requirement: Named Element Uniqueness

Named elements within the same container SHALL have unique names using case-insensitive comparison.

#### Scenario: Reject duplicate names in same container

**Given** a Flex container with two children named `"MyField"` and `"myfield"`
**When** the model is validated
**Then** validation produces an error: "Named element {FQName} is not unique in its container"

#### Scenario: Allow same name in different containers

**Given** two separate Flex containers each containing a child named `"label"`
**When** the model is validated
**Then** no uniqueness error is produced

---

### Requirement: Named Element Containment

Every NamedElement except the Application root SHALL be contained in a parent element.

#### Scenario: Reject orphaned element

**Given** a NamedElement that is not contained in any parent and is not an Application
**When** the model is validated
**Then** validation produces an error: "Named element {name} have to be presented in container"

#### Scenario: Application needs no container

**Given** an Application element at the root of the model
**When** the model is validated
**Then** no containment error is produced for the Application

---

### Requirement: Annotation Metadata

Any NamedElement SHALL support attaching Annotation references for arbitrary metadata tagging.

#### Scenario: Attach annotations to element

**Given** an Annotation named `"customTag"` defined in the Application's `availableAnnotations`
**When** the annotation is added to a TextInput's `annotations` reference list
**Then** the TextInput's annotations list contains the `"customTag"` annotation

---

### Requirement: Visual Element Layout Properties

VisualElement SHALL support grid-based sizing (`col`, `row`), fit/stretch modes, explicit size, size constraints, and alignment positioning.

#### Scenario: Set grid span on visual element

**Given** a TextInput built with `col = 6` and `row = 2`
**When** the element is queried
**Then** `col` returns `6` and `row` returns `2`

#### Scenario: Apply size constraints

**Given** a Table built with a SizeConstraint where `minWidth = 400` and `maxWidth = 800`
**When** the constraint is set on the Table's `sizeConstraint` containment
**Then** `sizeConstraint.minWidth` returns `400` and `sizeConstraint.maxWidth` returns `800`

---

### Requirement: Visual Element State Control

VisualElement SHALL support static state flags (`isDisabled`, `isReadonly`, `isRequired`, `isHidden`) and dynamic state bindings (`visibleBy`, `enabledBy`, `hiddenBy`) referencing AttributeType.

#### Scenario: Set static disabled state

**Given** a TextInput built with `isDisabled = true`
**When** the element is queried
**Then** `isDisabled` returns `true`

#### Scenario: Bind dynamic visibility to attribute

**Given** a TextInput with `visibleBy` referencing an AttributeType `"showDetails"` of BooleanType
**When** code generation processes the element
**Then** the generated UI conditionally renders based on the `"showDetails"` attribute value

#### Scenario: Bind dynamic hidden state to attribute

**Given** a Button with `hiddenBy` referencing an AttributeType `"isLocked"`
**When** code generation processes the element
**Then** the generated UI hides the button when `"isLocked"` evaluates to true

---

### Requirement: Container Children and Action Groups

Container SHALL hold an ordered list of VisualElement children and an optional list of ButtonGroup action groups.

#### Scenario: Add children to container

**Given** a Container built with children `[TextInput, NumericInput, DateInput]`
**When** the children list is queried
**Then** it returns all three inputs in insertion order

---

### Requirement: Reference-Typed Data Binding

ReferenceTypedVisualElement (used by Table and Link) SHALL support binding to a DataElement and querying its concrete type (RelationType or OperationParameterType).

#### Scenario: Query relation type from data element

**Given** a Table with `dataElement` set to a RelationType `"orders"` targeting ClassType `"Order"`
**When** `getIsRelationType()` is called
**Then** the result is `true`
**And** `getRelationType()` returns the `"orders"` RelationType
**And** `getTargetClassType()` returns the `"Order"` ClassType

---

### Requirement: Attribute-Based Data Binding

AttributeBased elements (Input components) SHALL reference an AttributeType defining the data field they edit.

#### Scenario: Bind input to attribute

**Given** a TextInput with `attributeType` referencing AttributeType `"customerName"` of StringType
**When** `attributeType` is queried
**Then** the result is the `"customerName"` AttributeType

---

### Requirement: Page Container Resolution

Any VisualElement SHALL resolve its nearest PageContainer ancestor via `getPageContainer()`.

#### Scenario: Resolve page container from nested element

**Given** a TextInput nested inside a Flex inside a PageContainer
**When** `getPageContainer()` is called on the TextInput
**Then** the result is the PageContainer ancestor
