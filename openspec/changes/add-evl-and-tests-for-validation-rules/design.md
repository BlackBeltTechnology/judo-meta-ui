## Context

The branch added three new metamodel features without corresponding validation:

1. **Column.representationOfRelation** (`EReference → AttributeType`) — works alongside existing `representsRelation: RelationType` to support inline single aggregations in table columns. When a column represents a relation, both references should be consistently set.

2. **ButtonGroup.isFab** (`Boolean`, default `false`) — marks a ButtonGroup as a floating action button. A FAB group must contain at least one button to be meaningful.

3. **ButtonGroup.alignment** (`Alignment` enum, default `BOTTOM_RIGHT`) — positional placement for the FAB. Only meaningful when `isFab` is true.

Existing validation infrastructure is well-established: EVL files in `model/src/main/epsilon/validations/`, tests in `UiValidationTest.java` using builder patterns with `ImmutableList<String>` expected error assertions in `"ConstraintName|message substring"` format.

## Goals / Non-Goals

**Goals:**
- Add EVL rules to enforce consistency of the new Column relation references
- Add EVL rules to enforce FAB-specific constraints on ButtonGroup
- Add JUnit 5 tests for all new rules following existing patterns
- Update the existing `validation/evl-rules` spec

**Non-Goals:**
- Modifying the Ecore model itself
- Adding validation for ActionButton placement (Feature 2 — no model changes exist for this)
- Changing the validation framework or executor infrastructure

## Decisions

### Decision 1: Column relation consistency validation

**Choice:** Add a constraint `ColumnRepresentationOfRelationRequiresRepresentsRelation` to `column.evl` that checks: if `representationOfRelation` is set, then `representsRelation` must also be set.

**Rationale:** The `representationOfRelation` attribute is only meaningful in the context of an inline aggregation column, which is indicated by `representsRelation` being set. Setting `representationOfRelation` without `representsRelation` is a modeler error.

**Alternative considered:** Validate the reverse direction too (representsRelation → representationOfRelation). Rejected because `representsRelation` can exist without a derived representation attribute — the representation is optional and only needed when the UI needs a display value for the relation.

### Decision 2: FAB ButtonGroup must have buttons

**Choice:** Add a constraint `FabButtonGroupMustHaveButtons` to `actionGroup.evl` that checks: if `isFab` is true, the ButtonGroup must have at least one button.

**Rationale:** A floating action button with no buttons is meaningless and would render as an empty FAB container in the UI.

### Decision 3: Alignment only meaningful for FAB

**Choice:** Add a constraint `NonFabButtonGroupShouldUseDefaultAlignment` to `actionGroup.evl` that checks: if `isFab` is false and `alignment` is not `BOTTOM_RIGHT` (the default), produce a warning.

**Rationale:** Setting a non-default alignment on a non-FAB ButtonGroup suggests a modeling error since alignment positioning only applies to FAB rendering. This is a warning, not an error, because it doesn't break anything — it's just misleading.

### Decision 4: Test structure

**Choice:** Add new test methods to the existing `UiValidationTest.java` rather than creating separate test classes.

**Rationale:** All existing validation tests are in a single class. Following the established pattern keeps tests discoverable and consistent.

## Risks / Trade-offs

- **[Risk] Backward compatibility** — Existing models with `representationOfRelation` set but no `representsRelation` would now fail validation → Mitigation: These models would already be incorrect; the validation catches a real error.
- **[Risk] Warning vs. error for alignment** — Making the alignment check a warning means it won't block builds → Mitigation: This is intentional. Non-default alignment on non-FAB groups is suspicious but not harmful. Teams can promote to error later if needed.
