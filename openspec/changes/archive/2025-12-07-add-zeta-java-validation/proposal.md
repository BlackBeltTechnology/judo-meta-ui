# Change: Add Zeta Java Validation Framework for UI Metamodel

## Why

The judo-meta-ui module currently uses EVL (Epsilon Validation Language) for model validation with 15 EVL files containing ~10 active constraints. Following the successful pattern established in judo-meta-esm, adding a Java-based validation framework (Zeta) provides:

- Better IDE integration (code completion, refactoring, navigation)
- Standard Java debugging capabilities
- Improved performance through parallel execution (~7-8x faster based on ESM benchmarks)
- Type-safe validation rule development
- Easier unit testing with JUnit 5 parameterized tests

The Zeta framework is already implemented at `judo-ng/runtime/judo-zeta/` and proven in production with ESM.

## What Changes

### Dependencies (Use existing judo-zeta modules)
The following components are **already available** in `judo-ng/runtime/judo-zeta/`:
- `zeta-annotations` - `@Constraint`, `@Critique`, `@Guard`, `@Satisfies`, `@Cached`, etc.
- `validation-core` - `ValidationExecutor`, `ValidationRegistry`, `ValidationContext`, etc.
- `zeta-common` - `ModelProvider`, `ExtensionMethodRegistry`

### UI-Specific Implementation (To Be Added)

**Main Entry Point:**
- `UiValidator` class - Main validation entry point with dual EVL/Java support
- `UiModelProvider` class - ModelProvider implementation for UI metamodel
- `UiJavaValidationException` class - Custom exception for validation failures

**Validation Rules Package** (`hu.blackbelt.judo.meta.ui.validation.rules`):

| EVL File | Java Class | Active Constraints |
|----------|------------|-------------------|
| `namedElement.evl` | `NamedElementValidations.java` | 2 constraints |
| `action.evl` | `ActionValidations.java` | 1 constraint |
| `actionGroup.evl` | `ButtonGroupValidations.java` | 1 constraint |
| `button.evl` | `ButtonValidations.java` | 1 constraint |
| `column.evl` | `ColumnValidations.java` | 1 constraint |
| `iconImage.evl` | `IconImageValidations.java` | 1 constraint |
| `label.evl` | `LabelValidations.java` | 1 constraint |
| `navigationItem.evl` | `NavigationItemValidations.java` | 1 constraint |
| `tab.evl` | `TabValidations.java` | 2 constraints |

**Empty contexts (no active constraints):**
- `actionDefinition.evl` - All constraints commented out
- `link.evl` - All constraints commented out
- `table.evl` - All constraints commented out (TODO comments)
- `pageDefinition.evl` - Empty context

**Extension Methods Package** (`hu.blackbelt.judo.meta.ui.validation.extensions`):
- `NamedElementExtensions.java` - `getFQName()`, `getId()` cached operations

### Test Infrastructure

**Parameterized Tests:**
- `ValidatorType` enum - EVL | JAVA selector
- `AbstractUiValidationTest` - Base class with `runValidation()` helper
- `UiValidationTest` - Parameterized tests running both EVL and Java validation

**Performance Test:**
- `UiValidationPerformanceTest` - Benchmark comparing EVL vs Java validation
- Generate model with 1000+ elements for meaningful comparison

## Impact

### Affected Specs
- `validation` (NEW) - Adds Java validation framework capability

### Affected Code
- **New files**: ~15 Java classes for UI-specific rules and infrastructure
- **Modified files**:
  - `model/pom.xml` - Add judo-zeta dependencies
  - `model-test/pom.xml` - Add test dependencies
  - `UiValidationTest.java` - Convert to parameterized tests

### Behavioral Changes
- **Non-breaking**: EVL validation continues to work exactly as before
- Both validation approaches run in parallel during tests
- Validation results must be identical between EVL and Java

### Performance Impact
- Java validation expected to be ~7-8x faster (based on ESM benchmarks)
- Automatic parallelization for large models (>5000 elements)

## Dependencies

- **judo-zeta** (`judo-ng/runtime/judo-zeta/`) - Core validation framework (already implemented)

## Success Criteria

1. All 10 active UI EVL constraints translated to Java
2. Parameterized tests run both EVL and Java validation
3. Validation results identical between EVL and Java
4. Performance test shows Java validation speedup
5. All tests pass with both validation methods
