## Context

The ESM metamodel already has a `collapsible` EBoolean attribute on `ui::Group` (default `false`). The ESM→UI transformation maps ESM Groups to `ui:Flex` elements. The UI metamodel currently has no way to carry the `collapsible` property through to code generators.

The `Flex` class in `ui.ecore` currently has: `direction`, `mainAxisAlignment`, `crossAxisAlignment`, `mainAxisSize`, `dataElement`, and `frame`. It extends `Container` (which has `children` and `actionButtonGroups`).

## Goals / Non-Goals

**Goals:**
- Add `collapsible` boolean attribute to `ui::Flex` so ESM→UI transformation can map the property
- Keep backward-compatible (default `false` means no behavioral change for existing models)
- Follow existing patterns (matches `isFab` on `ButtonGroup`)

**Non-Goals:**
- Runtime collapse behavior (handled by React templates downstream)
- `defaultCollapsed` state (always starts expanded — future work if needed)
- Validation rules (collapsible is always valid, no constraints needed)
- Collapsible on `Container` level (only Flex, matching ESM's Group-only scope)

## Decisions

### D1: Attribute type — XMLType Boolean, not Ecore EBoolean
**Decision:** Use `ecore:EDataType http://www.eclipse.org/emf/2003/XMLType#//Boolean` with `defaultValueLiteral="false"`.
**Alternatives considered:**
- `http://www.eclipse.org/emf/2002/Ecore#//EBoolean` — used by some attributes (e.g., `countCharacters`, `formatValue`), but the `isFab` precedent on `ButtonGroup` uses XMLType Boolean, which is the more recent pattern in this codebase.
**Rationale:** Consistency with the most recent boolean attribute addition (`isFab`). Both XMLType Boolean and EBoolean generate equivalent Java code (`boolean` primitive with getter/setter).

### D2: Placement — after `frame` reference in Flex
**Decision:** Add the `collapsible` attribute as the last structural feature of `Flex`, after the `frame` reference.
**Rationale:** Logical grouping — `frame` is the last reference, `collapsible` is a simple boolean flag. No ordering dependencies.

### D3: No new EOperation needed
**Decision:** No `isCollapsible()` EOperation — the generated getter from the EAttribute is sufficient.
**Rationale:** Unlike `isCard()` which is derived (checks `frame != null`), `collapsible` is a direct stored boolean. The EMF-generated `isCollapsible()` getter is all that's needed.

## Risks / Trade-offs

- [Minimal] `PageContainer` inherits from `Flex` and will gain the `collapsible` attribute. → Acceptable: it won't be set by the ESM→UI transformation unless explicitly mapped, and default `false` means no behavioral impact.
- [None] MWE2 regeneration is standard workflow, well-tested in CI.
