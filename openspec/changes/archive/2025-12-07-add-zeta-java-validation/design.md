# Design: Zeta Java Validation Framework for UI Metamodel

## Context

The judo-meta-ui module uses EVL (Epsilon Validation Language) for model validation. While functional, EVL has limitations in IDE support, debugging, and performance. The judo-meta-esm module has successfully implemented a Java-based validation framework (Zeta) that addresses these issues.

This design follows the proven ESM pattern to add Java validation to the UI metamodel while maintaining EVL for backward compatibility.

### Stakeholders
- **Developers**: Better IDE support and debugging
- **QA**: Confidence from dual validation testing
- **Users**: Unchanged experience (validation is transparent)

### Constraints
- Must maintain 100% compatibility with existing EVL validation
- Must follow ESM framework patterns for cross-project consistency
- Core Zeta framework already exists in `judo-ng/runtime/judo-zeta/`

## Goals / Non-Goals

### Goals
1. Translate all 10 active UI EVL constraints to Java
2. Parameterized tests run both EVL and Java validation
3. Identical validation results between EVL and Java
4. Performance improvement through Java parallel execution
5. Add performance test comparing EVL vs Java

### Non-Goals
1. NOT deprecating EVL (future consideration)
2. NOT adding new validation rules
3. NOT modifying existing EVL files

## Architecture

### Package Structure

```
hu.blackbelt.judo.meta.ui/
├── validation/
│   ├── UiValidator.java                    # Main entry point
│   ├── UiModelProvider.java                # ModelProvider impl
│   ├── UiJavaValidationException.java      # Custom exception
│   ├── rules/
│   │   ├── NamedElementValidations.java    # 2 constraints
│   │   ├── ActionValidations.java          # 1 constraint
│   │   ├── ButtonGroupValidations.java     # 1 constraint
│   │   ├── ButtonValidations.java          # 1 constraint
│   │   ├── ColumnValidations.java          # 1 constraint
│   │   ├── IconImageValidations.java       # 1 constraint
│   │   ├── LabelValidations.java           # 1 constraint
│   │   ├── NavigationItemValidations.java  # 1 constraint
│   │   └── TabValidations.java             # 2 constraints
│   └── extensions/
│       └── NamedElementExtensions.java     # getFQName, getId
```

### Component Responsibilities

#### UiValidator
Main entry point providing:
- `validate(log, model)` - Returns list of validation failures
- `validateUi(log, model, expectedErrors, expectedWarnings)` - Validates and checks expectations

#### UiModelProvider
Implements `ModelProvider` interface:
- `getAllContents(resourceSet, type)` - Get all UI elements of a type
- `getName(element)` - Get element name
- `getTypeName(element)` - Get human-readable type name

#### Validation Rule Classes
Each class:
- Annotated with `@ValidationContext(EClass.class)`
- Contains methods returning `ValidationRule` functional interface
- Methods annotated with `@Constraint` or `@Critique`

### UI Constraint Summary

| Constraint | Context | Guard | Description |
|------------|---------|-------|-------------|
| `NamedElementIsUniqueInItsContainer` | NamedElement | has container | Name unique in container |
| `NamedElementHaveToBeInApplication` | NamedElement | - | Has container or is Application |
| `ActionContainerSameWithActionDefinition` | Action | - | Container matches actionDefinition |
| `ButtonGroupHasLabelOrIcon` | ButtonGroup | featuredActions < buttons.size() | Has label or icon |
| `ButtonHasLabelOrIcon` | Button | - | Has label or icon |
| `ColumnHasLabel` | Column | container is Table | Has label |
| `IconImageHasIcon` | IconImage | - | Has icon defined |
| `LabelHasLabelOrIcon` | Label | - | Has label or icon |
| `NavigationItemHasLabelOrIcon` | NavigationItem | - | Has label or icon |
| `TabElementIsFlex` | Tab | - | Element is Flex type |
| `TabElementHasLabelOrIcon` | Tab | - | Element has label or icon |

### Test Architecture

```
model-test/
└── src/test/java/hu/blackbelt/judo/meta/ui/
    ├── ValidatorType.java              # EVL | JAVA enum
    ├── AbstractUiValidationTest.java   # Base class with helpers
    ├── UiValidationTest.java           # Parameterized validation tests
    └── UiValidationPerformanceTest.java # Performance benchmark
```

**Parameterized Test Pattern:**
```java
@ParameterizedTest(name = "testButtonHasLabelOrIcon [{0}]")
@EnumSource(ValidatorType.class)
void testButtonHasLabelOrIcon(ValidatorType type) throws Exception {
    this.validatorType = type;
    initModel();
    
    // Build model with invalid button (no label, no icon)
    Button button = newButtonBuilder().withName("InvalidButton").build();
    // ... add to model ...
    
    runValidation(
        ImmutableList.of("ButtonHasLabelOrIcon"),
        ImmutableList.of()
    );
}
```

## Decisions

### Decision 1: Follow ESM Framework Pattern Exactly
**What**: Use identical package structure, class names, and patterns from ESM.

**Why**:
- Proven production-ready implementation
- Consistency across Judo metamodels
- Reduces learning curve

**Alternatives**: Custom UI-specific architecture - Rejected as unnecessary divergence.

### Decision 2: Dual Validation via Parameterized Tests
**What**: Each test case runs twice - once with EVL, once with Java.

**Why**:
- Guarantees result equivalence
- Catches translation errors immediately
- Minimal code duplication

### Decision 3: Skip Empty EVL Contexts
**What**: Don't create Java classes for EVL files with only commented-out constraints.

**Why**:
- `actionDefinition.evl`, `link.evl`, `table.evl`, `pageDefinition.evl` have no active constraints
- Creating empty validation classes adds no value
- Can be added later if constraints are uncommented

## Risks / Trade-offs

### Risk 1: Translation Errors
**Risk**: EVL-to-Java translation may introduce subtle semantic differences.

**Mitigation**: Parameterized tests verify equivalence for every constraint.

### Risk 2: Maintenance Burden
**Risk**: Two validation implementations to maintain.

**Mitigation**: Tests ensure both stay synchronized; Java is easier to maintain.

## Performance Expectations

Based on ESM benchmarks:
- Java validation is ~7-8x faster than EVL
- Speedup comes from:
  - Parallel execution for large models
  - No EVL interpreter overhead
  - Cached extension methods

UI metamodel is smaller than ESM/PSM, so absolute times will be smaller, but relative speedup should be similar.

## Migration Plan

### Phase 1: This Change
1. Add Zeta dependencies
2. Implement all validation rules
3. Add parameterized tests
4. Add performance test

### Phase 2: Future
- Monitor for discrepancies
- Consider EVL deprecation if Java proves sufficient
- No immediate migration required - both coexist

## References

- ESM Java Validation: `/judo-ng/models/judo-meta-esm/model/src/main/java/hu/blackbelt/judo/meta/esm/validation/`
- Zeta Framework: `/judo-ng/runtime/judo-zeta/`
- UI EVL Files: `model/src/main/epsilon/validations/`
