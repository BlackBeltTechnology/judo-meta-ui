## Context

`ButtonGroup` in the Ecore model (`ui.ecore:588-593`) currently has two fields: `buttons: Button[0..*]` and `featuredActions: Int (default 0)`. It is used in three containment contexts:
- `Container.actionButtonGroups` (page-level action groups)
- `Table.tableActionButtonGroup` / `Table.rowActionButtonGroup`
- `Link.actionButtonGroup`

The `featuredActions` attribute already controls how many buttons appear directly vs. behind a dropdown. This change adds a floating (FAB) rendering mode that reuses `featuredActions` semantics in a mobile-friendly floating context.

The existing `Alignment` enum (9 values including 4 corner positions) is already defined in the model and can be reused for positioning.

## Goals / Non-Goals

**Goals:**
- Add `floating` and `floatingPosition` attributes to `ButtonGroup` in the Ecore model
- Validate that `floating = true` is only used in `Container.actionButtonGroups` context
- Define clear rendering rules mapping `featuredActions` to MUI Fab/SpeedDial behavior
- Keep the change backward-compatible — `floating` defaults to `false`, so all existing models are unaffected

**Non-Goals:**
- React/Tatami template implementation (separate project: `judo-ui-react-template`)
- ESM/Designer UI for configuring the new properties (separate project)
- Animation or transition customization for SpeedDial open/close
- Custom FAB sizing or color configuration beyond what the theme provides

## Decisions

### 1. Two new attributes on ButtonGroup, not a new class

**Decision:** Add `floating: Boolean` and `floatingPosition: Alignment` directly to `ButtonGroup`.

**Alternatives considered:**
- *New `FloatingButtonGroup` subclass* — Would require duplicating containment references in `Container`, `Table`, `Link` or introducing a common supertype. Unnecessary complexity for what is essentially a rendering hint.
- *Annotation-based approach* — Using the existing `annotations` mechanism on `NamedElement`. Too loosely typed; no IDE support, easy to misspell, hard to validate.

**Rationale:** ButtonGroup already has `featuredActions` which directly participates in the FAB rendering logic. Adding two attributes keeps the model simple and enables strong typing and IDE support in the designer.

### 2. Reuse existing `Alignment` enum for position

**Decision:** Use `Alignment` (TOP_LEFT, TOP_CENTER, TOP_RIGHT, CENTER_LEFT, CENTER, CENTER_RIGHT, BOTTOM_LEFT, BOTTOM_CENTER, BOTTOM_RIGHT) for `floatingPosition`. Non-corner values fall back to `BOTTOM_RIGHT`.

**Alternatives considered:**
- *New `FloatingPosition` enum with only 4 corners* — Cleaner semantically, but adds a new type for minimal benefit. The fallback rule handles invalid values gracefully.

**Rationale:** Reusing the existing enum avoids model bloat. The validation/generation layer treats non-corner values as `BOTTOM_RIGHT`, which is documented and predictable.

### 3. React rendering: Fab + SpeedDial hybrid

**Decision:** The React template will use the following MUI component mapping:

| Scenario | MUI Components |
|---|---|
| 1 button | Single `<Fab>` |
| N buttons, `featuredActions = 0` | `<SpeedDial>` (all actions inside) |
| N buttons, `featuredActions = K < N` | K individual `<Fab>` + `<SpeedDial>` for remaining |
| N buttons, `featuredActions >= N` | All individual `<Fab>` (no SpeedDial) |

**Fab variant logic:**
- Button has ESM label → `<Fab variant="extended">` (shows text)
- Button has no label → `<Fab>` circular (icon only)

This applies to the SpeedDial toggle button as well — if the ButtonGroup has a label, the toggle uses extended variant; otherwise icon-only.

**Alternatives considered:**
- *SpeedDial only* — Does not support `featuredActions` (all buttons hidden behind toggle). Loses the "featured actions always visible" pattern.
- *Fab + Menu/Popover* — Standard dropdown menu from a Fab. Less mobile-friendly than SpeedDial, doesn't match Material Design FAB patterns.

### 4. Validation: floating only on Container.actionButtonGroups

**Decision:** Add an Epsilon EVL constraint in `actionGroup.evl` that checks if a floating ButtonGroup's container is a `Container` (via `actionButtonGroups`). Floating on `Table` or `Link` button groups produces a validation error.

**Rationale:** FABs are page-level UI elements. A floating button inside a table row or link component makes no UX sense and would cause rendering conflicts (multiple FABs overlapping).

### 5. floatingPosition defaults and fallback

**Decision:**
- `floatingPosition` is optional (no `lowerBound` constraint)
- When `floating = true` and `floatingPosition` is not set → defaults to `BOTTOM_RIGHT`
- When `floatingPosition` is a non-corner value (CENTER, TOP_CENTER, etc.) → treated as `BOTTOM_RIGHT` by the generator/renderer
- A validation warning (not error) is emitted for non-corner values to alert the designer

## Risks / Trade-offs

- **Multiple Fabs can crowd the screen on mobile** — When `featuredActions` is high (e.g. 3-4), several floating buttons stack vertically in one corner. → Mitigation: This is a designer's choice; the model does not impose limits. Documentation should recommend `featuredActions <= 2` for mobile.

- **Alignment enum reuse allows invalid values** — CENTER, TOP_CENTER, etc. don't make sense for FAB positioning. → Mitigation: Validation warning + fallback to BOTTOM_RIGHT. Generator never produces broken output.

- **Cross-project coordination required** — Model changes here must be consumed by `judo-ui-react-template` and the ESM/Designer. → Mitigation: The model change is purely additive (new optional attributes). Existing generators that don't handle `floating` simply ignore it.
