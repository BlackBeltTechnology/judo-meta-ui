# Design: UI Model Cache

## Context

The UI model (`judo-meta-ui`) currently lacks any caching infrastructure. Every query operation traverses the entire EMF ResourceSet using `resourceSet.getAllContents()`. During React template generation, template helpers invoke these queries repeatedly:

- `UiUtils.getAllContents(eObject, PageDefinition.class)` - traverses all elements
- `UiModelResourceSupport.getStreamOfUiPageDefinition()` - another full traversal
- Helper methods like `getRelatedPages()`, `getApiImportsForPage()` - multiple traversals each

The ESM model (`judo-meta-esm`) has a proven caching pattern that we can adapt. It uses Guava's `LoadingCache` with automatic expiration and EMF `EContentAdapter` for cache invalidation.

**Constraints:**
- Must maintain backward compatibility - existing code should work without changes
- TDD approach: tests must be written before implementation
- Must work in both Eclipse plugin and OSGi standalone runtime contexts
- Cache is per-ResourceSet (a ResourceSet may contain multiple Applications)

## Goals / Non-Goals

**Goals:**
- Provide O(1) lookups for type-based queries (`getAllPageDefinitions()`, `getAllTables()`, etc.)
- Provide O(1) lookups for common index queries (page-to-related-pages, page-to-api-imports)
- Transparent integration - existing helpers work without modification
- Automatic cache invalidation on model changes
- Test coverage for all cache operations using TDD

**Non-Goals:**
- Caching at Application level (ResourceSet-level only)
- Persistent caching across JVM restarts
- Distributed caching
- Modifying template helper APIs
- Changing existing ESM cache implementation

## Decisions

### 1. Cache Architecture: Adapt ESM Pattern

**Decision:** Use the same architecture as `EsmModelCache` with Guava LoadingCache and EMF ContentAdapter.

**Rationale:**
- Proven pattern in production use
- Already familiar to the team
- Handles concurrency, expiration, memory management
- No new dependencies required

**Alternatives Considered:**
- *Caffeine cache*: Newer API, but Guava is already a dependency and works well
- *Custom ConcurrentHashMap*: More control, but lose automatic expiration and loading semantics
- *EHCache*: Overkill, adds heavyweight dependency

### 2. Cache Scope: ResourceSet-Scoped with LoadingCache

**Decision:** Use `LoadingCache<ResourceSet, UiModelCache>` where each ResourceSet gets its own cache instance.

**Rationale:**
- ResourceSet is the natural boundary for EMF models
- A ResourceSet may contain multiple Applications (e.g., multi-tenant generation)
- Cache is automatically garbage collected when ResourceSet is GC'd
- Matches ESM pattern exactly

**Alternatives Considered:**
- *Application-scoped*: Would duplicate cached data across Applications in same ResourceSet
- *Global singleton*: Would mix data from different ResourceSets, incorrect isolation

### 3. Cache Invalidation: EMF EContentAdapter

**Decision:** Register an `EContentAdapter` on the ResourceSet that clears cache on any modification notification.

**Rationale:**
- EMF already provides notification mechanism
- Ensures cache never returns stale data
- Matches ESM pattern exactly
- Works for both programmatic modifications and XMI loading

**Trade-off:** Cache is cleared on ANY modification, even unrelated changes. This is acceptable because:
- Template generation typically doesn't modify models
- If modifications occur, cache rebuild is still faster than uncached queries over time
- 5-second expiration provides a floor for cache lifetime

### 4. Cache Layers: Type Caches + Index Caches

**Decision:** Implement two cache categories:

| Category | Purpose | Examples |
|----------|---------|----------|
| Type Caches | Store all instances of a metaclass | `getAllPageDefinitions()`, `getAllTables()` |
| Index Caches | Pre-computed relationships | `pageToRelatedPages`, `pageToApiImports` |

**Rationale:**
- Type caches replace direct `getAllContents()` calls
- Index caches eliminate repeated traversals in helper methods
- Lazy population using `computeIfAbsent` - only build what's used

### 5. Expiration: 5-Second Default (Configurable)

**Decision:** Use 5-second expiration matching ESM, configurable via system property `UiModelCacheExpiration`.

**Rationale:**
- Balances freshness vs. performance
- For generation workloads, models don't change during generation
- Consistent with existing ESM cache

**Alternatives Considered:**
- *No expiration*: Risk of stale data if model is modified
- *Shorter expiration*: Unnecessary for typical workload
- *Longer expiration*: Increases stale data risk

### 6. API Design: Static Convenience Methods

**Decision:** Provide both instance methods (on `UiModelCache`) and static convenience methods.

```java
// Instance usage
UiModelCache cache = UiModelCache.getCache(resourceSet);
EList<PageDefinition> pages = cache.getAllContentsForType(PageDefinition.class);

// Static convenience
EList<PageDefinition> pages = UiModelCache.getAllContentsForType(eObject, PageDefinition.class);
```

**Rationale:**
- Static methods allow one-line usage from existing code
- Instance methods allow advanced use cases
- Matches ESM API pattern

### 7. TDD Approach: Tests Before Implementation

**Decision:** Write test classes for each cache operation before implementing functionality.

**Test Classes:**
1. `UiModelCacheTest` - Basic cache lifecycle, expiration, invalidation
2. `UiModelCacheTypeLookupTest` - Type-based content caching
3. `UiModelCacheIndexTest` - Index-based relationship caching
4. `UiUtilsCacheIntegrationTest` - Integration with existing UiUtils

**Rationale:**
- Ensures cache behavior is correct before integration
- Documents expected behavior
- Prevents regressions
- User explicitly requested TDD approach

## Cache Structure

```
┌─────────────────────────────────────────────────────────────────┐
│                     UiModelCache                                 │
├─────────────────────────────────────────────────────────────────┤
│                                                                  │
│  Type Caches (contentCaches: Map<String, EList>)                │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │ "AllContentsForType-PageDefinition" → EList<PageDefinition>│
│  │ "AllContentsForType-Table" → EList<Table>                │
│  │ "AllContentsForType-Input" → EList<Input>                │
│  │ "AllContentsForType-ClassType" → EList<ClassType>        │
│  │ ... (30+ metaclasses)                                    │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                  │
│  Index Caches (ConcurrentHashMap)                              │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │ pageToRelatedPages: Map<PageDefinition, List<PageDefinition>>│
│  │ pageToRelatedDialogs: Map<PageDefinition, List<PageDefinition>>│
│  │ pageToApiImports: Map<PageDefinition, Set<ClassType>>    │
│  │ pageToEnums: Map<PageDefinition, List<EnumerationType>>  │
│  │ classToWritableDateAttrs: Map<ClassType, List<String>>   │
│  │ pageToRequiredBy: Map<PageDefinition, List<VisualElement>>│
│  └─────────────────────────────────────────────────────────┘   │
│                                                                  │
│  Core Methods                                                    │
│  ├─ getCache(ResourceSet) → UiModelCache                        │
│  ├─ getCache(EObject) → UiModelCache                            │
│  ├─ getAllContentsForType(Class<T>) → EList<T>                  │
│  ├─ clear()                                                      │
│  └─ (index-specific getter methods)                             │
│                                                                  │
└─────────────────────────────────────────────────────────────────┘
```

## Risks / Trade-offs

| Risk | Mitigation |
|------|------------|
| **Memory overhead** - Caching all elements consumes memory | 5-second expiration bounds memory growth; lazy population only caches what's used |
| **Stale data after model modification** | EContentAdapter clears cache on any notification; expiration provides safety net |
| **Cache thrashing** - Frequent modifications cause constant cache rebuilds | Acceptable trade-off; template generation doesn't modify models; worst case is same as uncached |
| **Test complexity** - Testing cache requires EMF ResourceSet setup | Use helper methods to create test ResourceSets; isolate cache logic from EMF complexity |
| **TDD overhead** - Writing tests first takes more time upfront | Produces better design, catches bugs earlier, documents behavior |

## Migration Plan

**Phase 1: Test Infrastructure**
1. Create `UiModelCacheTest` with ResourceSet setup helpers
2. Add test for cache creation and basic operations
3. Run tests (they will fail - TDD red phase)

**Phase 2: Core Cache Implementation**
1. Implement `UiModelCache` class with LoadingCache
2. Implement `CacheInvalidationAdapter` class
3. Implement `getCache()` static methods
4. Run tests (green phase)

**Phase 3: Type Cache Implementation**
1. Implement `getAllContentsForType()` method
2. Add tests for all major metaclasses
3. Modify `UiUtils.getAllContents()` to use cache
4. Modify `UiModelResourceSupport` to use cache

**Phase 4: Index Cache Implementation**
1. Implement index methods (page-to-related-pages, etc.)
2. Add tests for each index type
3. Integrate with template helpers (transparent)

**Phase 5: Validation**
1. Run full test suite
2. Performance benchmark before/after
3. Test with real UI models from judo-ui-react-template

**Rollback Strategy:**
- All changes are additive (no breaking changes)
- If issues occur, revert commits and existing code continues to work
- Cache can be disabled via system property `UiModelCacheExpiration=0`

## Open Questions

1. **Which index caches to implement first?** Should start with most frequently used by template helpers. Need to analyze actual template helper usage patterns.

2. **Should `UiModelResourceSupport` be modified or regenerated?** The class is generated code. Options:
   - Modify generation template to include caching (cleaner but requires understanding MWE2)
   - Manually modify generated class (hacky but faster)
   - Create wrapper/delegation layer (cleanest but more indirection)

3. **Test data size?** How large should test ResourceSets be to properly test cache performance? Small tests may not reveal concurrency issues.

4. **Should we expose cache statistics?** For debugging performance issues, exposing hit/miss rates could be valuable but adds API surface.
