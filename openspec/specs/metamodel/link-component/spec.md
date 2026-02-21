# Link Component Specification

## Purpose
Defines the Link metamodel element for displaying a reference to a single related object with support for autocomplete, actions, and navigation. Unlike Table (which shows collections), Link shows a single related item as a textual representation with inline actions. Implemented in `model/model/ui.ecore`.

## Source Files

- Metamodel: `model/model/ui.ecore`
- Validation: `model/src/main/epsilon/validations/link.evl` (currently no active rules)

## Requirements

### Requirement: Link Data Binding and Parts

A Link SHALL be bound to a DataElement (typically a RelationType) and SHALL contain one or more Column elements as "parts" that compose the link's display text.

#### Scenario: Construct link with display parts

**Given** a ClassType `"Order"` with a RelationType `"customer"` targeting ClassType `"Customer"` which has attributes `"firstName"` and `"lastName"`
**When** a Link is constructed with `dataElement` referencing `"customer"` and two Column parts referencing `"firstName"` and `"lastName"` AttributeTypes
**Then** the Link's `parts` list contains both Column elements
**And** `getColumns()` returns the same list as `parts`

#### Scenario: Link parts are concatenated for display

**Given** a Link with two parts: Column with `format` `"%s"` referencing `"firstName"` and Column with `format` `"%s"` referencing `"lastName"`
**When** the Link's display text is composed
**Then** the parts are concatenated to form the full display text (e.g., "John Doe")

---

### Requirement: Link Autocomplete

A Link SHALL support autocomplete via `autocompleteRangeActionDefinition` (for fetching filtered suggestions) and `autocompleteSetActionDefinition` (for setting a value via autocomplete selection).

#### Scenario: Configure autocomplete on a link

**Given** a Link with `autoCompleteRows` set to `5`
**And** `autocompleteRangeActionDefinition` set to an AutocompleteRangeActionDefinition
**And** `autocompleteSetActionDefinition` set to an AutocompleteSetActionDefinition
**When** the Link's autocomplete capability is queried
**Then** `autoCompleteRows` is `5` (number of suggestions shown)
**And** both autocomplete action definitions are present

---

### Requirement: Link Action Button Group

A Link SHALL support an `actionButtonGroup` containing Buttons for set, unset, and navigate actions.

#### Scenario: Retrieve link action definitions

**Given** a Link with an `actionButtonGroup` containing Buttons for Set and Unset actions
**When** `getActionDefinitions()` is called
**Then** the result contains the SetActionDefinition and UnsetActionDefinition from the button group

---

### Requirement: Link Eager vs Lazy Loading

A Link SHALL support eager loading (`isEager = true`) where data is loaded with the parent form, and lazy loading (default) where data is fetched on demand.

#### Scenario: Eager link loads with parent

**Given** a Link with `isEager` set to `true`
**When** the link's loading strategy is determined
**Then** the link data is loaded alongside the parent form data without a separate network request

---

### Requirement: Link Selector Pagination

A Link SHALL support `selectorRowsPerPage` to control pagination when opening a selector dialog for choosing the link target.

#### Scenario: Configure selector pagination for link

**Given** a Link with `selectorRowsPerPage` set to `15`
**When** a selector dialog is opened from the link
**Then** the selector table uses `15` rows per page

---

### Requirement: Link Additional Mask

A Link SHALL support `additionalMaskAttributes` and `additionalMaskRelations` to fetch data beyond visible parts.

#### Scenario: Prefetch additional attributes for a link

**Given** a Link with parts displaying `"name"` and `additionalMaskAttributes` including `"email"` and `"phone"`
**When** the link's data fetch mask is computed
**Then** the fetch includes both the visible part attribute and the additional `"email"` and `"phone"` attributes

---

### Requirement: Link Refresh Action

A Link SHALL support a `refreshActionDefinition` to reload the link's data on demand.

#### Scenario: Configure refresh on a link

**Given** a Link with `refreshActionDefinition` set to a RefreshRelationActionDefinition
**When** the link's refresh capability is queried
**Then** the `refreshActionDefinition` is present and can be triggered to reload link data

## Cross-References

- Base classes (VisualElement, ReferenceTypedVisualElement): see [core-elements](../core-elements/spec.md)
- Column class (reused as parts): see [table-component](../table-component/spec.md)
- Action system (ButtonGroup, Set/Unset actions): see [action-system-core](../action-system-core/spec.md)
- Autocomplete actions: see [action-system-advanced](../action-system-advanced/spec.md)
- Data binding: see [data-model-structure](../data-model-structure/spec.md)
