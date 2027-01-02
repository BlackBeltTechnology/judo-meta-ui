package hu.blackbelt.judo.meta.ui.runtime;

/*-
 * #%L
 * Judo :: Ui :: Model :: Eclipse plugin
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

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import hu.blackbelt.judo.meta.ui.Action;
import hu.blackbelt.judo.meta.ui.ActionDefinition;
import hu.blackbelt.judo.meta.ui.CallOperationActionDefinition;
import hu.blackbelt.judo.meta.ui.Container;
import hu.blackbelt.judo.meta.ui.Link;
import hu.blackbelt.judo.meta.ui.NamedElement;
import hu.blackbelt.judo.meta.ui.PageDefinition;
import hu.blackbelt.judo.meta.ui.NavigationItem;
import hu.blackbelt.judo.meta.ui.Tab;
import hu.blackbelt.judo.meta.ui.TabController;
import hu.blackbelt.judo.meta.ui.Table;
import hu.blackbelt.judo.meta.ui.VisualElement;
import hu.blackbelt.judo.meta.ui.data.AccessBasedNavigation;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.meta.ui.data.DateType;
import hu.blackbelt.judo.meta.ui.data.EnumerationType;
import hu.blackbelt.judo.meta.ui.data.OperationParameterType;
import hu.blackbelt.judo.meta.ui.data.OperationType;
import hu.blackbelt.judo.meta.ui.data.RelationType;
import hu.blackbelt.judo.meta.ui.data.TimeType;
import hu.blackbelt.judo.meta.ui.data.TimestampType;
import org.eclipse.emf.common.notify.Adapter;
import org.eclipse.emf.common.notify.Notification;
import org.eclipse.emf.common.notify.Notifier;
import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.util.EContentAdapter;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

/**
 * Cache for UI model elements providing fast lookups by type.
 * <p>
 * This cache maintains per-ResourceSet indexes of model elements, allowing O(1)
 * lookups for type-based queries that would otherwise require full ResourceSet
 * traversals. The cache automatically expires after 5 seconds of no access
 * (configurable via {@code UiModelCacheExpiration} system property) and
 * automatically clears when the underlying model is modified.
 * <p>
 * Usage example:
 * <pre>{@code
 * // Instance usage
 * UiModelCache cache = UiModelCache.getCache(resourceSet);
 * EList<PageDefinition> pages = cache.getAllContentsForType(PageDefinition.class);
 *
 * // Static convenience
 * EList<PageDefinition> pages = UiModelCache.getAllContentsForType(eObject, PageDefinition.class);
 * }</pre>
 *
 * @see EsmModelCache (similar pattern in ESM model)
 */
public class UiModelCache {

    /**
     * Inner class that acts as an EMF adapter to invalidate cache on model changes.
     * <p>
     * When any EObject in the ResourceSet is modified, this adapter clears the cache
     * to ensure stale data is never returned.
     */
    private static final class CacheInvalidationAdapterForResourceSet extends EContentAdapter {

        final ResourceSet resourceSet;
        volatile UiModelCache cache;

        CacheInvalidationAdapterForResourceSet(UiModelCache cache, ResourceSet resourceSet) {
            this.resourceSet = resourceSet;
            this.cache = cache;
        }

        /**
         * Registers a cache invalidation adapter for the given ResourceSet.
         * <p>
         * There is one adapter per ResourceSet: if it already exists, it is bound to the
         * new cache. It is never removed and added again (JNG-6463): that walks the whole
         * model while other threads use it, and changes in between are not noticed.
         *
         * @param cache the cache to invalidate
         * @param resourceSet the ResourceSet to monitor for changes
         */
        static void registerCacheInvalidationAdapterForResource(UiModelCache cache, ResourceSet resourceSet) {
            synchronized (resourceSet) {
                for (Adapter adapter : resourceSet.eAdapters()) {
                    if (adapter instanceof CacheInvalidationAdapterForResourceSet existing) {
                        existing.cache = cache;
                        return;
                    }
                }
                resourceSet.eAdapters().add(new CacheInvalidationAdapterForResourceSet(cache, resourceSet));
            }
        }

        @Override
        public void notifyChanged(Notification notification) {
            super.notifyChanged(notification);

            final EObject notificationObject;

            // Only invalidate if notification is from a loaded EObject
            if (notification.getNotifier() instanceof EObject) {
                notificationObject = (EObject) notification.getNotifier();

                if (notificationObject.eResource() == null) {
                    return;
                }

                if (!notificationObject.eResource().isLoaded()) {
                    return;
                }
            } else {
                return;
            }
            cache.clear();
        }
    }

    /**
     * Cache loader that creates new UiModelCache instances for ResourceSets.
     * <p>
     * Each cache instance is registered with an invalidation adapter that
     * clears the cache when the model is modified.
     */
    private static final CacheLoader<ResourceSet, UiModelCache> cacheLoader = new CacheLoader<>() {
        @Override
        public UiModelCache load(ResourceSet resourceSet) {
            UiModelCache cache = new UiModelCache(resourceSet);
            CacheInvalidationAdapterForResourceSet.registerCacheInvalidationAdapterForResource(cache, resourceSet);
            return cache;
        }
    };

    /**
     * The main cache provider mapping ResourceSets to their cache instances.
     * <p>
     * Uses Guava LoadingCache with automatic expiration after a configured
     * period of no access (default 5 seconds).
     */
    private static final LoadingCache<ResourceSet, UiModelCache> cacheProvider = CacheBuilder.newBuilder()
            .expireAfterAccess(
                    Long.parseLong(System.getProperty("UiModelCacheExpiration", "5")),
                    TimeUnit.SECONDS
            )
            .build(cacheLoader);

    /**
     * Gets the cache for the given ResourceSet, creating it if necessary.
     *
     * @param resourceSet the ResourceSet to get cache for
     * @return the cache instance for the ResourceSet
     * @throws RuntimeException if cache creation fails
     */
    public static UiModelCache getCache(ResourceSet resourceSet) {
        try {
            return cacheProvider.get(resourceSet);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Gets the cache for an EObject's ResourceSet.
     * <p>
     * Convenience method that extracts the ResourceSet from an EObject
     * and returns the corresponding cache.
     *
     * @param eObject any EObject in the model
     * @return the cache for the EObject's ResourceSet, or null if the EObject
     *         has no ResourceSet
     */
    public static UiModelCache getCache(EObject eObject) {
        if (eObject == null || eObject.eResource() == null ||
            eObject.eResource().getResourceSet() == null) {
            return null;
        }
        return getCache(eObject.eResource().getResourceSet());
    }

    private final ResourceSet resourceSet;

    /**
     * Type-based content caches.
     * <p>
     * Keys are cache keys like "AllContentsForType-PageDefinition",
     * values are ELists of elements.
     */
    private final Map<String, EList> contentCaches = new ConcurrentHashMap<>();

    /**
     * Index caches for pre-computed relationships.
     * <p>
     * These caches store expensive relationship queries between model elements.
     * All use ConcurrentHashMap for thread safety and lazy population.
     */
    private final Map<PageDefinition, java.util.List<PageDefinition>> pageToRelatedPages = new ConcurrentHashMap<>();
    private final Map<PageDefinition, java.util.List<PageDefinition>> pageToRelatedDialogs = new ConcurrentHashMap<>();
    private final Map<PageDefinition, java.util.Set<ClassType>> pageToApiImports = new ConcurrentHashMap<>();
    private final Map<PageDefinition, java.util.List<EnumerationType>> pageToEnums = new ConcurrentHashMap<>();
    private final Map<ClassType, java.util.List<String>> classToWritableDateAttrs = new ConcurrentHashMap<>();
    private final Map<ClassType, java.util.List<String>> classToWritableDateTimeAttrs = new ConcurrentHashMap<>();
    private final Map<ClassType, java.util.List<String>> classToWritableTimeAttrs = new ConcurrentHashMap<>();
    private final Map<PageDefinition, java.util.List<VisualElement>> pageToRequiredBy = new ConcurrentHashMap<>();
    private final Map<NavigationItem, PageDefinition> navigationToPage = new ConcurrentHashMap<>();

    /**
     * Creates a new cache for the given ResourceSet.
     *
     * @param resourceSet the ResourceSet this cache is for
     */
    public UiModelCache(ResourceSet resourceSet) {
        this.resourceSet = resourceSet;
    }

    /**
     * Gets the ResourceSet this cache is associated with.
     *
     * @return the ResourceSet
     */
    public ResourceSet getResourceSet() {
        return resourceSet;
    }

    /**
     * Clears all cached data.
     * <p>
     * Both type caches and index caches are cleared. Subsequent queries
     * will rebuild the cache.
     */
    public void clear() {
        contentCaches.clear();
        pageToRelatedPages.clear();
        pageToRelatedDialogs.clear();
        pageToApiImports.clear();
        pageToEnums.clear();
        classToWritableDateAttrs.clear();
        classToWritableDateTimeAttrs.clear();
        classToWritableTimeAttrs.clear();
        pageToRequiredBy.clear();
        navigationToPage.clear();
    }

    /**
     * Gets all contents of a given type from the ResourceSet, with caching.
     * <p>
     * First call traverses the ResourceSet and caches the results.
     * Subsequent calls return the cached list.
     *
     * @param clazz the type to filter by
     * @param <T> the type parameter
     * @return list of all instances of the given type, or empty list if no ResourceSet
     */
    @SuppressWarnings("unchecked")
    public <T> EList<T> getAllContentsForType(final Class<T> clazz) {
        if (resourceSet == null) {
            return new org.eclipse.emf.common.util.BasicEList<>();
        }
        String key = "AllContentsForType-" + clazz.getName();
        if (!contentCaches.containsKey(key)) {
            final Iterable<Notifier> uiContents = resourceSet::getAllContents;
            EList<T> value = new BasicEList<>(
                    StreamSupport.stream(uiContents.spliterator(), true)
                            .filter(e -> clazz.isAssignableFrom(e.getClass()))
                            .map(e -> (T) e)
                            .collect(java.util.stream.Collectors.toList())
            );
            contentCaches.put(key, value);
        }
        return contentCaches.get(key);
    }

    /**
     * Static convenience method to get all contents of a given type using an EObject's ResourceSet.
     *
     * @param eObject any EObject in the model (used to find the ResourceSet)
     * @param clazz the type to filter by
     * @param <T> the type parameter
     * @return list of all instances of the given type
     */
    public static <T> EList<T> getAllContentsForType(final EObject eObject, final Class<T> clazz) {
        UiModelCache cache = getCache(eObject);
        if (cache == null) {
            return new org.eclipse.emf.common.util.BasicEList<>();
        }
        return cache.getAllContentsForType(clazz);
    }

    /**
     * Gets related pages for the given page definition, with caching.
     * <p>
     * Related pages are pages reachable via actions and navigation from the given page.
     * Dialog pages are excluded from results.
     *
     * @param pageDefinition the page to find related pages for
     * @return list of related PageDefinitions, sorted by FQName
     */
    public List<PageDefinition> getRelatedPages(PageDefinition pageDefinition) {
        if (pageDefinition == null) {
            return new ArrayList<>();
        }
        return pageToRelatedPages.computeIfAbsent(pageDefinition, this::computeRelatedPages);
    }

    /**
     * Gets related dialogs for the given page definition, with caching.
     * <p>
     * Related dialogs are dialog pages reachable via actions from the given page.
     *
     * @param pageDefinition the page to find related dialogs for
     * @param skipSelf if true, excludes the page itself if it's a dialog
     * @return list of dialog PageDefinitions, sorted by FQName
     */
    public List<PageDefinition> getRelatedDialogs(PageDefinition pageDefinition, boolean skipSelf) {
        if (pageDefinition == null) {
            return new ArrayList<>();
        }
        return pageToRelatedDialogs.computeIfAbsent(pageDefinition, p -> computeRelatedDialogs(p, skipSelf));
    }

    /**
     * Computes related pages for a given page definition.
     * <p>
     * This method finds all pages reachable via:
     * <ul>
     *   <li>Open page actions (excluding dialogs)</li>
     *   <li>Call operation actions with mapped output types</li>
     *   <li>Create actions targeting non-dialog pages</li>
     *   <li>Access-based navigations for operations</li>
     * </ul>
     *
     * @param pageDefinition the page to compute related pages for
     * @return list of related PageDefinitions, sorted by FQName
     */
    private List<PageDefinition> computeRelatedPages(PageDefinition pageDefinition) {
        Map<String, PageDefinition> result = new HashMap<>();

        // Open page actions (excluding dialogs)
        for (Action action : pageDefinition.getActions()) {
            if (action.getIsOpenPageAction()
                    && action.getTargetPageDefinition() != null
                    && !action.getTargetPageDefinition().isOpenInDialog()) {
                result.put(action.getTargetPageDefinition().getFQName(), action.getTargetPageDefinition());
            }
        }

        // Call operation actions with mapped output types
        for (Action action : pageDefinition.getActions()) {
            if (action.getIsCallOperationAction()) {
                ClassType outputClassType = getActionOperationOutputClassType(action);
                if (outputClassType != null
                        && outputClassType.isIsMapped()
                        && action.getTargetPageDefinition() != null
                        && !action.getTargetPageDefinition().isOpenInDialog()) {
                    result.put(action.getTargetPageDefinition().getFQName(), action.getTargetPageDefinition());
                }
            }
        }

        // Create actions targeting non-dialog pages
        for (Action action : pageDefinition.getActions()) {
            if (action.getIsCreateAction()
                    && action.getTargetPageDefinition() != null
                    && !action.getTargetPageDefinition().isOpenInDialog()) {
                result.put(action.getTargetPageDefinition().getFQName(), action.getTargetPageDefinition());
            }
        }

        // Access-based navigations for operations
        for (AccessBasedNavigation navigation : getAccessBasedNavigationsForOperations(pageDefinition)) {
            if (!navigation.getPageDefinition().isOpenInDialog()) {
                result.put(navigation.getPageDefinition().getFQName(), navigation.getPageDefinition());
            }
        }

        return result.keySet().stream()
                .sorted()
                .map(result::get)
                .collect(Collectors.toList());
    }

    /**
     * Gets the operation output ClassType for an action, if applicable.
     *
     * @param action the action to check
     * @return the output ClassType, or null if not applicable
     */
    private ClassType getActionOperationOutputClassType(Action action) {
        if (action.getActionDefinition() instanceof CallOperationActionDefinition callOpDef) {
            if (callOpDef.getOperation() != null && callOpDef.getOperation().getOutput() != null) {
                return callOpDef.getOperation().getOutput().getTarget();
            }
        }
        return null;
    }

    /**
     * Gets access-based navigations for operations defined on a page.
     *
     * @param pageDefinition the page to get navigations for
     * @return list of AccessBasedNavigation objects
     */
    private List<AccessBasedNavigation> getAccessBasedNavigationsForOperations(PageDefinition pageDefinition) {
        return pageDefinition.getActions().stream()
                .map(Action::getActionDefinition)
                .filter(ActionDefinition::getIsCallOperationAction)
                .map(ad -> (CallOperationActionDefinition) ad)
                .map(CallOperationActionDefinition::getOperation)
                .filter(op -> op != null && op.getPostCallAccessNavigation() != null)
                .map(OperationType::getPostCallAccessNavigation)
                .collect(Collectors.toList());
    }

    /**
     * Computes related dialogs for a given page definition.
     * <p>
     * This method finds all dialog pages (isOpenInDialog = true) reachable via actions.
     *
     * @param pageDefinition the page to compute related dialogs for
     * @param skipSelf if true, excludes the page itself if it's a dialog
     * @return list of dialog PageDefinitions, sorted by FQName
     */
    private List<PageDefinition> computeRelatedDialogs(PageDefinition pageDefinition, boolean skipSelf) {
        Map<String, PageDefinition> result = new HashMap<>();

        // Dialog pages reachable via actions
        for (Action action : pageDefinition.getActions()) {
            if (action.getTargetPageDefinition() != null
                    && action.getTargetPageDefinition().isOpenInDialog()
                    && (!skipSelf || !action.getTargetPageDefinition().equals(pageDefinition))) {
                result.put(action.getTargetPageDefinition().getFQName(), action.getTargetPageDefinition());
            }
        }

        // Access-based navigations that point to dialogs
        for (AccessBasedNavigation navigation : getAccessBasedNavigationsForOperations(pageDefinition)) {
            if (navigation.getPageDefinition().isOpenInDialog()
                    && (!skipSelf || !navigation.getPageDefinition().equals(pageDefinition))) {
                result.put(navigation.getPageDefinition().getFQName(), navigation.getPageDefinition());
            }
        }

        return result.keySet().stream()
                .sorted()
                .map(result::get)
                .collect(Collectors.toList());
    }

    /**
     * Gets API imports for the given page definition, with caching.
     * <p>
     * API imports are ClassTypes needed for API calls from the page.
     *
     * @param pageDefinition the page to get API imports for
     * @return set of ClassTypes, sorted by FQName
     */
    public java.util.Set<ClassType> getApiImportsForPage(PageDefinition pageDefinition) {
        if (pageDefinition == null) {
            return new java.util.HashSet<>();
        }
        return pageToApiImports.computeIfAbsent(pageDefinition, this::computeApiImportsForPage);
    }

    /**
     * Computes API imports for a given page definition.
     */
    private java.util.Set<ClassType> computeApiImportsForPage(PageDefinition pageDefinition) {
        java.util.Set<ClassType> result = new java.util.HashSet<>();

        // Page data element (RelationType or ClassType)
        if (pageDefinition.getDataElement() instanceof RelationType) {
            RelationType rt = (RelationType) pageDefinition.getDataElement();
            result.add(rt.getTarget());
            if (!rt.isIsAccess()) {
                result.add((ClassType) rt.getOwner());
            }
        }

        // Tables data elements
        if (pageDefinition.getContainer() != null) {
            for (Object tableObj : pageDefinition.getContainer().getTables()) {
                Table table = (Table) tableObj;
                if (table.getDataElement() instanceof ClassType) {
                    result.add((ClassType) table.getDataElement());
                } else if (table.getDataElement() instanceof RelationType) {
                    RelationType rt = (RelationType) table.getDataElement();
                    result.add(rt.getTarget());
                    if (!rt.isIsAccess()) {
                        result.add((ClassType) rt.getOwner());
                    }
                }
            }

            // Links data elements
            for (Object linkObj : pageDefinition.getContainer().getLinks()) {
                Link link = (Link) linkObj;
                if (link.getDataElement() instanceof RelationType) {
                    RelationType rt = (RelationType) link.getDataElement();
                    result.add(rt.getTarget());
                    if (!rt.isIsAccess()) {
                        result.add((ClassType) rt.getOwner());
                    }
                }
            }
        }

        // Action target types and operation inputs/outputs
        for (Action action : pageDefinition.getActions()) {
            if (action.getActionDefinition().getTargetType() != null) {
                result.add(action.getActionDefinition().getTargetType());
            }
            if (action.getActionDefinition() instanceof CallOperationActionDefinition) {
                CallOperationActionDefinition callOp = (CallOperationActionDefinition) action.getActionDefinition();
                if (callOp.getOperation().getOutput() != null) {
                    result.add(callOp.getOperation().getOutput().getTarget());
                }
            }
        }

        // Selector pages
        if (pageDefinition.isIsSelector()) {
            if (pageDefinition.getDataElement() instanceof OperationType) {
                OperationType op = (OperationType) pageDefinition.getDataElement();
                if (op.getInput() != null) result.add(op.getInput().getTarget());
                if (op.getOutput() != null) result.add(op.getOutput().getTarget());
            } else if (pageDefinition.getDataElement() instanceof RelationType) {
                result.add(((RelationType) pageDefinition.getDataElement()).getTarget());
            }
        }

        // Operation parameter types
        if (pageDefinition.getDataElement() instanceof OperationParameterType) {
            OperationParameterType opt = (OperationParameterType) pageDefinition.getDataElement();
            result.add(opt.getTarget());
            if (opt.eContainer() instanceof OperationType) {
                OperationType op = (OperationType) opt.eContainer();
                if (op.getOutput() != null) result.add(op.getOutput().getTarget());
            }
        }

        return result.stream()
                .sorted(Comparator.comparing(NamedElement::getFQName))
                .collect(Collectors.toCollection(java.util.LinkedHashSet::new));
    }

    /**
     * Gets enumerations for the given page definition, with caching.
     *
     * @param pageDefinition the page to get enumerations for
     * @return list of EnumerationTypes, sorted by FQName
     */
    public List<EnumerationType> getEnumerationsForPage(PageDefinition pageDefinition) {
        if (pageDefinition == null) {
            return new ArrayList<>();
        }
        return pageToEnums.computeIfAbsent(pageDefinition, this::computeEnumerationsForPage);
    }

    /**
     * Computes enumerations for a given page definition.
     */
    private List<EnumerationType> computeEnumerationsForPage(PageDefinition pageDefinition) {
        java.util.Set<EnumerationType> result = new java.util.HashSet<>();
        ClassType target = null;

        // Get target ClassType from data element
        if (pageDefinition.getDataElement() instanceof RelationType) {
            target = ((RelationType) pageDefinition.getDataElement()).getTarget();
        } else if (pageDefinition.getDataElement() instanceof OperationParameterType) {
            target = ((OperationParameterType) pageDefinition.getDataElement()).getTarget();
        } else if (pageDefinition.getDataElement() instanceof ClassType) {
            target = (ClassType) pageDefinition.getDataElement();
        }

        // Extract enumerations from attributes
        if (target != null) {
            for (hu.blackbelt.judo.meta.ui.data.AttributeType attr : target.getAttributes()) {
                if (attr.getDataType() instanceof EnumerationType) {
                    result.add((EnumerationType) attr.getDataType());
                }
            }
        }

        return result.stream()
                .sorted(Comparator.comparing(NamedElement::getFQName))
                .collect(Collectors.toList());
    }

    /**
     * Gets writable date attributes for the given class type, with caching.
     *
     * @param classType the class to get writable date attributes for
     * @return list of attribute names, sorted alphabetically
     */
    public List<String> getWritableDateAttributes(ClassType classType) {
        if (classType == null) {
            return new ArrayList<>();
        }
        return classToWritableDateAttrs.computeIfAbsent(classType, ct -> computeWritableDateAttributes(ct));
    }

    /**
     * Gets writable datetime attributes for the given class type, with caching.
     *
     * @param classType the class to get writable datetime attributes for
     * @return list of attribute names, sorted alphabetically
     */
    public List<String> getWritableDateTimeAttributes(ClassType classType) {
        if (classType == null) {
            return new ArrayList<>();
        }
        return classToWritableDateTimeAttrs.computeIfAbsent(classType, ct -> computeWritableDateTimeAttributes(ct));
    }

    /**
     * Gets writable time attributes for the given class type, with caching.
     *
     * @param classType the class to get writable time attributes for
     * @return list of attribute names, sorted alphabetically
     */
    public List<String> getWritableTimeAttributes(ClassType classType) {
        if (classType == null) {
            return new ArrayList<>();
        }
        return classToWritableTimeAttrs.computeIfAbsent(classType, ct -> computeWritableTimeAttributes(ct));
    }

    /**
     * Computes writable date attributes for a class type.
     */
    private List<String> computeWritableDateAttributes(ClassType classType) {
        return classType.getAttributes().stream()
                .filter(attr -> !attr.isIsReadOnly())
                .filter(attr -> attr.getDataType() instanceof DateType)
                .map(hu.blackbelt.judo.meta.ui.data.AttributeType::getName)
                .sorted()
                .collect(Collectors.toList());
    }

    /**
     * Computes writable datetime attributes for a class type.
     */
    private List<String> computeWritableDateTimeAttributes(ClassType classType) {
        return classType.getAttributes().stream()
                .filter(attr -> !attr.isIsReadOnly())
                .filter(attr -> attr.getDataType() instanceof TimestampType)
                .map(hu.blackbelt.judo.meta.ui.data.AttributeType::getName)
                .sorted()
                .collect(Collectors.toList());
    }

    /**
     * Computes writable time attributes for a class type.
     */
    private List<String> computeWritableTimeAttributes(ClassType classType) {
        return classType.getAttributes().stream()
                .filter(attr -> !attr.isIsReadOnly())
                .filter(attr -> attr.getDataType() instanceof TimeType)
                .map(hu.blackbelt.judo.meta.ui.data.AttributeType::getName)
                .sorted()
                .collect(Collectors.toList());
    }

    /**
     * Gets widgets that have a requiredBy annotation for the given page, with caching.
     *
     * @param pageDefinition the page to get required-by widgets for
     * @return list of VisualElements with requiredBy, sorted by FQName
     */
    public List<VisualElement> getRequiredByWidgets(PageDefinition pageDefinition) {
        if (pageDefinition == null) {
            return new ArrayList<>();
        }
        return pageToRequiredBy.computeIfAbsent(pageDefinition, this::computeRequiredByWidgets);
    }

    /**
     * Computes required-by widgets for a given page definition.
     */
    private List<VisualElement> computeRequiredByWidgets(PageDefinition pageDefinition) {
        java.util.Set<VisualElement> result = new java.util.LinkedHashSet<>();
        collectRequiredByWidgets(pageDefinition.getContainer(), result);
        return result.stream()
                .sorted(Comparator.comparing(NamedElement::getFQName))
                .collect(Collectors.toList());
    }

    /**
     * Recursively collects widgets with requiredBy annotation.
     */
    private void collectRequiredByWidgets(VisualElement element, java.util.Set<VisualElement> result) {
        if (element == null) {
            return;
        }
        if (element.getRequiredBy() != null) {
            result.add(element);
        }
        if (element instanceof Container) {
            for (VisualElement child : ((Container) element).getChildren()) {
                collectRequiredByWidgets(child, result);
            }
        } else if (element instanceof TabController) {
            for (Tab tab : ((TabController) element).getTabs()) {
                collectRequiredByWidgets(tab.getElement(), result);
            }
        }
    }

    /**
     * Gets the page for a navigation item, with caching.
     *
     * @param navigationItem the navigation item
     * @return the target PageDefinition, or null if navigation item is a group
     */
    public PageDefinition getPageForNavigationItem(NavigationItem navigationItem) {
        if (navigationItem == null) {
            return null;
        }
        return navigationToPage.computeIfAbsent(navigationItem, NavigationItem::getTarget);
    }
}
