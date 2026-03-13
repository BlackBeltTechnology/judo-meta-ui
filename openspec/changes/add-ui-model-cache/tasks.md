# Tasks: UI Model Cache Implementation

Implementation checklist following TDD approach (tests first, then implementation).

## 1. Test Infrastructure Setup

- [x] 1.1 Create `model-test/src/test/java/hu/blackbelt/judo/meta/ui/runtime/` package structure
- [x] 1.2 Create `UiModelCacheTest` class with JUnit 5 setup
- [x] 1.3 Add ResourceSet creation helper methods for tests
- [x] 1.4 Add test model loading helper (create test UI model with sample data)
- [x] 1.5 Write failing test for `getCache(ResourceSet)` - TDD red phase
- [x] 1.6 Write failing test for `getCache(EObject)` - TDD red phase
- [x] 1.7 Write failing test for cache returning same instance for same ResourceSet - TDD red phase
- [x] 1.8 Verify all tests fail (TDD red phase confirmed)

## 2. Core Cache Implementation (Make Tests Pass)

- [x] 2.1 Create `model/src/main/java/hu/blackbelt/judo/meta/ui/runtime/UiModelCache.java` class
- [x] 2.2 Add Guava LoadingCache field for `ResourceSet → UiModelCache`
- [x] 2.3 Implement `getCache(ResourceSet)` static method
- [x] 2.4 Implement `getCache(EObject)` static method with null handling
- [x] 2.5 Implement constructor that takes ResourceSet
- [x] 2.6 Configure expiration with `UiModelCacheExpiration` system property (default 5 seconds)
- [x] 2.7 Run tests - verify they pass (TDD green phase)

## 3. Cache Invalidation Implementation

- [x] 3.1 Create `CacheInvalidationAdapter` inner class in `UiModelCache` extending `EContentAdapter`
- [x] 3.2 Implement `notifyChanged(Notification)` to call `cache.clear()`
- [x] 3.3 Add adapter registration logic in cache creation
- [x] 3.4 Handle adapter replacement (remove old adapter if exists)
- [x] 3.5 Write test for cache invalidation on EObject modification
- [x] 3.6 Write test for multiple cache invalidations
- [x] 3.7 Run tests - verify invalidation works

## 4. Type-Based Content Caching

- [x] 4.1 Add `contentCaches` field: `Map<String, EList>` with ConcurrentHashMap
- [x] 4.2 Implement `getAllContentsForType(Class<T>)` instance method
- [x] 4.3 Use lazy population with `computeIfAbsent` pattern
- [x] 4.4 Implement static convenience method `getAllContentsForType(EObject, Class<T>)`
- [x] 4.5 Write test for `getAllPageDefinitions()` - 50 elements
- [x] 4.6 Write test for `getAllTables()` - 100 elements
- [x] 4.7 Write test for lazy population (no traversal until first query)
- [x] 4.8 Write test for different types cached independently
- [x] 4.9 Write test for `getAllClassTypes()` (data package)
- [x] 4.10 Write test for `getAllRelationTypes()` (data package)
- [x] 4.11 Run tests - verify type caching works

## 5. Thread Safety Implementation

- [x] 5.1 Add `@SuppressWarnings("unchecked")` for type casting
- [x] 5.2 Ensure `contentCaches` uses `ConcurrentHashMap`
- [x] 5.3 Write test for concurrent reads (multiple threads, different types)
- [x] 5.4 Write test for concurrent read and modification
- [x] 5.5 Run tests - verify thread safety

## 6. Manual Cache Clear Implementation

- [x] 6.1 Implement `clear()` method that clears all contentCaches entries
- [x] 6.2 Write test for explicit cache clear
- [x] 6.3 Write test that queries rebuild cache after clear
- [x] 6.4 Run tests - verify clear works

## 7. Index Cache Infrastructure

- [x] 7.1 Add index cache fields using ConcurrentHashMap:
  - [x] 7.1.1 `pageToRelatedPages: Map<PageDefinition, List<PageDefinition>>`
  - [x] 7.1.2 `pageToRelatedDialogs: Map<PageDefinition, List<PageDefinition>>`
  - [x] 7.1.3 `pageToApiImports: Map<PageDefinition, Set<ClassType>>`
  - [x] 7.1.4 `pageToEnums: Map<PageDefinition, List<EnumerationType>>`
  - [x] 7.1.5 `classToWritableDateAttrs: Map<ClassType, List<String>>`
  - [x] 7.1.6 `classToWritableDateTimeAttrs: Map<ClassType, List<String>>`
  - [x] 7.1.7 `classToWritableTimeAttrs: Map<ClassType, List<String>>`
  - [x] 7.1.8 `pageToRequiredBy: Map<PageDefinition, List<VisualElement>>`
  - [x] 7.1.9 `navigationToPage: Map<NavigationItem, PageDefinition>`
- [x] 7.2 Update `clear()` method to also clear all index caches
- [x] 7.3 Write test that index caches are independent from type caches
- [x] 7.4 Run tests - verify infrastructure works

## 8. Page-to-Related-Pages Index

- [x] 8.1 Implement `getRelatedPages(PageDefinition)` method
- [x] 8.2 Implement `computeRelatedPages()` with logic for:
  - [x] 8.2.1 Open page actions (excluding dialogs)
  - [x] 8.2.2 Call operation actions with mapped output types
  - [x] 8.2.3 Create actions targeting non-dialog pages
  - [x] 8.2.4 Access-based navigations for operations
- [x] 8.3 Ensure deduplication and sorting by FQName
- [x] 8.4 Write test for related pages with open page actions
- [x] 8.5 Write test for related pages with call operation actions
- [x] 8.6 Write test for unique and sorted results
- [x] 8.7 Run tests - verify index works

## 9. Page-to-Related-Dialogs Index

- [x] 9.1 Implement `getRelatedDialogs(PageDefinition, boolean skipSelf)` method
- [x] 9.2 Implement `computeRelatedDialogs()` filtering for `isOpenInDialog = true`
- [x] 9.3 Handle skipSelf parameter logic
- [x] 9.4 Write test for getting related dialogs
- [x] 9.5 Write test for skipSelf = true
- [x] 9.6 Write test for skipSelf = false
- [x] 9.7 Run tests - verify index works

## 10. Page-to-API-Imports Index

- [x] 10.1 Implement `getApiImportsForPage(PageDefinition)` method
- [x] 10.2 Implement `computeApiImportsForPage()` collecting:
  - [x] 10.2.1 Table data elements (ClassType and RelationType)
  - [x] 10.2.2 Link data elements
  - [x] 10.2.3 Action target types
  - [x] 10.2.4 Operation input/output types
  - [x] 10.2.5 Relation owner types (for non-access relations)
- [x] 10.3 Ensure deduplication and sorting
- [x] 10.4 Write test for API imports with tables and links
- [x] 10.5 Write test for API imports including relation owners
- [x] 10.6 Write test for API imports with operations
- [x] 10.7 Run tests - verify index works

## 11. Page-to-Enumerations Index

- [x] 11.1 Implement `getEnumerationsForPage(PageDefinition)` method
- [x] 11.2 Implement `computeEnumerationsForPage()` extracting:
  - [x] 11.2.1 Attributes with EnumerationType from ClassType data element
  - [x] 11.2.2 Attributes from RelationType target ClassType
- [x] 11.3 Ensure deduplication and sorting
- [x] 11.4 Write test for enumerations from ClassType
- [x] 11.5 Write test for enumerations from RelationType
- [x] 11.6 Run tests - verify index works

## 12. ClassType-to-Writable-Attributes Index

- [x] 12.1 Implement `getWritableDateAttributes(ClassType)` method
- [x] 12.2 Implement `getWritableDateTimeAttributes(ClassType)` method
- [x] 12.3 Implement `getWritableTimeAttributes(ClassType)` method
- [x] 12.4 Filter for `isIsReadOnly = false` and correct DataType
- [x] 12.5 Ensure sorting alphabetically
- [x] 12.6 Write test for writable date attributes
- [x] 12.7 Write test for writable datetime attributes
- [x] 12.8 Write test for writable time attributes
- [x] 12.9 Run tests - verify indexes work

## 13. Page-to-Required-By-Widgets Index

- [x] 13.1 Implement `getRequiredByWidgets(PageDefinition)` method
- [x] 13.2 Implement recursive container traversal logic
- [x] 13.3 Filter for elements with non-null `requiredBy` annotation
- [x] 13.4 Ensure sorting by FQName
- [x] 13.5 Write test for required-by widgets in nested containers
- [x] 13.6 Run tests - verify index works

## 14. Navigation-to-Page Index

- [x] 14.1 Implement `getPageForNavigationItem(NavigationItem)` method
- [x] 14.2 Handle null target (navigation groups)
- [x] 14.3 Write test for navigation item with target page
- [x] 14.4 Write test for navigation group (null target)
- [x] 14.5 Run tests - verify index works

## 15. Index Cache Tests

- [ ] 15.1 Write test for lazy index population (no build until accessed)
- [ ] 15.2 Write test for index built on first access
- [ ] 15.3 Write test for index cleared on cache invalidation
- [ ] 15.4 Write test for concurrent index access
- [ ] 15.5 Write test for concurrent index building
- [ ] 15.6 Run all tests - verify thread safety

## 16. UiUtils Integration

- [ ] 16.1 Read current `UiUtils.getAllContents(EObject, Class)` implementation
- [ ] 16.2 Modify `UiUtils.getAllContents()` to use `UiModelCache.getAllContentsForType()`
- [ ] 16.3 Create `UiUtilsCacheIntegrationTest` class
- [ ] 16.4 Write integration test for `UiUtils.getAllContents()` with cache
- [ ] 16.5 Write test that cached results match uncached results
- [ ] 16.6 Run integration tests - verify compatibility

## 17. UiModelResourceSupport Integration

- [ ] 17.1 Analyze current `UiModelResourceSupport` implementation
- [ ] 17.2 Decide: modify generated class OR create wrapper layer
- [ ] 17.3 If modifying generated: locate generation template and add cache support
- [ ] 17.4 If wrapper: create delegation layer that uses cache
- [ ] 17.5 Write test for `getStreamOfUiPageDefinition()` with cache
- [ ] 17.6 Write test for other `getStreamOf*()` methods
- [ ] 17.7 Run tests - verify integration works

## 18. Test Coverage Completion

- [ ] 18.1 Create `UiModelCacheTypeLookupTest` for type-based operations
- [ ] 18.2 Create `UiModelCacheIndexTest` for index-based operations
- [ ] 18.3 Add edge case tests (null parameters, empty ResourceSet, etc.)
- [ ] 18.4 Add performance tests (measure speedup with cache)
- [ ] 18.5 Run full test suite with coverage report
- [ ] 18.6 Verify coverage meets project standards

## 19. Documentation

- [ ] 19.1 Add JavaDoc to all public methods in `UiModelCache`
- [ ] 19.2 Add usage examples in JavaDoc
- [ ] 19.3 Document system property `UiModelCacheExpiration`
- [ ] 19.4 Add README or documentation file explaining cache usage
- [ ] 19.5 Document TDD approach for future contributors

## 20. Validation and Benchmarking

- [ ] 20.1 Run full Maven build: `./mvnw clean install`
- [ ] 20.2 Run all existing tests to ensure no regressions
- [ ] 20.3 Create performance benchmark comparing before/after cache
- [ ] 20.4 Test with real UI model from `judo-ui-react-template`
- [ ] 20.5 Measure template generation time improvement
- [ ] 20.6 Verify memory usage is acceptable
- [ ] 20.7 Test cache expiration timing with different `UiModelCacheExpiration` values

## 21. Code Review and Polish

- [ ] 21.1 Self-review code against design document
- [ ] 21.2 Verify all requirements from specs are implemented
- [ ] 21.3 Check for any TODO comments or incomplete implementations
- [ ] 21.4 Run static analysis tools (SpotBugs, Checkstyle if configured)
- [ ] 21.5 Final test run: all tests passing
