# Implementation Tasks: Add Zeta Java Validation Framework for UI

> **Note**: The core Zeta validation framework is already implemented in `judo-ng/runtime/judo-zeta/`.
> This task list covers only UI-specific integration work.

## 1. Project Setup

### 1.1 Add Dependencies
- [x] 1.1.1 Add `judo-zeta-common` dependency to parent `pom.xml` dependency management
- [x] 1.1.2 Add `judo-zeta-annotations` dependency to parent `pom.xml` dependency management
- [x] 1.1.3 Add `judo-zeta-validation-core` dependency to parent `pom.xml` dependency management
- [x] 1.1.4 Add judo-zeta dependencies to `model/pom.xml` with provided scope
- [x] 1.1.5 Add judo-zeta dependencies to `model-test/pom.xml` with test scope
- [x] 1.1.6 Verify dependencies resolve correctly (build compiles)

### 1.2 Create Package Structure
- [x] 1.2.1 Create `hu.blackbelt.judo.meta.ui.validation` package in model module
- [x] 1.2.2 Create `hu.blackbelt.judo.meta.ui.validation.rules` package in model module
- [x] 1.2.3 Create `hu.blackbelt.judo.meta.ui.validation.extensions` package in model module

### 1.3 Create Main Entry Point
- [x] 1.3.1 Implement `UiModelProvider` class (implements `ModelProvider`)
- [x] 1.3.2 Implement `UiJavaValidator` class with `validate()` and `validateUi()` methods
- [x] 1.3.3 Implement `UiJavaValidationException` class
- [x] 1.3.4 Add automatic validator and extension method registration

## 2. Extension Methods Implementation

### 2.1 Implement Extension Methods
- [x] 2.1.1 Implement `NamedElementExtensions.java`
  - `getFQName()` - Build fully qualified name (cached)
  - `getId()` - Get element XMI ID (cached)

## 3. Validation Rules Implementation

### 3.1 NamedElement Validations
- [x] 3.1.1 Translate `namedElement.evl` to `NamedElementValidations.java`
  - `NamedElementIsUniqueInItsContainer` - Guard: has container; Check: name unique in container
  - `NamedElementHaveToBeInApplication` - Check: has container OR is Application

### 3.2 Action Validations
- [x] 3.2.1 Translate `action.evl` to `ActionValidations.java`
  - `ActionHasLabelOrIcon` - Check: has label or icon

### 3.3 ButtonGroup Validations
- [x] 3.3.1 Translate `actionGroup.evl` to `ButtonGroupValidations.java`
  - `ButtonGroupHasLabelOrIcon` - Guard: featuredActions < buttons.size(); Check: has label or icon

### 3.4 Button Validations
- [x] 3.4.1 Translate `button.evl` to `ButtonValidations.java`
  - `ButtonHasLabelOrIcon` - Check: has label or icon

### 3.5 Column Validations
- [x] 3.5.1 Translate `column.evl` to `ColumnValidations.java`
  - `ColumnHasLabel` - Guard: container is Table; Check: has label

### 3.6 IconImage Validations
- [x] 3.6.1 Translate `iconImage.evl` to `IconImageValidations.java`
  - `IconImageHasIcon` - Check: icon is defined

### 3.7 Label Validations
- [x] 3.7.1 Translate `label.evl` to `LabelValidations.java`
  - `LabelHasLabelOrIcon` - Check: has label or icon

### 3.8 NavigationItem Validations
- [x] 3.8.1 Translate `navigationItem.evl` to `NavigationItemValidations.java`
  - `NavigationItemHasLabelOrIcon` - Check: has label or icon

### 3.9 Tab Validations
- [x] 3.9.1 Translate `tab.evl` to `TabValidations.java`
  - `TabElementIsFlex` - Check: element is Flex type
  - `TabElementHasLabelOrIcon` - Check: element has label or icon

## 4. Test Infrastructure

### 4.1 Modify Existing Tests
- [x] 4.1.1 Add `ValidatorType` enum (EVL, JAVA) to `UiValidationTest`
- [x] 4.1.2 Add `runValidation()` method that dispatches to EVL or Java validator
- [x] 4.1.3 Add `runEvlValidation()` method with constraint name extraction
- [x] 4.1.4 Add `runJavaValidation()` method

### 4.2 Convert to Parameterized Tests
- [x] 4.2.1 Convert validation tests to use `@ParameterizedTest` with `@EnumSource(ValidatorType.class)`
- [x] 4.2.2 Each test runs twice: once with EVL, once with Java
- [x] 4.2.3 Keep existing test models and assertions

### 4.3 Validation Test Cases
- [x] 4.3.1 Add test for `NamedElementIsUniqueInItsContainer`
- [x] 4.3.2 Add test for `NamedElementHaveToBeInApplication`
- [x] 4.3.3 Add test for `ButtonGroupHasLabelOrIcon`
- [x] 4.3.4 Add test for `ButtonHasLabelOrIcon`
- [x] 4.3.5 Add test for `ButtonWithLabelIsValid` (valid case)
- [x] 4.3.6 Add test for `ColumnHasLabel`
- [x] 4.3.7 Add test for `IconImageHasIcon`
- [x] 4.3.8 Add test for `LabelHasLabelOrIcon`
- [x] 4.3.9 Add test for `NavigationItemHasLabelOrIcon`
- [x] 4.3.10 Add test for `TabElementIsFlex`
- [x] 4.3.11 Add test for `TabElementHasLabelOrIcon`

## 5. Integration and Verification

### 5.1 Build Verification
- [x] 5.1.1 Run `mvn clean install` - all modules compile
- [x] 5.1.2 All existing tests pass
- [x] 5.1.3 New parameterized tests pass with both EVL and Java

### 5.2 Result Equivalence
- [x] 5.2.1 Verify EVL and Java produce identical errors for each test case
- [x] 5.2.2 Verify EVL and Java produce identical warnings for each test case

## Final File Structure

**model/src/main/java/hu/blackbelt/judo/meta/ui/validation/**
- `UiModelProvider.java` - EMF model traversal
- `UiJavaValidator.java` - Main entry point
- `UiJavaValidationException.java` - Validation exception

**model/src/main/java/hu/blackbelt/judo/meta/ui/validation/extensions/**
- `NamedElementExtensions.java` - getFQName(), getId()

**model/src/main/java/hu/blackbelt/judo/meta/ui/validation/rules/**
- `NamedElementValidations.java` (2 constraints)
- `ActionValidations.java` (1 constraint)
- `ButtonGroupValidations.java` (1 constraint)
- `ButtonValidations.java` (1 constraint)
- `ColumnValidations.java` (1 constraint)
- `IconImageValidations.java` (1 constraint)
- `LabelValidations.java` (1 constraint)
- `NavigationItemValidations.java` (1 constraint)
- `TabValidations.java` (2 constraints)

**model-test/src/test/java/hu/blackbelt/judo/meta/ui/runtime/**
- `UiValidationTest.java` - Modified with parameterized tests for both EVL and Java validation

## Test Results
- 22 parameterized tests (11 test methods × 2 validators)
- All tests pass with BUILD SUCCESS
- Both EVL and Java validators produce identical results
