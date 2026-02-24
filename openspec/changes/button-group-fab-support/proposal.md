## Why

Mobile applications need Floating Action Button (FAB) support for action groups. Currently, ButtonGroup can only render as a standard inline button group. There is no way to annotate an action group as a FAB in the designer or the UI model, preventing mobile-optimized layouts where primary actions float over content in a fixed screen position.

## What Changes

- Add a `floating` boolean attribute to `ButtonGroup` in the Ecore model, enabling FAB rendering mode
- Add a `floatingPosition` attribute to `ButtonGroup` reusing the existing `Alignment` enum, allowing designers to specify which screen corner the FAB appears in
- When `floating = true`, the React frontend renders the ButtonGroup using MUI `Fab` and `SpeedDial` components instead of the standard button group
- The existing `featuredActions` attribute drives how many buttons are visible as individual Fabs vs. collapsed into a SpeedDial
- Add model validation: `floating = true` is only valid on `Container.actionButtonGroups`, not on `Table` or `Link` button groups
- If `floatingPosition` is set to a non-corner value (e.g. `CENTER`), it falls back to `BOTTOM_RIGHT`

## Capabilities

### New Capabilities
- `floating-button-group`: Defines the model attributes, rendering behavior, position rules, and validation constraints for floating (FAB) ButtonGroups

### Modified Capabilities
None - this is a new opt-in capability that does not change existing ButtonGroup behavior.

## Impact

- **UI Ecore model** (`model/model/ui.ecore`): Two new attributes on `ButtonGroup`
- **Emfatic model** (`model/model/ui.emf`): Corresponding changes
- **GenModel** (`model/model/ui.genmodel`): Regenerate after Ecore changes
- **Epsilon validations** (`model/src/main/epsilon/validations/actionGroup.evl`): New constraint for floating context
- **ESM / Designer**: Must expose `floating` and `floatingPosition` as configurable properties on ButtonGroup widgets
- **React template** (`judo-ui-react-template`): New rendering logic using MUI `Fab` / `SpeedDial` (separate project)
- **Generated Java classes**: Will be regenerated from the updated Ecore model
