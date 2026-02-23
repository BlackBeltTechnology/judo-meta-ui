## 1. Column EVL Rules

- [ ] 1.1 Add `ColumnRepresentationOfRelationRequiresRepresentsRelation` constraint to `model/src/main/epsilon/validations/column.evl` — guard on `representationOfRelation.isDefined()`, check that `representsRelation.isDefined()`

## 2. ButtonGroup EVL Rules

- [ ] 2.1 Add `FabButtonGroupMustHaveButtons` constraint to `model/src/main/epsilon/validations/actionGroup.evl` — guard on `self.isFab == true`, check that `self.buttons.size() > 0`
- [ ] 2.2 Add `NonFabButtonGroupShouldUseDefaultAlignment` critique (warning) to `model/src/main/epsilon/validations/actionGroup.evl` — guard on `self.isFab == false`, check that alignment equals `BOTTOM_RIGHT` (default)

## 3. Tests

- [ ] 3.1 Add test `testColumnRepresentationOfRelationWithoutRepresentsRelation` to `UiValidationTest.java` — build a Column with `representationOfRelation` set but `representsRelation` null, expect error `"ColumnRepresentationOfRelationRequiresRepresentsRelation|..."`. Also verify no error when both are set.
- [ ] 3.2 Add test `testFabButtonGroupWithNoButtons` to `UiValidationTest.java` — build a ButtonGroup with `isFab=true` and empty buttons list, expect error `"FabButtonGroupMustHaveButtons|..."`. Also verify no error when buttons exist.
- [ ] 3.3 Add test `testNonFabButtonGroupWithNonDefaultAlignment` to `UiValidationTest.java` — build a ButtonGroup with `isFab=false` and `alignment=TOP_LEFT`, expect warning `"NonFabButtonGroupShouldUseDefaultAlignment|..."`. Also verify no warning for FAB groups or default alignment.

## 4. Spec Sync

- [ ] 4.1 Sync the delta spec to update `openspec/specs/validation/evl-rules/spec.md` with the three new requirements
