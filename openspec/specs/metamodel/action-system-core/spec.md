# Action System Core Specification

## Purpose
Defines the core action pattern: ActionDefinition (what an action does) and Action (where/when context), along with Button, ButtonGroup, Confirmation, and fundamental CRUD action types. Implemented in `model/model/ui.ecore`.

## Source Files

- Metamodel: `model/model/ui.ecore`
- Validation: `model/src/main/epsilon/validations/action.evl`, `model/src/main/epsilon/validations/actionDefinition.evl`, `model/src/main/epsilon/validations/button.evl`, `model/src/main/epsilon/validations/actionGroup.evl`

## Requirements

### Requirement: ActionDefinition/Action Two-Layer Pattern

The action system SHALL use a two-layer pattern: ActionDefinition specifies WHAT an action does (abstract base with 23+ subclasses), while Action wraps it with WHERE/WHEN context (target page, data element bindings).

#### Scenario: Create an action wrapping a delete definition

**Given** a DeleteActionDefinition with `targetType` referencing ClassType `"Order"`
**When** an Action is constructed with `actionDefinition` referencing the DeleteActionDefinition, `targetPageDefinition` referencing `"OrderListPage"`, and `targetDataElement` referencing the orders relation
**Then** the Action's `actionDefinition` resolves to the DeleteActionDefinition
**And** the Action's `targetPageDefinition` resolves to `"OrderListPage"`
**And** `action.getIsDeleteAction()` returns `true`

#### Scenario: Reuse one ActionDefinition across multiple Actions

**Given** a single RefreshActionDefinition
**When** two Actions are created, each referencing the same RefreshActionDefinition but with different `targetPageDefinition` values
**Then** both Actions share the same ActionDefinition
**And** each Action has its own target page context

---

### Requirement: ActionDefinition Type Checking Operations

ActionDefinition SHALL provide 23+ boolean operations for runtime type checking (e.g., `getIsCreateAction()`, `getIsDeleteAction()`), and Action SHALL mirror these for convenience delegation.

#### Scenario: Type-check an action definition

**Given** a CreateActionDefinition instance
**When** `getIsCreateAction()` is called
**Then** the result is `true`
**And** `getIsDeleteAction()` returns `false`
**And** `getIsOpenPageAction()` returns `false`

---

### Requirement: Action Container Matching

Actions SHALL be validated to ensure their page container matches the action definition's page container, unless the action is in a NavigationController.

#### Scenario: Action container matches action definition container

**Given** a PageDefinition `"OrderPage"` with a PageContainer, and an Action whose `actionDefinition` is contained in the same PageContainer
**When** the model is validated via EVL
**Then** no container mismatch error is produced

#### Scenario: Action container mismatch produces error

**Given** a PageDefinition `"OrderPage"` with PageContainer A, and an Action whose `actionDefinition` is contained in a different PageContainer B
**When** the model is validated via EVL
**Then** validation produces an error: "Page Container of action ID: {id} Name: {FQName} have to match with the referenced actionDefinition's page container."

#### Scenario: Action in NavigationController bypasses container check

**Given** an Action contained in a NavigationController (not in a PageDefinition)
**When** the model is validated via EVL
**Then** no container mismatch error is produced regardless of the action definition's container

---

### Requirement: Button Must Have Label or Icon

Every Button SHALL have either a non-empty `label` or an `icon` to be visually identifiable.

#### Scenario: Button with label passes validation

**Given** a Button with `label` set to `"Save"` and no icon
**When** the model is validated via EVL
**Then** no error is produced for this Button

#### Scenario: Button without label or icon fails validation

**Given** a Button with empty `label` and no `icon`
**When** the model is validated via EVL
**Then** validation produces an error: "Button {FQName} must either have a label or an icon defined."

---

### Requirement: ButtonGroup Overflow Indicator

When a ButtonGroup has more buttons than `featuredActions`, it SHALL require a label or icon for the overflow/collapse indicator.

#### Scenario: ButtonGroup with hidden actions needs label

**Given** a ButtonGroup with 5 Buttons and `featuredActions` set to `2` (3 actions hidden), and no label or icon
**When** the model is validated via EVL
**Then** validation produces an error: "Button Group {FQName} has hidden actions, so it must either have a label or an icon defined."

#### Scenario: ButtonGroup with all actions visible needs no label

**Given** a ButtonGroup with 3 Buttons and `featuredActions` set to `3` (no hidden actions)
**When** the model is validated via EVL
**Then** no error is produced for the ButtonGroup

---

### Requirement: Confirmation Dialog Configuration

A Button SHALL support an optional Confirmation with `confirmationType` (NONE, CONDITIONAL, MANDATORY) and `confirmationMessage`.

#### Scenario: Configure mandatory confirmation on delete

**Given** a Button with a DeleteActionDefinition and a Confirmation with `confirmationType` set to `MANDATORY` and `confirmationMessage` set to `"Are you sure?"`
**When** the Confirmation's type is checked
**Then** `getIsConfirmationTypeMandatory()` returns `true`
**And** `confirmationMessage` is `"Are you sure?"`

#### Scenario: Configure conditional confirmation

**Given** a Button with a Confirmation where `confirmationType` is `CONDITIONAL` and `confirmationCondition` references an AttributeType `"hasUnsavedChanges"`
**When** the Confirmation's type is checked
**Then** `getIsConfirmationTypeConditional()` returns `true`
**And** `confirmationCondition` resolves to the `"hasUnsavedChanges"` attribute

---

### Requirement: CRUD Action Definitions

The metamodel SHALL provide ActionDefinition subclasses for standard CRUD operations: CreateActionDefinition (`autoOpenAfterCreate`), AddActionDefinition, DeleteActionDefinition, RemoveActionDefinition, SetActionDefinition, UnsetActionDefinition, and UpdateActionDefinition (`autoCloseOnSave`).

#### Scenario: Create action with auto-open

**Given** a CreateActionDefinition with `autoOpenAfterCreate` set to `true`
**When** a new instance is created via this action
**Then** `autoOpenAfterCreate` is `true`, indicating navigation to the created instance's form

#### Scenario: Update action with auto-close

**Given** an UpdateActionDefinition with `autoCloseOnSave` set to `true`
**When** an instance is saved via this action
**Then** `autoCloseOnSave` is `true`, indicating the form closes after save

---

### Requirement: Data and Refresh Action Definitions

The metamodel SHALL provide RefreshActionDefinition, FilterActionDefinition, ClearActionDefinition, RefreshRelationActionDefinition, and FilterRelationActionDefinition for data operations.

#### Scenario: Transient refresh action

**Given** a RefreshActionDefinition with `isTransient` set to `true`
**When** the action's transience is checked
**Then** `isTransient` is `true` (action doesn't persist state)

---

### Requirement: Navigation Action Definitions

The metamodel SHALL provide OpenPageActionDefinition, BackActionDefinition, and CancelActionDefinition for navigation operations.

#### Scenario: Navigate to a page via action

**Given** an OpenPageActionDefinition wrapped in an Action with `targetPageDefinition` referencing `"OrderDetailPage"`
**When** the action is triggered
**Then** navigation targets `"OrderDetailPage"` (target specified on the Action, not the ActionDefinition)

---

### Requirement: Button Pre-Fetch Action

A Button SHALL support an optional `preFetchActionDefinition` that executes before the main action to load prerequisites or validate conditions.

#### Scenario: Button with pre-fetch action

**Given** a Button with `actionDefinition` set to an UpdateActionDefinition and `preFetchActionDefinition` set to a PreFetchActionDefinition
**When** the Button's pre-fetch capability is queried
**Then** `preFetchActionDefinition` is present and executes before the main update action

## Cross-References

- Base classes: see [core-elements](../core-elements/spec.md)
- Advanced actions (selectors, autocomplete, bulk, operations, forms): see [action-system-advanced](../action-system-advanced/spec.md)
- Table actions: see [table-component](../table-component/spec.md)
- Link actions: see [link-component](../link-component/spec.md)
- Page structure: see [page-structure](../page-structure/spec.md)
- Validation rules: see [evl-rules](../../validation/evl-rules/spec.md)
