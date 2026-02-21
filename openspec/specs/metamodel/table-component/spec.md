# Table Component Specification

## Purpose
Defines the Table metamodel element for displaying collections of data objects in a tabular grid, with support for sorting, filtering, pagination, inline editing, bulk operations, and multiple visual representations. Implemented in `model/model/ui.ecore`.

## Source Files

- Metamodel: `model/model/ui.ecore`
- Validation: `model/src/main/epsilon/validations/table.evl`, `model/src/main/epsilon/validations/column.evl`

## Requirements

### Requirement: Table Data Binding

A Table SHALL be bound to a data element (typically a RelationType) representing the collection it displays, and SHALL contain one or more Column children.

#### Scenario: Construct table bound to a relation

**Given** a ClassType `"Order"` with a RelationType `"items"` targeting ClassType `"OrderItem"`
**When** a Table is constructed with `dataElement` referencing the `"items"` relation and at least one Column child
**Then** the Table's `dataElement` resolves to the `"items"` RelationType
**And** the Table's `columns` list contains the Column

#### Scenario: Table with no columns is structurally incomplete

**Given** a Table with `dataElement` set but zero Column children
**When** the model is inspected
**Then** the Table's `columns` list is empty (cardinality 1..* means at least one Column is expected)

---

### Requirement: Column Display Configuration

Each Column SHALL reference an AttributeType and provide a format pattern and optional sort configuration.

#### Scenario: Configure a sorted column

**Given** a Column with `attributeType` referencing a StringType attribute `"productName"`, `format` set to `"%s"`, `sort` set to `ASC`, and `sortPrecedence` set to `1`
**When** `getDefaultSortColumn()` is called on the parent Table
**Then** the result is this Column (highest sortPrecedence)

#### Scenario: Column in a table requires a label

**Given** a Column inside a Table with an empty `label`
**When** the model is validated via EVL
**Then** validation produces an error: "Column {FQName} must have a label defined."

---

### Requirement: Table Pagination

A Table SHALL support pagination via `rowsPerPage` (default 10) and optionally `selectorRowsPerPage` for selector dialog context.

#### Scenario: Default pagination

**Given** a Table with no explicit `rowsPerPage`
**When** the Table's `rowsPerPage` is queried
**Then** the default value is `10`

#### Scenario: Selector-specific pagination

**Given** a Table with `rowsPerPage` set to `25` and `selectorRowsPerPage` set to `10`
**When** the Table is used inside a selector dialog
**Then** the selector uses `selectorRowsPerPage` value `10` for pagination

---

### Requirement: Eager vs Lazy Loading

A Table SHALL support eager loading (`isEager = true`) for in-memory data management without network access, and lazy loading (default) for on-demand data fetching.

#### Scenario: Eager table manages data in memory

**Given** a Table with `isEager` set to `true`
**When** the table's loading strategy is determined
**Then** the table manages data in-memory without triggering network requests for pagination or sorting

#### Scenario: Lazy table fetches on demand

**Given** a Table with `isEager` unset or set to `false`
**When** the table's loading strategy is determined
**Then** each page change, sort change, or filter change triggers a network request

---

### Requirement: Inline Editing

When `isInlineEditable` is true, a Table SHALL support direct cell editing and inline row creation via `InlineCreateRowActionDefinition`.

#### Scenario: Enable inline editing on a table

**Given** a Table with `isInlineEditable` set to `true` and Columns referencing writable AttributeTypes
**When** the model is inspected for inline editing capability
**Then** `isInlineEditable` returns `true`
**And** the table may contain an `InlineCreateRowActionDefinition` for inline row creation

---

### Requirement: Multi-Row Selection and Bulk Actions

When `allowSelectMultiple` is true, a Table SHALL support multi-row selection, controlled by `checkboxSelection` (AUTO, ENABLED, DISABLED).

#### Scenario: Enable multi-row selection with bulk delete

**Given** a Table with `allowSelectMultiple` set to `true` and `checkboxSelection` set to `ENABLED`
**And** a `rowActionButtonGroup` containing a Button with a `BulkDeleteActionDefinition`
**When** the table's selection capability is queried
**Then** `allowSelectMultiple` is `true`
**And** `checkboxSelection` is `ENABLED`
**And** `getRowActionDefinitions()` includes the `BulkDeleteActionDefinition`

---

### Requirement: Table Action Button Groups

A Table SHALL support two action button groups: `tableActionButtonGroup` for table-level actions (header area) and `rowActionButtonGroup` for per-row actions.

#### Scenario: Retrieve table-level action definitions

**Given** a Table with a `tableActionButtonGroup` containing Buttons for Add, Export, and Refresh actions
**When** `getTableActionDefinitions()` is called
**Then** the result contains the three ActionDefinition instances from the button group

#### Scenario: Retrieve row-level action definitions

**Given** a Table with a `rowActionButtonGroup` containing Buttons for View and Delete actions
**When** `getRowActionDefinitions()` is called
**Then** the result contains the two ActionDefinition instances from the row button group

---

### Requirement: Table Representation Modes

A Table SHALL support three visual representation modes via `representationComponent`: TABLE (default grid), TAG (horizontal labels), and CARD (card grid).

#### Scenario: Set table to card representation

**Given** a Table with `representationComponent` set to `CARD`
**When** the Table's representation is queried
**Then** `representationComponent` is `CARD`

---

### Requirement: Additional Mask for Data Fetching

A Table SHALL support `additionalMaskAttributes` and `additionalMaskRelations` to fetch data beyond visible columns in a single query.

#### Scenario: Prefetch non-visible attributes

**Given** a Table with two visible Columns (name, price) and `additionalMaskAttributes` including an AttributeType `"isActive"`
**When** the table's data fetch mask is computed
**Then** the fetch includes both visible column attributes and the additional `"isActive"` attribute

---

### Requirement: Filter Configuration

A Table SHALL support Filter children for data filtering, with options for always-visible display, range filters, multi-value filters, and default operation types.

#### Scenario: Configure a range filter

**Given** a Filter with `attributeType` referencing a NumericType attribute `"price"`, `range` set to `true`, and `defaultOperation` set to `GREATER_OR_EQUAL`
**When** the Filter is added to a Table's `filters` list
**Then** the Table's `filters` contains the Filter
**And** `range` is `true` enabling min-max range filtering
**And** `defaultOperation` is `GREATER_OR_EQUAL`

#### Scenario: Always-visible multi-value filter

**Given** a Filter with `alwaysShown` set to `true` and `multiValue` set to `true`
**When** the filter visibility and selection mode are queried
**Then** `alwaysShown` is `true` (filter UI is permanently visible)
**And** `multiValue` is `true` (enabling OR logic with multiple selected values)

## Cross-References

- Base classes (VisualElement, ReferenceTypedVisualElement): see [core-elements](../core-elements/spec.md)
- Action system (ButtonGroup, action types): see [action-system-core](../action-system-core/spec.md), [action-system-advanced](../action-system-advanced/spec.md)
- Data binding (AttributeType, RelationType): see [data-model-structure](../data-model-structure/spec.md)
- Validation rules: see [evl-rules](../../validation/evl-rules/spec.md)
- Comparison with Link component: see [link-component](../link-component/spec.md)
