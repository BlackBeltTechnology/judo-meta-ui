# layout-system Specification

## Purpose
Defines layout containers and spacing elements: Flex (CSS Flexbox-style directional layout), Frame (card container), TabController/Tab (tabbed navigation), Spacer, and Divider. Implemented in `model/model/ui.ecore`.

## Requirements

### Requirement: Flex Directional Layout

Flex SHALL provide directional layout (HORIZONTAL or VERTICAL) with configurable main/cross axis alignment, main axis sizing mode (MIN or MAX), and an optional `collapsible` boolean (default `false`) indicating whether the container's content can be collapsed at runtime.

#### Scenario: Create vertical flex

**Given** a Flex built with `direction = VERTICAL`, `mainAxisAlignment = START`, `crossAxisAlignment = STRETCH`
**And** children `[TextInput, NumericInput, DateInput]` are added
**When** the model is constructed
**Then** the Flex contains three children with vertical direction and stretch cross-axis alignment

#### Scenario: Shrink-to-fit with MIN main axis size

**Given** a Flex built with `mainAxisSize = MIN`
**When** the container is processed
**Then** the container minimizes its size along the main axis to fit content

#### Scenario: Create collapsible flex

**Given** a Flex built with `collapsible = true`
**When** the Flex is queried
**Then** the Flex's `isCollapsible()` returns `true`
**And** downstream generators can render collapse/expand behavior

---

### Requirement: Nested Flex Composition

Flex containers SHALL support nesting to create complex multi-directional layouts.

#### Scenario: Nest horizontal flex inside vertical flex

**Given** a vertical Flex containing a horizontal Flex with two TextInputs, then a Divider, then a Table
**When** the model is constructed
**Then** the outer Flex stacks elements vertically while the inner Flex arranges its inputs horizontally

---

### Requirement: Frame Container

Frame SHALL provide a card-like container with configurable `elevation` and `borderRadius`.

#### Scenario: Create elevated card frame

**Given** a Frame built with `elevation = 3` and `borderRadius = 8`
**When** the Frame is queried
**Then** `elevation` returns `3` and `borderRadius` returns `8`

---

### Requirement: Tab Navigation

TabController SHALL manage an ordered collection of Tab elements with configurable orientation. Each Tab's `element` SHALL be a Flex and SHALL have a label or icon.

#### Scenario: Create horizontal tab controller

**Given** a TabController built with `orientation = HORIZONTAL` and three Tabs each containing a labeled Flex
**When** the model is constructed
**Then** the TabController contains three tabs accessible via its `tabs` list

#### Scenario: Reject tab with non-Flex element

**Given** a Tab whose `element` is a TextInput (not a Flex)
**When** the model is validated
**Then** validation produces an error: "Element of tab {name} must be of type Flex."

#### Scenario: Reject tab without label or icon

**Given** a Tab whose inner Flex has no `label` and no `icon`
**When** the model is validated
**Then** validation produces an error: "Tab group {FQName} must either have a label or an icon."

---

### Requirement: Spacer Element

Spacer SHALL provide empty space using inherited VisualElement sizing properties.

#### Scenario: Insert spacer for spacing

**Given** a horizontal Flex with children `[TextInput, Spacer(col=2), Button]`
**When** the model is constructed
**Then** the Spacer occupies 2 grid columns between the input and button

---

### Requirement: Divider Element

Divider SHALL provide a visual separator line between elements.

#### Scenario: Separate sections with divider

**Given** a vertical Flex with children `[Flex, Divider, Table]`
**When** the model is constructed
**Then** the Divider separates the Flex section from the Table

---

### Requirement: Layout Calculation Utilities

UiUtils SHALL provide static methods for querying flex direction, calculating child dimension sums, and reorganizing element layout.

#### Scenario: Check flex direction

**Given** a Flex with `direction = VERTICAL`
**When** `UiUtils.isVerticalFlex()` is called
**Then** the result is `true`

#### Scenario: Sum row spans

**Given** a vertical Flex with children having `row = 2`, `row = 3`, `row = 1`
**When** `UiUtils.getSumOfRows()` is called
**Then** the result is `6`

#### Scenario: Reorganize element dimensions

**Given** a Flex with children whose dimensions need recalculation
**When** `UiUtils.organizeElements()` is called
**Then** the children's layout dimensions are recalculated based on direction and sizing mode
