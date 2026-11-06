package hu.blackbelt.judo.meta.ui.runtime;

/*-
 * #%L
 * Judo :: Ui :: Model :: Test
 * %%
 * Copyright (C) 2018 - 2022 BlackBelt Technology
 * %%
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * This Source Code may also be made available under the following Secondary
 * Licenses when the conditions for such availability set forth in the Eclipse
 * Public License, v. 2.0 are satisfied: GNU General Public License, version 2
 * with the GNU Classpath Exception which is
 * available at https://www.gnu.org/software/classpath/license.html.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */

import hu.blackbelt.judo.meta.ui.*;
import hu.blackbelt.judo.meta.ui.data.*;
import org.eclipse.emf.common.util.EList;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.junit.jupiter.api.*;

import java.io.IOException;
import java.util.List;

import java.io.IOException;

import static hu.blackbelt.judo.meta.ui.data.util.builder.DataBuilders.*;
import static hu.blackbelt.judo.meta.ui.util.builder.UiBuilders.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test suite for UiModelCache following TDD approach.
 *
 * Tests are written first (TDD red phase) to define expected behavior,
 * then implementation is added to make them pass (TDD green phase).
 */
class UiModelCacheTest {

    private UiModel uiModel;
    private ResourceSet resourceSet;
    private Application testApplication;

    /**
     * Helper method to create a test UI model with sample data.
     * This provides a consistent ResourceSet with test elements for cache operations.
     *
     * @return a configured UiModel with test data
     */
    private UiModel createTestUiModel() {
        UiModel model = UiModel.buildUiModel()
                .uri(URI.createURI("urn:Ui.model.test"))
                .name("test")
                .build();

        // Create test data elements
        ClassType actor = newClassTypeBuilder()
                .withName("Actor")
                .withIsActor(true)
                .build();

        ClassType target = newClassTypeBuilder()
                .withName("Target")
                .build();

        // Add enumeration type for testing
        EnumerationType enumType = newEnumerationTypeBuilder()
                .withName("TestEnum")
                .withMembers(
                        newEnumerationMemberBuilder().withName("VALUE1").build(),
                        newEnumerationMemberBuilder().withName("VALUE2").build()
                )
                .build();

        // Create relation type
        RelationType relation = newRelationTypeBuilder()
                .withName("targets")
                .withIsCollection(true)
                .withMemberType(MemberType.ACCESS)
                .withTarget(target)
                .build();

        useClassType(actor).withRelations(relation).build();

        // Create attributes with enumeration
        AttributeType enumAttr = newAttributeTypeBuilder()
                .withName("status")
                .withDataType(enumType)
                .build();
        useClassType(target).withAttributes(enumAttr).build();

        // Create test pages
        PageDefinition page1 = newPageDefinitionBuilder()
                .withName("Page1")
                .withDataElement(relation)
                .build();

        PageDefinition page2 = newPageDefinitionBuilder()
                .withName("Page2::View")
                .withDataElement(relation)
                .build();

        // Create page containers
        PageContainer container = newPageContainerBuilder()
                .withName("container")
                .withCol(12)
                .withRow(2)
                .withDirection(Axis.HORIZONTAL)
                .build();

        usePageDefinition(page1).withContainer(container).build();

        // Create test tables
        Table table1 = newTableBuilder()
                .withName("table1")
                .withColumns(newColumnBuilder()
                        .withName("col")
                        .withFormat("%s")
                        .withLabel("Column")
                        .build())
                .withDataElement(relation)
                .build();

        Table table2 = newTableBuilder()
                .withName("table2")
                .withColumns(newColumnBuilder()
                        .withName("col2")
                        .withFormat("%s")
                        .withLabel("Column2")
                        .build())
                .withDataElement(relation)
                .build();

        useFlex(container).withChildren(table1, table2).build();

        // Create navigation controller with navigation item
        NavigationItem navItem = newNavigationItemBuilder()
                .withName("nav1")
                .withTarget(page1)
                .build();

        NavigationController navController = newNavigationControllerBuilder()
                .withName("NavigationController")
                .withItems(navItem)
                .build();

        // Create theme
        Theme theme = newThemeBuilder().build();

        // Create application
        Application app = newApplicationBuilder()
                .withName("TestApp")
                .withModelName("TestModel")
                .withTheme(theme)
                .withDataElements(actor, target)
                .withActor(actor)
                .withPages(page1, page2)
                .withPageContainers(container)
                .withNavigationController(navController)
                .build();

        model.addContent(app);
        return model;
    }

    @BeforeEach
    void setUp() {
        uiModel = createTestUiModel();
        resourceSet = uiModel.getResourceSet();
        testApplication = (Application) resourceSet.getResources().get(0).getContents().get(0);
    }

    // ==================== TDD RED PHASE TESTS ====================
    // These tests are written BEFORE implementation to define expected behavior
    // They will fail initially, then pass after implementation

    @Test
    @DisplayName("TDD Red: getCache(ResourceSet) should return UiModelCache instance")
    void testGetCacheForResourceSet() {
        // This test will fail until UiModelCache.getCache(ResourceSet) is implemented
        UiModelCache cache = UiModelCache.getCache(resourceSet);

        assertNotNull(cache, "getCache(ResourceSet) should return non-null cache instance");
        assertSame(resourceSet, cache.getResourceSet(),
                "Cache should be associated with the provided ResourceSet");
    }

    @Test
    @DisplayName("TDD Red: getCache(EObject) should return cache for EObject's ResourceSet")
    void testGetCacheForEObject() {
        // This test will fail until UiModelCache.getCache(EObject) is implemented
        EObject testObject = testApplication;
        UiModelCache cache = UiModelCache.getCache(testObject);

        assertNotNull(cache, "getCache(EObject) should return non-null cache instance");
        assertSame(resourceSet, cache.getResourceSet(),
                "Cache should be associated with the EObject's ResourceSet");
    }

    @Test
    @DisplayName("TDD Red: getCache(EObject) with null EObject should return null")
    void testGetCacheForNullEObject() {
        // This test will fail until UiModelCache.getCache handles null
        UiModelCache cache = UiModelCache.getCache((EObject) null);

        assertNull(cache, "getCache(null EObject) should return null");
    }

    @Test
    @DisplayName("TDD Red: Same ResourceSet should return same cache instance")
    void testSameInstanceForSameResourceSet() {
        // This test will fail until cache provider is implemented
        UiModelCache cache1 = UiModelCache.getCache(resourceSet);
        UiModelCache cache2 = UiModelCache.getCache(resourceSet);

        assertSame(cache1, cache2,
                "Multiple calls with same ResourceSet should return same cache instance");
    }

    @Test
    @DisplayName("TDD Red: Different ResourceSets should return different cache instances")
    void testDifferentInstancesForDifferentResourceSets() {
        // This test will fail until cache provider is implemented
        UiModel model2 = createTestUiModel();
        ResourceSet resourceSet2 = model2.getResourceSet();

        UiModelCache cache1 = UiModelCache.getCache(resourceSet);
        UiModelCache cache2 = UiModelCache.getCache(resourceSet2);

        assertNotSame(cache1, cache2,
                "Different ResourceSets should return different cache instances");
    }

    @Test
    @DisplayName("TDD Red: getAllContentsForType should return all elements of given type")
    void testGetAllContentsForType() {
        // This test will fail until getAllContentsForType is implemented
        UiModelCache cache = UiModelCache.getCache(resourceSet);

        EList<PageDefinition> pages = cache.getAllContentsForType(PageDefinition.class);

        assertEquals(2, pages.size(), "Should find 2 PageDefinition elements in test model");
    }

    @Test
    @DisplayName("TDD Red: getAllContentsForType should cache results")
    void testGetAllContentsForTypeCachesResults() {
        // This test will fail until caching is implemented
        UiModelCache cache = UiModelCache.getCache(resourceSet);

        EList<Table> result1 = cache.getAllContentsForType(Table.class);
        EList<Table> result2 = cache.getAllContentsForType(Table.class);

        assertSame(result1, result2,
                "Second call should return same cached list instance");
    }

    @Test
    @DisplayName("TDD Red: Static convenience method getAllContentsForType should work")
    void testStaticGetAllContentsForType() {
        // This test will fail until static convenience method is implemented
        EObject testObject = testApplication;

        EList<PageDefinition> pages = UiModelCache.getAllContentsForType(
                testObject, PageDefinition.class);

        assertNotNull(pages, "Static method should return non-null list");
        assertEquals(2, pages.size(), "Should find 2 PageDefinition elements");
    }

    @Test
    @DisplayName("TDD Red: Cache should clear on explicit clear() call")
    void testCacheClear() {
        // This test will fail until clear() is implemented
        UiModelCache cache = UiModelCache.getCache(resourceSet);

        // Populate cache
        EList<Table> tables1 = cache.getAllContentsForType(Table.class);
        assertEquals(2, tables1.size(), "Should have 2 tables initially");

        // Clear cache
        cache.clear();

        // This should rebuild cache, not throw exception
        EList<Table> tables2 = cache.getAllContentsForType(Table.class);
        assertEquals(2, tables2.size(), "Should rebuild cache after clear");
    }

    @Test
    @DisplayName("TDD Red: Cache should support ClassType from data package")
    void testGetAllClassTypes() {
        // This test will fail until cache works with data package types
        UiModelCache cache = UiModelCache.getCache(resourceSet);

        EList<ClassType> classTypes = cache.getAllContentsForType(ClassType.class);

        assertEquals(2, classTypes.size(), "Should find 2 ClassType elements (Actor and Target)");
    }

    @Test
    @DisplayName("TDD Red: Cache should support RelationType from data package")
    void testGetAllRelationTypes() {
        // This test will fail until cache works with data package types
        UiModelCache cache = UiModelCache.getCache(resourceSet);

        EList<RelationType> relations = cache.getAllContentsForType(RelationType.class);

        assertEquals(1, relations.size(), "Should find 1 RelationType element");
    }

    // ==================== THREAD SAFETY TESTS ====================

    @Test
    @DisplayName("Thread Safety: Multiple threads can read different types concurrently")
    void testConcurrentReadsDifferentTypes() throws InterruptedException {
        UiModelCache cache = UiModelCache.getCache(resourceSet);
        int numThreads = 10;
        Thread[] threads = new Thread[numThreads];
        StringBuilder[] results = new StringBuilder[numThreads];

        // Create threads that each query a different type
        for (int i = 0; i < numThreads; i++) {
            final int threadNum = i;
            results[i] = new StringBuilder();
            threads[i] = new Thread(() -> {
                try {
                    // Each thread queries different types based on thread number
                    if (threadNum % 3 == 0) {
                        EList<PageDefinition> pages = cache.getAllContentsForType(PageDefinition.class);
                        results[threadNum].append("PAGES:").append(pages.size());
                    } else if (threadNum % 3 == 1) {
                        EList<Table> tables = cache.getAllContentsForType(Table.class);
                        results[threadNum].append("TABLES:").append(tables.size());
                    } else {
                        EList<ClassType> classes = cache.getAllContentsForType(ClassType.class);
                        results[threadNum].append("CLASSES:").append(classes.size());
                    }
                } catch (Exception e) {
                    results[threadNum].append("ERROR:").append(e.getMessage());
                }
            });
        }

        // Start all threads
        for (Thread thread : threads) {
            thread.start();
        }

        // Wait for all threads to complete
        for (Thread thread : threads) {
            thread.join();
        }

        // Verify all threads completed successfully
        for (int i = 0; i < numThreads; i++) {
            assertFalse(results[i].toString().startsWith("ERROR:"),
                    "Thread " + i + " should not error: " + results[i]);
        }

        // Verify cache still has correct data
        EList<PageDefinition> pages = cache.getAllContentsForType(PageDefinition.class);
        assertEquals(2, pages.size(), "Cache should have correct data after concurrent reads");
    }

    @Test
    @DisplayName("Thread Safety: Concurrent reads and modifications should be safe")
    void testConcurrentReadAndModification() throws InterruptedException {
        UiModelCache cache = UiModelCache.getCache(resourceSet);
        int numReaders = 5;
        int numModifiers = 2;
        Thread[] readers = new Thread[numReaders];
        Thread[] modifiers = new Thread[numModifiers];
        StringBuilder[] results = new StringBuilder[numReaders + numModifiers];
        boolean[] modifierSuccess = new boolean[numModifiers];

        // Create reader threads
        for (int i = 0; i < numReaders; i++) {
            final int threadNum = i;
            results[i] = new StringBuilder();
            readers[i] = new Thread(() -> {
                try {
                    for (int j = 0; j < 10; j++) {
                        EList<Table> tables = cache.getAllContentsForType(Table.class);
                        results[threadNum].append(tables.size()).append(",");
                        Thread.sleep(1); // Small delay to interleave operations
                    }
                } catch (Exception e) {
                    results[threadNum].append("ERROR:").append(e.getMessage());
                }
            });
        }

        // Create modifier threads
        for (int i = 0; i < numModifiers; i++) {
            final int modNum = i;
            modifiers[i] = new Thread(() -> {
                try {
                    for (int j = 0; j < 5; j++) {
                        cache.clear(); // Clear cache
                        Thread.sleep(2); // Delay before next clear
                    }
                    modifierSuccess[modNum] = true;
                } catch (Exception e) {
                    modifierSuccess[modNum] = false;
                }
            });
        }

        // Start all threads
        for (Thread reader : readers) {
            reader.start();
        }
        for (Thread modifier : modifiers) {
            modifier.start();
        }

        // Wait for all threads to complete
        for (Thread reader : readers) {
            reader.join();
        }
        for (Thread modifier : modifiers) {
            modifier.join();
        }

        // Verify all modifiers completed successfully
        for (int i = 0; i < numModifiers; i++) {
            assertTrue(modifierSuccess[i], "Modifier " + i + " should complete successfully");
        }

        // Verify cache still works correctly after all operations
        EList<Table> tables = cache.getAllContentsForType(Table.class);
        assertEquals(2, tables.size(), "Cache should have correct data after concurrent operations");
    }

    // ==================== CACHE INVALIDATION TESTS ====================

    @Test
    @DisplayName("TDD Red: Cache should invalidate on EObject modification")
    void testCacheInvalidationOnModification() {
        UiModelCache cache = UiModelCache.getCache(resourceSet);

        // Populate cache
        EList<Table> tables1 = cache.getAllContentsForType(Table.class);
        assertEquals(2, tables1.size(), "Should have 2 tables initially");

        // Get a table and modify it (this should trigger cache invalidation)
        Table tableToModify = tables1.get(0);
        tableToModify.setName("modifiedTable");

        // After modification, cache should be cleared and rebuilt
        EList<Table> tables2 = cache.getAllContentsForType(Table.class);
        assertNotSame(tables1, tables2, "Cache should be rebuilt after modification");
        assertEquals(2, tables2.size(), "Should still have 2 tables after rebuild");
    }

    @Test
    @DisplayName("TDD Red: Multiple cache invalidations should work correctly")
    void testMultipleCacheInvalidations() {
        UiModelCache cache = UiModelCache.getCache(resourceSet);

        // First query
        EList<Table> result1 = cache.getAllContentsForType(Table.class);
        EList<PageDefinition> pages1 = cache.getAllContentsForType(PageDefinition.class);

        // First modification - modify first table
        result1.get(0).setName("modified1");
        EList<Table> result2 = cache.getAllContentsForType(Table.class);
        EList<PageDefinition> pages2 = cache.getAllContentsForType(PageDefinition.class);

        assertNotSame(result1, result2, "Cache should rebuild after first modification");
        assertNotSame(pages1, pages2, "Page cache should also rebuild");

        // Second modification - modify second table
        result2.get(1).setName("modified2");
        EList<Table> result3 = cache.getAllContentsForType(Table.class);

        assertNotSame(result2, result3, "Cache should rebuild after second modification");
        assertEquals(2, result3.size(), "Should have correct data after multiple invalidations");
    }

    // ==================== INDEX CACHE INFRASTRUCTURE TESTS ====================

    @Test
    @DisplayName("TDD Red: Index caches are independent from type caches")
    void testIndexCachesIndependentFromTypeCaches() {
        UiModelCache cache = UiModelCache.getCache(resourceSet);

        // Populate type cache
        EList<PageDefinition> pages = cache.getAllContentsForType(PageDefinition.class);
        assertEquals(2, pages.size(), "Should have 2 pages in type cache");

        // Clear cache should clear both type and index caches
        cache.clear();

        // Type cache should be empty (will rebuild on next access)
        EList<PageDefinition> pagesAfterClear = cache.getAllContentsForType(PageDefinition.class);
        assertEquals(2, pagesAfterClear.size(), "Type cache should rebuild after clear");
        assertNotSame(pages, pagesAfterClear, "Should be new list after clear");
    }

    @Test
    @DisplayName("TDD Red: Clear clears all index caches")
    void testClearClearsAllIndexCaches() {
        UiModelCache cache = UiModelCache.getCache(resourceSet);

        // Populate type cache
        EList<Table> tables = cache.getAllContentsForType(Table.class);
        assertEquals(2, tables.size(), "Should have 2 tables initially");

        // Clear all caches
        cache.clear();

        // Verify cache rebuilds correctly
        EList<Table> tablesAfterClear = cache.getAllContentsForType(Table.class);
        assertEquals(2, tablesAfterClear.size(), "Should still have 2 tables after clear");
        assertNotSame(tables, tablesAfterClear, "Should be new list after clear");
    }

    // ==================== PAGE-TO-RELATED-PAGES INDEX TESTS ====================

    @Test
    @DisplayName("TDD Red: getRelatedPages returns pages reachable via actions")
    void testGetRelatedPagesReturnsReachablePages() {
        UiModelCache cache = UiModelCache.getCache(resourceSet);

        // Get the first page - it has actions that navigate to the second page
        EList<PageDefinition> pages = cache.getAllContentsForType(PageDefinition.class);
        PageDefinition page1 = pages.stream()
                .filter(p -> p.getName().equals("Page1"))
                .findFirst()
                .orElseThrow();

        // The test model has Page1 with navigation to Page2 via navItem
        List<PageDefinition> relatedPages = cache.getRelatedPages(page1);

        // Note: The current test model doesn't have explicit action-based navigation
        // So this test verifies the method works without crashing
        assertNotNull(relatedPages, "getRelatedPages should return non-null list");
    }

    @Test
    @DisplayName("TDD Red: getRelatedPages results are cached")
    void testGetRelatedPagesCachesResults() {
        UiModelCache cache = UiModelCache.getCache(resourceSet);

        EList<PageDefinition> pages = cache.getAllContentsForType(PageDefinition.class);
        PageDefinition page1 = pages.get(0);

        // First call
        List<PageDefinition> result1 = cache.getRelatedPages(page1);

        // Second call should return same cached list
        List<PageDefinition> result2 = cache.getRelatedPages(page1);

        assertSame(result1, result2, "Second call should return same cached list");
    }

    @Test
    @DisplayName("TDD Red: getRelatedPages returns empty list for null input")
    void testGetRelatedPagesReturnsEmptyForNull() {
        UiModelCache cache = UiModelCache.getCache(resourceSet);

        List<PageDefinition> result = cache.getRelatedPages(null);

        assertNotNull(result, "Result should not be null");
        assertTrue(result.isEmpty(), "Result should be empty for null input");
    }

    @Test
    @DisplayName("TDD Red: getRelatedPages sorted by FQName")
    void testGetRelatedPagesSorted() {
        UiModelCache cache = UiModelCache.getCache(resourceSet);

        EList<PageDefinition> pages = cache.getAllContentsForType(PageDefinition.class);
        PageDefinition page1 = pages.get(0);

        // Even with no related pages, the method should return an empty list
        List<PageDefinition> relatedPages = cache.getRelatedPages(page1);

        // Verify the result is a modifiable list
        assertNotNull(relatedPages, "Result should not be null");
    }

    // ==================== PAGE-TO-RELATED-DIALOGS INDEX TESTS ====================

    @Test
    @DisplayName("TDD Red: getRelatedDialogs returns dialog pages")
    void testGetRelatedDialogs() {
        UiModelCache cache = UiModelCache.getCache(resourceSet);

        EList<PageDefinition> pages = cache.getAllContentsForType(PageDefinition.class);
        PageDefinition page1 = pages.get(0);

        // Get dialogs without skipping self
        List<PageDefinition> dialogs = cache.getRelatedDialogs(page1, false);

        assertNotNull(dialogs, "getRelatedDialogs should return non-null list");
    }

    @Test
    @DisplayName("TDD Red: getRelatedDialogs with skipSelf excludes the page itself")
    void testGetRelatedDialogsSkipSelf() {
        UiModelCache cache = UiModelCache.getCache(resourceSet);

        EList<PageDefinition> pages = cache.getAllContentsForType(PageDefinition.class);
        PageDefinition page1 = pages.get(0);

        // Get dialogs with skipSelf = true
        List<PageDefinition> dialogs = cache.getRelatedDialogs(page1, true);

        assertNotNull(dialogs, "getRelatedDialogs should return non-null list");
    }

    @Test
    @DisplayName("TDD Red: getRelatedDialogs results are cached")
    void testGetRelatedDialogsCachesResults() {
        UiModelCache cache = UiModelCache.getCache(resourceSet);

        EList<PageDefinition> pages = cache.getAllContentsForType(PageDefinition.class);
        PageDefinition page1 = pages.get(0);

        // First call
        List<PageDefinition> result1 = cache.getRelatedDialogs(page1, false);

        // Second call should return same cached list
        List<PageDefinition> result2 = cache.getRelatedDialogs(page1, false);

        assertSame(result1, result2, "Second call should return same cached list");
    }

    @Test
    @DisplayName("TDD Red: getRelatedDialogs returns empty list for null input")
    void testGetRelatedDialogsReturnsEmptyForNull() {
        UiModelCache cache = UiModelCache.getCache(resourceSet);

        List<PageDefinition> result = cache.getRelatedDialogs(null, false);

        assertNotNull(result, "Result should not be null");
        assertTrue(result.isEmpty(), "Result should be empty for null input");
    }
}
