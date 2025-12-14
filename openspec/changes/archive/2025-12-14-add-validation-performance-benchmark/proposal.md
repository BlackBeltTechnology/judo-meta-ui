# Change: Add Validation Performance Benchmark with Real-World Model

## Why

The existing validation spec (`specs/validation/spec.md`) requires proving that Java (Zeta) validation is faster than EVL validation. The specification states:

> "WHEN a model with 1000+ elements is validated, THEN Java validation execution time SHALL be measurably faster than EVL validation"

Currently there is no implementation to verify this requirement. This change:

1. Extracts model characteristics from a real-world production model (RackInspect, 22,249 elements, 7MB)
2. Creates a model generator that can synthesize UI models with similar characteristics
3. Implements performance benchmark tests comparing EVL vs Zeta validation
4. Provides reproducible evidence that both validation approaches yield identical results

## What Changes

### Model Characteristics Analysis

Analysis of the RackInspect UI model (`rackinspect-ui.model`):
- **Total Elements**: 22,249 XMI elements
- **File Size**: ~7MB XML
- **Element Distribution**:
  - 4,623 Actions
  - 4,355 Icons
  - 3,151 ActionDefinitions
  - 3,120 Buttons
  - 1,507 Container children
  - 692 Columns
  - 544 Pages
  - 460 Flex containers
  - 311 TextInputs
  - 198 Tables
  - 23 Tabs

### New Test Infrastructure

**Model Generator** (`UiModelGenerator.java`):
- Generate synthetic UI models with configurable size
- Match real-world element distribution patterns
- Support varying model sizes: small (1K), medium (5K), large (20K)

**Performance Benchmark Test** (`UiValidationPerformanceTest.java`):
- Run EVL validation and measure execution time
- Run Zeta validation and measure execution time
- Calculate and report speedup factor
- Verify identical validation results between approaches
- Run multiple iterations for statistical significance

**Model Equivalence Test** (`UiValidationEquivalenceTest.java`):
- Generate synthetic model with RackInspect characteristics (~22K elements)
- Validate with both EVL and Zeta
- Assert both produce identical error/warning sets

### Performance Reporting

- Console output with timing breakdown
- Speedup factor calculation (EVL time / Zeta time)
- Validation result comparison (errors, warnings)
- Memory usage reporting (optional)

## Impact

### Affected Specs
- `validation` - MODIFIED with additional performance scenarios

### Affected Code
- **New files**:
  - `model-test/src/test/java/.../UiModelGenerator.java`
  - `model-test/src/test/java/.../UiValidationPerformanceTest.java`
  - `model-test/src/test/java/.../UiValidationEquivalenceTest.java`

### Behavioral Changes
- **Non-breaking**: Existing tests and functionality unchanged
- New optional tests (performance tests may be skipped in CI with `-DskipPerformanceTests`)

### Performance Expectations
Based on ESM benchmarks and model size, expected results:
- Small model (1K elements): Zeta ~3-5x faster
- Medium model (5K elements): Zeta ~5-7x faster with parallel execution
- Large model (20K elements): Zeta ~7-10x faster with parallel execution

## Dependencies

- Existing Zeta Java validation framework (already implemented)
- No external dependencies - all test models are generated synthetically

## Success Criteria

1. Performance test demonstrates measurable Zeta speedup over EVL
2. Both validation approaches produce identical results on all test models
3. Test is reproducible and provides consistent results
4. Synthetic RackInspect-like model (~22K elements) validates successfully with both approaches
