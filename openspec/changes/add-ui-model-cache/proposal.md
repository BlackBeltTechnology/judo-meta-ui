# Proposal: Add UI Model Cache

## Why

The UI model currently performs expensive ResourceSet traversals on every query operation (e.g., `getAllContents()`, `getStreamOf()`), causing significant performance degradation during React template generation. Each template helper call traverses the entire model to collect elements by type, resulting in O(n×m) complexity where n is model size and m is the number of helper invocations. A caching layer following the proven ESM pattern will reduce this to O(n) for cache population + O(1) for subsequent lookups.

## What Changes

- **Add `UiModelCache` class** in `model/src/main/java/hu/blackbelt/judo/meta/ui/runtime/`
  - Guava-based LoadingCache for ResourceSet-scoped cache instances
  - Cache invalidation via EMF ContentAdapter listening to model changes
  - Type-based content caches (e.g., `getAllPageDefinitions()`, `getAllTables()`)
  - Index caches for common queries (e.g., page-to-related-pages, page-to-api-imports)
  - Configurable expiration (default 5 seconds, consistent with ESM)

- **Add `CacheInvalidationAdapter` class** in `model/src/main/java/hu/blackbelt/judo/meta/ui/runtime/`
  - EMF EContentAdapter that clears cache on model modifications
  - Registered with ResourceSet on cache creation

- **Modify `UiUtils` class** to use cache for `getAllContents()` operations

- **Modify `UiModelResourceSupport` class** to use cache for `getStreamOf*()` operations

- **Add test suite** following TDD approach (tests written before implementation)

## Capabilities

### New Capabilities
- `ui-model-cache`: Core caching infrastructure for UI model ResourceSets, including cache lifecycle, invalidation, and type-based content lookups
- `cached-model-traversal`: Cached queries for common traversal patterns used by template generators (pages, tables, navigation, data types)

### Modified Capabilities
*(None - this is new functionality, no existing spec requirements change)*

## Impact

**Affected Code:**
- `model/src/main/java/hu/blackbelt/judo/meta/ui/runtime/UiUtils.java` - modify to use cache
- `model/src-gen/hu/blackbelt/judo/meta/ui/support/UiModelResourceSupport.java` - regenerate with cache support
- `model-test/` - new test classes for cache functionality

**Template Generation Impact:**
- All template helpers in `judo-ui-react-template/` benefit from faster model queries
- No API changes to template helpers - caching is transparent

**Dependencies:**
- Guava (already used by project for ESM cache)
- No new dependencies required

**Performance Expectation:**
- Template generation speedup proportional to number of helper invocations
- Large models with many pages/tables will see the most benefit
- Memory overhead: O(n) for cached contents, bounded by expiration policy
