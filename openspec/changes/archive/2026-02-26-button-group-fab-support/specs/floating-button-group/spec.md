## ADDED Requirements

### Requirement: ButtonGroup floating attribute
The `ButtonGroup` Ecore class SHALL have a `floating` attribute of type `Boolean` with a default value of `false`.

#### Scenario: Default value
- **WHEN** a ButtonGroup is created without setting `floating`
- **THEN** `floating` SHALL be `false` and the ButtonGroup renders as a standard inline button group

#### Scenario: Enabling floating mode
- **WHEN** `floating` is set to `true` on a ButtonGroup
- **THEN** the ButtonGroup SHALL be rendered as a Floating Action Button (FAB) group by the frontend

### Requirement: ButtonGroup floatingPosition attribute
The `ButtonGroup` Ecore class SHALL have a `floatingPosition` attribute of type `Alignment` (reusing the existing enum). The attribute SHALL be optional (no lower bound).

#### Scenario: Position not set
- **WHEN** `floating` is `true` and `floatingPosition` is not set
- **THEN** the FAB group SHALL be positioned at `BOTTOM_RIGHT`

#### Scenario: Valid corner position
- **WHEN** `floatingPosition` is set to `TOP_LEFT`, `TOP_RIGHT`, `BOTTOM_LEFT`, or `BOTTOM_RIGHT`
- **THEN** the FAB group SHALL be positioned at the specified corner

#### Scenario: Non-corner position fallback
- **WHEN** `floatingPosition` is set to a non-corner value (e.g. `CENTER`, `TOP_CENTER`, `BOTTOM_CENTER`, `CENTER_LEFT`, `CENTER_RIGHT`)
- **THEN** the FAB group SHALL fall back to `BOTTOM_RIGHT` positioning
- **AND** a validation warning SHALL be emitted indicating the value is not a valid corner position

### Requirement: Floating only valid on Container action button groups
A ButtonGroup with `floating = true` SHALL only be valid when contained in `Container.actionButtonGroups`. It SHALL NOT be valid on `Table.tableActionButtonGroup`, `Table.rowActionButtonGroup`, or `Link.actionButtonGroup`.

#### Scenario: Floating on Container action group
- **WHEN** a ButtonGroup with `floating = true` is contained in `Container.actionButtonGroups`
- **THEN** validation SHALL pass

#### Scenario: Floating on Table button group
- **WHEN** a ButtonGroup with `floating = true` is contained in `Table.tableActionButtonGroup` or `Table.rowActionButtonGroup`
- **THEN** validation SHALL produce an error

#### Scenario: Floating on Link button group
- **WHEN** a ButtonGroup with `floating = true` is contained in `Link.actionButtonGroup`
- **THEN** validation SHALL produce an error

### Requirement: Single button FAB rendering
When a floating ButtonGroup contains exactly one button, the frontend SHALL render it as a single MUI `<Fab>` component.

#### Scenario: Single button with label
- **WHEN** a floating ButtonGroup has 1 button and the button has a label (from ESM widget properties)
- **THEN** it SHALL render as `<Fab variant="extended">` displaying the label text and icon

#### Scenario: Single button without label
- **WHEN** a floating ButtonGroup has 1 button and the button has no label
- **THEN** it SHALL render as a circular `<Fab>` with icon only

### Requirement: Multiple buttons with featuredActions zero
When a floating ButtonGroup has multiple buttons and `featuredActions = 0`, the frontend SHALL render it as a pure MUI `<SpeedDial>`.

#### Scenario: SpeedDial with label
- **WHEN** a floating ButtonGroup has multiple buttons, `featuredActions = 0`, and the ButtonGroup has a label
- **THEN** the SpeedDial toggle SHALL render as `<Fab variant="extended">` with the label text
- **AND** all buttons SHALL appear as `<SpeedDialAction>` items when the SpeedDial is opened

#### Scenario: SpeedDial without label
- **WHEN** a floating ButtonGroup has multiple buttons, `featuredActions = 0`, and the ButtonGroup has no label
- **THEN** the SpeedDial toggle SHALL render as a circular `<Fab>` with icon only

### Requirement: Multiple buttons with featuredActions partial
When a floating ButtonGroup has N buttons and `featuredActions = K` where `0 < K < N`, the frontend SHALL render the first K buttons as individual `<Fab>` components and the remaining N-K buttons inside a `<SpeedDial>`.

#### Scenario: Hybrid rendering
- **WHEN** a floating ButtonGroup has 5 buttons and `featuredActions = 2`
- **THEN** 2 buttons SHALL render as individual `<Fab>` components (always visible)
- **AND** a `<SpeedDial>` toggle SHALL appear containing the remaining 3 buttons as `<SpeedDialAction>` items

#### Scenario: Featured button label logic
- **WHEN** a featured button has a label
- **THEN** it SHALL render as `<Fab variant="extended">` with label text
- **WHEN** a featured button has no label
- **THEN** it SHALL render as a circular `<Fab>` with icon only

### Requirement: Multiple buttons with featuredActions covering all
When a floating ButtonGroup has N buttons and `featuredActions >= N`, the frontend SHALL render all buttons as individual `<Fab>` components with no SpeedDial.

#### Scenario: All buttons featured
- **WHEN** a floating ButtonGroup has 3 buttons and `featuredActions = 3`
- **THEN** all 3 buttons SHALL render as individual `<Fab>` components
- **AND** no `<SpeedDial>` toggle SHALL be shown

#### Scenario: FeaturedActions exceeds button count
- **WHEN** a floating ButtonGroup has 2 buttons and `featuredActions = 5`
- **THEN** all 2 buttons SHALL render as individual `<Fab>` components
- **AND** no `<SpeedDial>` toggle SHALL be shown

### Requirement: Backward compatibility
Setting `floating` to `false` (or leaving it unset) SHALL have no effect on existing ButtonGroup rendering behavior.

#### Scenario: Existing models unaffected
- **WHEN** an existing UI model is loaded that does not set `floating` on any ButtonGroup
- **THEN** all ButtonGroups SHALL render identically to before this change

#### Scenario: floatingPosition ignored when not floating
- **WHEN** `floating` is `false` and `floatingPosition` is set to any value
- **THEN** the `floatingPosition` value SHALL be ignored and the ButtonGroup SHALL render as a standard inline button group
