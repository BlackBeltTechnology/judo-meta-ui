## 1. Ecore Model Changes

- [x] 1.1 Add `floating` boolean attribute to `ButtonGroup` in `model/model/ui.ecore` with `defaultValueLiteral="false"`
- [x] 1.2 Add `floatingPosition` attribute to `ButtonGroup` in `model/model/ui.ecore` with type `#//Alignment` (optional, no lowerBound)
- [x] 1.3 Update `model/model/ui.emf` (Emfatic) to match the Ecore changes

## 2. GenModel and Code Generation

- [x] 2.1 Reload `model/model/ui.genmodel` from the updated Ecore model
- [x] 2.2 Regenerate Java model classes from the updated GenModel

## 3. Epsilon Validation

- [x] 3.1 Add EVL constraint in `model/src/main/epsilon/validations/actionGroup.evl`: floating ButtonGroup must be contained in a `Container` (via `actionButtonGroups`), not in `Table` or `Link` — produce validation error
- [x] 3.2 Add EVL constraint in `model/src/main/epsilon/validations/actionGroup.evl`: if `floating = true` and `floatingPosition` is a non-corner value (not TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT), emit a validation warning

## 4. Test Model

- [x] 4.1 Update `generator-maven-plugin-test/src/test/resources/ActionGroupTest-ui.model` with test cases for floating ButtonGroup on Container (valid)
- [x] 4.2 Add test cases for floating ButtonGroup on Table and Link (invalid — should trigger validation error)
- [x] 4.3 Add test case for non-corner floatingPosition value (should trigger validation warning)

## 5. Verification

- [x] 5.1 Run `mvn clean install` to verify the full build succeeds with model changes
- [x] 5.2 Verify that existing models without `floating` attribute load and validate without errors (backward compatibility)
