# Spec: Cached Model Traversal

Cached queries for common traversal patterns used by template generators, providing pre-computed indexes for expensive relationship lookups.

## ADDED Requirements

### Requirement: Page-to-related-pages index
The system SHALL provide a cached index mapping each PageDefinition to its related pages (pages reachable via actions and navigation).

#### Scenario: Get related pages for a page
- **GIVEN** a PageDefinition with actions that navigate to other pages
- **WHEN** calling `cache.getRelatedPages(pageDefinition)`
- **THEN** system returns all PageDefinitions reachable via actions
- **AND** results are computed once and cached for subsequent calls

#### Scenario: Related pages includes open page actions
- **GIVEN** a PageDefinition with an Action that has `isOpenPageAction = true`
- **WHEN** calling `cache.getRelatedPages(pageDefinition)`
- **THEN** the target page of that action is included in results
- **AND** dialog pages (isOpenInDialog = true) are excluded from results

#### Scenario: Related pages includes call operation actions
- **GIVEN** a PageDefinition with a CallOperationAction that outputs to a mapped type
- **WHEN** calling `cache.getRelatedPages(pageDefinition)`
- **THEN** the target page for that operation is included in results
- **AND** only pages with isIsMapped = true are included

#### Scenario: Related pages unique and sorted
- **GIVEN** a PageDefinition with multiple actions leading to the same target page
- **WHEN** calling `cache.getRelatedPages(pageDefinition)`
- **THEN** each target page appears only once in results
- **AND** results are sorted by fully qualified name

### Requirement: Page-to-related-dialogs index
The system SHALL provide a cached index mapping each PageDefinition to its related dialog pages.

#### Scenario: Get related dialogs for a page
- **GIVEN** a PageDefinition with actions that open dialogs
- **WHEN** calling `cache.getRelatedDialogs(pageDefinition, false)`
- **THEN** system returns all dialog PageDefinitions reachable via actions
- **AND** only pages with isOpenInDialog = true are included

#### Scenario: Related dialogs can skip self
- **GIVEN** a PageDefinition with a dialog action targeting itself
- **WHEN** calling `cache.getRelatedDialogs(pageDefinition, true)` (skipSelf = true)
- **THEN** the page itself is excluded from results
- **AND** when skipSelf = false, the page is included

### Requirement: Page-to-API-imports index
The system SHALL provide a cached index mapping each PageDefinition to the set of ClassTypes needed for API imports.

#### Scenario: Get API imports for a page
- **GIVEN** a PageDefinition with tables, links, and actions
- **WHEN** calling `cache.getApiImportsForPage(pageDefinition)`
- **THEN** system returns all ClassTypes referenced by:
  - Table data elements (ClassType and RelationType targets)
  - Link data elements
  - Action target types
  - Operation input/output types
- **AND** results are deduplicated and sorted by fully qualified name

#### Scenario: API imports include relation owners
- **GIVEN** a Table with a RelationType data element
- **WHEN** calling `cache.getApiImportsForPage(pageDefinition)`
- **THEN** both the target ClassType and the owner ClassType are included
- **AND** access relations (isIsAccess = true) only include the target

### Requirement: Page-to-enumerations index
The system SHALL provide a cached index mapping each PageDefinition to EnumerationTypes used by its data elements.

#### Scenario: Get enumerations for a page
- **GIVEN** a PageDefinition with a ClassType data element
- **AND** the ClassType has attributes with EnumerationType data types
- **WHEN** calling `cache.getEnumerationsForPage(pageDefinition)`
- **THEN** system returns all EnumerationTypes used by attributes
- **AND** results are sorted by fully qualified name

#### Scenario: Enumerations for relation pages
- **GIVEN** a PageDefinition with a RelationType data element
- **AND** the target ClassType has enumeration attributes
- **WHEN** calling `cache.getEnumerationsForPage(pageDefinition)`
- **THEN** system returns EnumerationTypes from the target ClassType

### Requirement: ClassType-to-writable-attributes index
The system SHALL provide a cached index mapping each ClassType to its writable date/datetime/time attribute names.

#### Scenario: Get writable date attributes
- **GIVEN** a ClassType with multiple DateType attributes
- **AND** some attributes are read-only (isIsReadOnly = true)
- **WHEN** calling `cache.getWritableDateAttributes(classType)`
- **THEN** system returns only names of attributes that are NOT read-only
- **AND** only attributes with DateType are included

#### Scenario: Get writable datetime attributes
- **GIVEN** a ClassType with TimestampType attributes
- **WHEN** calling `cache.getWritableDateTimeAttributes(classType)`
- **THEN** system returns names of writable TimestampType attributes
- **AND** results are sorted alphabetically

#### Scenario: Get writable time attributes
- **GIVEN** a ClassType with TimeType attributes
- **WHEN** calling `cache.getWritableTimeAttributes(classType)`
- **THEN** system returns names of writable TimeType attributes
- **AND** results are sorted alphabetically

### Requirement: Page-to-required-by-widgets index
The system SHALL provide a cached index mapping each PageDefinition to VisualElements that have a `requiredBy` annotation.

#### Scenario: Get required-by widgets for a page
- **GIVEN** a PageDefinition with nested containers and inputs
- **AND** some VisualElements have `requiredBy` annotation set
- **WHEN** calling `cache.getRequiredByWidgets(pageDefinition)`
- **THEN** system recursively searches all containers
- **AND** returns only elements with non-null requiredBy
- **AND** results are sorted by fully qualified name

### Requirement: Index caches are lazy-populated
The system SHALL build index caches only when first accessed, avoiding unnecessary computation.

#### Scenario: Index not built until accessed
- **GIVEN** a newly created cache instance
- **WHEN** no index queries have been made
- **THEN** no index caches have been built
- **AND** calling a type-based query does not build indexes

#### Scenario: Index built on first access
- **GIVEN** a newly created cache instance
- **WHEN** calling `getRelatedPages(pageDefinition)` for the first time
- **THEN** system computes and caches the page-to-related-pages index
- **AND** subsequent calls use the cached index

#### Scenario: Index cleared on cache invalidation
- **GIVEN** a cache with populated index caches
- **WHEN** cache is cleared (due to model modification or explicit clear)
- **THEN** all index caches are emptied
- **AND** subsequent access rebuilds the index

### Requirement: Navigation item to page index
The system SHALL provide a cached index mapping NavigationItems to their target PageDefinitions.

#### Scenario: Get page for navigation item
- **GIVEN** a NavigationItem with a target PageDefinition
- **WHEN** calling `cache.getPageForNavigationItem(navigationItem)`
- **THEN** system returns the target PageDefinition
- **AND** result is cached for subsequent calls

#### Scenario: Navigation group has no target
- **GIVEN** a NavigationItem that is a group (target = null)
- **WHEN** calling `cache.getPageForNavigationItem(navigationItem)`
- **THEN** system returns null

### Requirement: Index caches use ConcurrentHashMap
The system SHALL use thread-safe data structures for index caches to support concurrent access.

#### Scenario: Concurrent index access
- **GIVEN** a cache with populated index caches
- **WHEN** multiple threads simultaneously access different indexes
- **THEN** all threads receive correct results
- **AND** no ConcurrentModificationException is thrown

#### Scenario: Concurrent index building
- **GIVEN** a newly created cache
- **WHEN** multiple threads simultaneously trigger index population for different indexes
- **THEN** each index is built exactly once
- **AND** all threads eventually receive correct results

### Requirement: Index caches survive type cache changes
The system SHALL maintain index caches independently from type caches.

#### Scenario: Type cache cleared does not affect indexes
- **GIVEN** a cache with both type and index caches populated
- **WHEN** only the type cache portion is cleared
- **THEN** index caches remain valid
- **AND** index lookups continue to work correctly

#### Scenario: Full cache clear affects all caches
- **GIVEN** a cache with both type and index caches populated
- **WHEN** `cache.clear()` is called
- **THEN** both type caches and index caches are cleared
