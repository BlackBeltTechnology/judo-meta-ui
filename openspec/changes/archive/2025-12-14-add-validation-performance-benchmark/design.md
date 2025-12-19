## Context

The Zeta Java validation framework was added to judo-meta-ui as an alternative to EVL validation. The specification requires proving that Java validation is faster and produces identical results to EVL. This design addresses how to benchmark both approaches reliably.

**Stakeholders:**
- judo-meta-ui maintainers (validation correctness)
- Build system (test execution time)
- Developers (debugging validation issues)

**Constraints:**
- Must work with existing EVL infrastructure
- Must use existing Zeta framework (no modifications)
- External model files may not be available in all CI environments

## Goals / Non-Goals

**Goals:**
- Provide reproducible performance comparison between EVL and Zeta
- Verify validation equivalence with real-world production models
- Create synthetic model generator matching real-world characteristics
- Enable performance regression detection in CI

**Non-Goals:**
- Optimizing EVL or Zeta performance (out of scope)
- Modifying existing validation rules
- Supporting models other than UI metamodel

## Decisions

### Decision 1: Model Generation Strategy

**What:** Create a programmatic model generator rather than using serialized test models.

**Why:**
- Synthetic models can be scaled to any size
- No external file dependencies for basic tests
- Element distribution can match real-world patterns
- Easier to create edge cases for testing

**Alternatives Considered:**
1. *Serialized test models* - Less flexible, harder to maintain
2. *Copy real model* - License/size concerns, single data point

### Decision 2: Benchmark Methodology

**What:** Use warmup iterations + multiple measurement iterations with statistical reporting.

**Why:**
- JIT compilation affects early iterations
- Single measurements are unreliable
- Statistical reporting provides confidence in results

**Approach:**
```
- 3 warmup iterations (discarded)
- 5 measurement iterations
- Report: avg, min, max, stddev
- Calculate speedup = EVL_avg / Zeta_avg
```

### Decision 3: Equivalence Verification

**What:** Assert that both validators produce the exact same set of constraint names for errors and warnings.

**Why:**
- Constraint names are the primary user-visible output
- Order of results may differ (parallel execution)
- Message text may have minor formatting differences

**Implementation:**
- Collect all constraint names into Sets
- Compare Sets for equality
- Report detailed diff if mismatch

### Decision 4: Synthetic Model Testing

**What:** Generate synthetic models matching real-world characteristics instead of loading external models.

**Why:**
- Tests are self-contained with no external dependencies
- Reproducible across all environments (CI, local)
- Element distribution matches real-world production models
- No license or size concerns with bundled test data

**Implementation:**
- `UiModelGenerator.ModelSize.RACKINSPECT_LIKE` generates ~22K elements
- Distribution matches RackInspect production model patterns

### Decision 5: Model Element Distribution

**What:** Generate models matching RackInspect distribution proportionally.

**Rationale:** Real-world models have specific patterns that may affect validation performance differently than random distributions.

**Distribution (per 1000 elements):**
| Element Type | Count | Percentage |
|--------------|-------|------------|
| Action | 208 | 20.8% |
| Icon | 196 | 19.6% |
| ActionDefinition | 142 | 14.2% |
| Button | 140 | 14.0% |
| Flex children | 68 | 6.8% |
| Column | 31 | 3.1% |
| Page | 24 | 2.4% |
| Flex | 21 | 2.1% |
| TextInput | 14 | 1.4% |
| Table | 9 | 0.9% |
| Tab | 1 | 0.1% |
| Other | 146 | 14.6% |

## Risks / Trade-offs

### Risk 1: Flaky Performance Tests
- **Risk:** Timing measurements can vary due to system load
- **Mitigation:** Use multiple iterations, report variance, set conservative speedup threshold (e.g., 2x minimum instead of expected 7x)

### Risk 2: Generated Model Not Representative
- **Risk:** Synthetic models may not trigger same validation paths as real models
- **Mitigation:** Match element distribution closely based on RackInspect analysis; ensure generated models pass validation

## Migration Plan

Not applicable - this is a new test capability with no migration needed.

## Open Questions

1. **Q:** Should performance tests run in regular CI or only on-demand?
   **Proposed:** Skip by default (`-DskipPerformanceTests=true`), run explicitly when needed

2. **Q:** What is the minimum acceptable speedup factor?
   **Proposed:** Assert Zeta is at least 2x faster (conservative; ESM shows 7-8x)

3. **Q:** Should we store benchmark results for historical tracking?
   **Proposed:** Out of scope for this change; console output is sufficient initially
