# Spec: UI Model Cache

Core caching infrastructure for UI model ResourceSets, providing type-based content lookups with automatic cache invalidation.

## ADDED Requirements

### Requirement: Cache instance per ResourceSet
The system SHALL maintain a separate cache instance for each EMF ResourceSet, ensuring proper isolation between different model contexts.

#### Scenario: Getting cache for ResourceSet
- **WHEN** calling `UiModelCache.getCache(ResourceSet)` with a valid ResourceSet
- **THEN** system returns a UiModelCache instance for that ResourceSet
- **AND** subsequent calls with the same ResourceSet return the same instance

#### Scenario: Getting cache for EObject
- **WHEN** calling `UiModelCache.getCache(EObject)` with an EObject that has a ResourceSet
- **THEN** system returns the cache for the EObject's ResourceSet
- **AND** if EObject has no ResourceSet, system returns null

#### Scenario: Separate caches for separate ResourceSets
- **GIVEN** two different ResourceSet instances
- **WHEN** getting cache for each ResourceSet
- **THEN** system returns two different UiModelCache instances
- **AND** modifications in one cache do not affect the other

### Requirement: Cache automatic expiration
The system SHALL automatically expire cache entries after a configurable time period to balance performance and data freshness.

#### Scenario: Default expiration time
- **GIVEN** cache is created without explicit expiration configuration
- **WHEN** 5 seconds elapse without cache access
- **THEN** cache entry expires and is eligible for garbage collection

#### Scenario: Configurable expiration time
- **GIVEN** system property `UiModelCacheExpiration` is set to `10`
- **WHEN** cache is created
- **THEN** cache entries expire after 10 seconds of no access

#### Scenario: Cache expiration on access
- **GIVEN** a cache entry exists and was accessed 3 seconds ago
- **WHEN** the entry is accessed again
- **THEN** expiration timer resets and entry remains valid for another 5 seconds

### Requirement: Automatic cache invalidation on model changes
The system SHALL automatically clear cached data when the underlying ResourceSet is modified, ensuring stale data is never returned.

#### Scenario: Invalidation on EObject modification
- **GIVEN** cache has populated content caches for a ResourceSet
- **WHEN** any EObject in that ResourceSet is modified
- **THEN** cache is completely cleared
- **AND** subsequent cache lookups rebuild the cache

#### Scenario: Invalidation adapter registration
- **WHEN** cache is created for a ResourceSet
- **THEN** system automatically registers an EContentAdapter with the ResourceSet
- **AND** the adapter listens for model modification notifications

#### Scenario: Multiple cache invalidations
- **GIVEN** cache is cleared due to model modification
- **WHEN** another model modification occurs before cache is rebuilt
- **THEN** system handles gracefully without errors

### Requirement: Type-based content caching
The system SHALL provide O(1) lookup of all elements of a given metaclass type from the ResourceSet.

#### Scenario: Get all PageDefinitions
- **GIVEN** a ResourceSet containing 50 PageDefinition elements
- **WHEN** calling `cache.getAllContentsForType(PageDefinition.class)` for the first time
- **THEN** system traverses ResourceSet and returns all 50 PageDefinition elements
- **AND** subsequent calls return the cached list without traversing

#### Scenario: Get all Tables
- **GIVEN** a ResourceSet containing 100 Table elements
- **WHEN** calling `cache.getAllContentsForType(Table.class)` for the first time
- **THEN** system traverses ResourceSet and returns all 100 Table elements
- **AND** subsequent calls return the cached list without traversing

#### Scenario: Type cache population is lazy
- **GIVEN** a newly created cache instance
- **WHEN** no type-based queries have been made
- **THEN** no ResourceSet traversal has occurred
- **AND** cache remains empty until first query

#### Scenario: Different types cached separately
- **GIVEN** a ResourceSet with PageDefinitions and Tables
- **WHEN** calling `getAllContentsForType(PageDefinition.class)`
- **AND** then calling `getAllContentsForType(Table.class)`
- **THEN** both types are cached independently
- **AND** accessing one type does not affect the cache of the other type

### Requirement: Thread-safe cache operations
The system SHALL support concurrent access to cache from multiple threads without data corruption.

#### Scenario: Concurrent reads
- **GIVEN** a cache with populated type caches
- **WHEN** multiple threads simultaneously call `getAllContentsForType()` for different types
- **THEN** all threads receive correct results
- **AND** no exceptions are thrown

#### Scenario: Concurrent read and modification
- **GIVEN** a cache with populated type caches
- **WHEN** one thread reads from cache while another thread modifies the ResourceSet
- **THEN** reader thread receives either cached data or rebuilt data (never corrupted)
- **AND** cache is eventually consistent after modification

### Requirement: Static convenience API
The system SHALL provide static convenience methods that allow accessing cache functionality without explicit cache instance management.

#### Scenario: Static method for type lookup
- **GIVEN** an EObject with a ResourceSet
- **WHEN** calling `UiModelCache.getAllContentsForType(eObject, PageDefinition.class)`
- **THEN** system returns all PageDefinition elements from the ResourceSet
- **AND** user does not need to explicitly get or manage cache instance

#### Scenario: Static method with null EObject
- **WHEN** calling `UiModelCache.getAllContentsForType(null, PageDefinition.class)`
- **THEN** system returns null
- **AND** no exception is thrown

### Requirement: Manual cache clearing
The system SHALL provide a method to manually clear the cache, allowing explicit cache control when needed.

#### Scenario: Explicit cache clear
- **GIVEN** a cache with populated type and index caches
- **WHEN** calling `cache.clear()`
- **THEN** all cached data is removed
- **AND** subsequent queries rebuild the cache

### Requirement: Cache for data package types
The system SHALL support caching of elements from the UI model's data package (ClassType, RelationType, EnumerationType, etc.).

#### Scenario: Get all ClassTypes
- **GIVEN** a ResourceSet containing ClassType elements from the data package
- **WHEN** calling `cache.getAllContentsForType(ClassType.class)`
- **THEN** system returns all ClassType elements
- **AND** results are cached for subsequent calls

#### Scenario: Get all RelationTypes
- **GIVEN** a ResourceSet containing RelationType elements
- **WHEN** calling `cache.getAllContentsForType(RelationType.class)`
- **THEN** system returns all RelationType elements
- **AND** results are cached for subsequent calls
