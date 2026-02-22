## Why

The branch `feature/JNG-6266_aggregated_collections_in_table` added three metamodel features — `representationOfRelation` on Column, `isFab`/`alignment` on ButtonGroup — but no EVL validation rules or tests were created. Without validation, invalid model states (e.g., a FAB ButtonGroup with no buttons, or a Column with `representationOfRelation` set but no `representsRelation`) will go undetected, leading to runtime failures in generated UI code.

## What Changes

- Add EVL validation rules for the new `representationOfRelation` reference on Column to ensure consistency with `representsRelation`
- Add EVL validation rules for the new `isFab` and `alignment` attributes on ButtonGroup to enforce FAB-specific constraints
- Add JUnit 5 tests covering all new validation rules following existing patterns in `UiValidationTest.java`
- Update the existing EVL validation spec to document the new rules

## Capabilities

### New Capabilities
_(none — all rules extend existing validation infrastructure)_

### Modified Capabilities
- `validation/evl-rules`: Adding new EVL constraint definitions for Column relation representation and ButtonGroup FAB support, plus corresponding test scenarios

## Impact

- **EVL files**: New or modified rules in `model/src/main/epsilon/validations/column.evl` and `actionGroup.evl`
- **Tests**: New test methods in `model-test/src/test/java/hu/blackbelt/judo/meta/ui/runtime/UiValidationTest.java`
- **Spec**: Updated `openspec/specs/validation/evl-rules/spec.md` with new requirement sections
- No API changes, no breaking changes, no dependency changes
