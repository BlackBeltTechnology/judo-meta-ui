# Action System Advanced Specification

## Purpose
Defines advanced action types that build on the core action system: operation calls (with form/selector/parameterless/bulk variants), form openers, selector dialogs, autocomplete, bulk operations, row-specific actions, inline editing, and pre-fetch actions. Implemented in `model/model/ui.ecore`.

## Source Files

- Metamodel: `model/model/ui.ecore`

## Requirements

### Requirement: Call Operation Action Hierarchy

CallOperationActionDefinition SHALL reference an OperationType and provide four subclasses: InputFormCallOperationActionDefinition (opens a form for input), InputSelectorCallOperationActionDefinition (opens a selector for input), ParameterlessCallOperationActionDefinition (no input needed), and BulkCallOperationActionDefinition (operates on multiple selected items).

#### Scenario: Parameterless operation call

**Given** a ParameterlessCallOperationActionDefinition with `operation` referencing an OperationType `"approve"`
**When** `getIsCallOperationAction()` is called
**Then** the result is `true`
**And** the `operation` reference resolves to `"approve"`

#### Scenario: Operation call with input form

**Given** an InputFormCallOperationActionDefinition with `operation` referencing an OperationType `"sendEmail"` whose input parameter is an OperationParameterType targeting ClassType `"EmailInput"`
**When** the action is triggered
**Then** a form is opened for the user to fill in the `"EmailInput"` structure before the operation executes

#### Scenario: Bulk operation call on selected rows

**Given** a BulkCallOperationActionDefinition with `operation` referencing `"archive"` and the parent Table has `allowSelectMultiple` set to `true`
**When** `getIsBulkAction()` is checked
**Then** `isBulk` is `true`
**And** the operation executes on all selected rows

---

### Requirement: Form Opening Actions

OpenFormActionDefinition SHALL provide subclasses for opening creation forms (OpenCreateFormActionDefinition) and operation input forms (OpenOperationInputFormActionDefinition), with a `formFor` reference to the originating action.

#### Scenario: Open a creation form

**Given** an OpenCreateFormActionDefinition with `formFor` referencing a CreateActionDefinition
**When** the form action is triggered
**Then** an empty creation form is presented
**And** `formFor` links back to the CreateActionDefinition that will execute on submit

#### Scenario: Open an operation input form

**Given** an OpenOperationInputFormActionDefinition with `formFor` referencing an InputFormCallOperationActionDefinition
**When** the form action is triggered
**Then** a form is presented for entering operation parameters

---

### Requirement: Selector Dialog Actions

OpenSelectorActionDefinition SHALL provide subclasses for add selection (OpenAddSelectorActionDefinition), set selection (OpenSetSelectorActionDefinition), and operation input selection (OpenOperationInputSelectorActionDefinition), with a `selectorFor` reference. SelectorRangeActionDefinition SHALL provide the data source for the selector.

#### Scenario: Set relation via selector dialog

**Given** an OpenSetSelectorActionDefinition with `selectorFor` referencing a SetActionDefinition
**And** a SelectorRangeActionDefinition that fetches available items
**When** the selector dialog flow is executed
**Then** the selector opens, SelectorRangeActionDefinition populates the available items, and the user's selection triggers the SetActionDefinition

#### Scenario: Add items via selector dialog

**Given** an OpenAddSelectorActionDefinition with `selectorFor` referencing an AddActionDefinition
**When** the selector dialog flow is executed
**Then** the user can pick multiple items from the selector to add to the collection

---

### Requirement: Autocomplete Actions

The metamodel SHALL provide AutocompleteRangeActionDefinition (fetch filtered suggestions), AutocompleteSetActionDefinition (set via autocomplete on Links), and AutocompleteAddActionDefinition (add via autocomplete on Tables) as lightweight alternatives to selector dialogs.

#### Scenario: Autocomplete on a link component

**Given** a Link with `autocompleteRangeActionDefinition` set to an AutocompleteRangeActionDefinition and `autocompleteSetActionDefinition` set to an AutocompleteSetActionDefinition
**When** the user types in the link's input field
**Then** AutocompleteRangeActionDefinition fetches filtered suggestions
**And** selecting a suggestion triggers AutocompleteSetActionDefinition

#### Scenario: Autocomplete add on a table

**Given** a Table with `autocompleteAddActionDefinition` set to an AutocompleteAddActionDefinition
**When** the user types in the table's autocomplete field
**Then** AutocompleteAddActionDefinition provides suggestions for adding items to the table's collection

---

### Requirement: Bulk Operations

BulkDeleteActionDefinition and BulkRemoveActionDefinition SHALL operate on multiple selected rows from a Table with `allowSelectMultiple = true`.

#### Scenario: Bulk delete selected rows

**Given** a Table with `allowSelectMultiple` set to `true` and a `rowActionButtonGroup` containing a Button with a BulkDeleteActionDefinition
**When** `getIsBulkDeleteAction()` is called on the BulkDeleteActionDefinition
**Then** the result is `true`

#### Scenario: Bulk remove from collection

**Given** a BulkRemoveActionDefinition in a Table's `rowActionButtonGroup`
**When** `getIsBulkRemoveAction()` is called
**Then** the result is `true` (removes items from collection without deleting them)

---

### Requirement: Row-Specific Actions

RowDeleteActionDefinition SHALL delete a single table row. RowOpenPageActionDefinition SHALL navigate from a row to a detail page via a `linkRelation` indirection. InlineCreateRowActionDefinition SHALL create new rows inline within a table.

#### Scenario: Navigate from row via link relation

**Given** a RowOpenPageActionDefinition with `linkRelation` referencing a DataElement `"orderDetail"` and the wrapping Action targeting `"OrderDetailPage"`
**When** the row navigation is triggered
**Then** the system follows the `linkRelation` indirection to get the correct data element before navigating to the target page

#### Scenario: Inline row creation

**Given** a Table with `isInlineEditable` set to `true` and an InlineCreateRowActionDefinition in the table's action definitions
**When** `getIsInlineCreateRowAction()` is called (via type checking)
**Then** the result is `true`
**And** a new empty row is added directly in the table

---

### Requirement: Other Advanced Actions

CustomActionDefinition SHALL carry a custom `actionName` string. GetTemplateActionDefinition SHALL retrieve a template for form initialization. ViewActionDefinition SHALL open a read-only view. ExportActionDefinition SHALL export table data.

#### Scenario: Custom action with action name

**Given** a CustomActionDefinition with `actionName` set to `"SEND_EMAIL"`
**When** `getIsCustomAction()` is called and `actionName` is queried
**Then** `getIsCustomAction()` returns `true`
**And** `actionName` is `"SEND_EMAIL"`

#### Scenario: Check button for custom action

**Given** a Button with `actionDefinition` set to a CustomActionDefinition
**When** `isCustomButton()` is called on the Button
**Then** the result is `true`

## Cross-References

- Core action pattern (ActionDefinition, Action, Button, ButtonGroup, Confirmation): see [action-system-core](../action-system-core/spec.md)
- Table (where table/row/autocomplete actions live): see [table-component](../table-component/spec.md)
- Link (where link/autocomplete actions live): see [link-component](../link-component/spec.md)
- OperationType (referenced by CallOperationActionDefinition): see [data-model-structure](../data-model-structure/spec.md)
- Page structure (where actions are placed): see [page-structure](../page-structure/spec.md)
