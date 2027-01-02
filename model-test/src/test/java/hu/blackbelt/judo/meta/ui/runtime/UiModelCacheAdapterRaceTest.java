package hu.blackbelt.judo.meta.ui.runtime;

/*-
 * #%L
 * Judo :: Ui :: Model
 * %%
 * Copyright (C) 2018 - 2027 BlackBelt Technology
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

import com.google.common.cache.LoadingCache;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.PageDefinition;
import hu.blackbelt.judo.meta.ui.support.UiModelResourceSupport;
import org.eclipse.emf.common.notify.Adapter;
import org.eclipse.emf.common.notify.Notifier;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static hu.blackbelt.judo.meta.ui.util.builder.UiBuilders.newApplicationBuilder;
import static hu.blackbelt.judo.meta.ui.util.builder.UiBuilders.newPageDefinitionBuilder;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * JNG-6463: a {@link UiModelCache} that expired is created again while other threads use the UI model. The invalidation
 * adapter must stay on the model; the former remove-then-add took it off every element and walked the whole model.
 * The number of expirations can be raised with {@code -DuiModelCacheRaceRounds=...}.
 */
class UiModelCacheAdapterRaceTest {

    private static final int ROUNDS = Integer.getInteger("uiModelCacheRaceRounds", 1000);
    private static final int PAGES = 200;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final ResourceSet resourceSet = UiModelResourceSupport.createUiResourceSet();
    private final Application application = newApplicationBuilder().withName("App").build();

    UiModelCacheAdapterRaceTest() {
        Resource resource = resourceSet.createResource(URI.createURI("ui:race-test"));
        for (int i = 0; i < PAGES; i++) {
            application.getPages().add(newPageDefinitionBuilder().withName("P" + i).build());
        }
        resource.getContents().add(application);
    }

    @AfterEach
    void shutdown() {
        executor.shutdownNow();
    }

    @Test
    void expiredCacheReusesTheAdapterAndBindsItToTheNewCache() throws Exception {
        UiModelCache first = UiModelCache.getCache(resourceSet);
        Adapter adapter = cacheAdapters(application).get(0);

        expire();
        UiModelCache second = UiModelCache.getCache(resourceSet);
        assertTrue(first != second, "a new cache after the expiration");
        assertEquals(List.of(adapter), cacheAdapters(application), "adapter of the application");
        assertEquals(List.of(adapter), cacheAdapters(application.getPages().get(PAGES - 1)), "adapter of a page");

        assertEquals(PAGES, second.getAllContentsForType(PageDefinition.class).size());
        application.getPages().add(newPageDefinitionBuilder().withName("Late").build());
        assertEquals(PAGES + 1, second.getAllContentsForType(PageDefinition.class).size(), "the change cleared the new cache");
        assertSame(second, UiModelCache.getCache(resourceSet));
    }

    /** Every element has its cache adapter at any time: without it a change of the element would not be noticed. */
    @Test
    void elementsKeepTheAdapterWhileTheCacheIsCreatedAgain() throws Exception {
        UiModelCache.getCache(resourceSet);
        AtomicInteger reads = new AtomicInteger();
        int wrong = whileTheCacheExpires(() -> {
            reads.incrementAndGet();
            return cacheAdapters(application.getPages().get(PAGES - 1)).size() == 1;
        });
        assertEquals(0, wrong, "reads without exactly one adapter, of " + reads);
    }

    /** Creating the cache again must not walk the model: another thread may be changing it. */
    @Test
    void cacheIsCreatedAgainWhileAnotherThreadChangesTheModel() throws Exception {
        UiModelCache.getCache(resourceSet);
        PageDefinition page = newPageDefinitionBuilder().withName("Changing").build();
        int wrong = whileTheCacheExpires(() -> {
            application.getPages().add(0, page);
            application.getPages().remove(page);
            return cacheAdapters(page).isEmpty();
        });
        assertEquals(0, wrong, "changes with a leftover adapter");
    }

    /**
     * Creates the cache {@link #ROUNDS} times while another thread repeats {@code access}.
     *
     * @return how often the access was wrong or failed
     */
    private int whileTheCacheExpires(Access access) throws Exception {
        AtomicBoolean stop = new AtomicBoolean();
        CountDownLatch started = new CountDownLatch(1);
        Future<Integer> other = executor.submit(() -> {
            int wrong = 0;
            while (!stop.get()) {
                try {
                    wrong += access.isRight() ? 0 : 1;
                } catch (RuntimeException e) {
                    wrong++;
                }
                started.countDown();
            }
            return wrong;
        });
        assertTrue(started.await(10, TimeUnit.SECONDS));
        int failed = 0;
        for (int i = 0; i < ROUNDS; i++) {
            expire();
            try {
                UiModelCache.getCache(resourceSet);
            } catch (RuntimeException e) {
                failed++;
            }
        }
        stop.set(true);
        int wrong = other.get(10, TimeUnit.SECONDS);
        assertEquals(0, failed, "failed cache creations, of " + ROUNDS + " (and " + wrong + " wrong accesses)");
        return wrong;
    }

    @FunctionalInterface
    private interface Access {
        boolean isRight();
    }

    /** What the expiration after {@code UiModelCacheExpiration} seconds does. */
    private void expire() throws ReflectiveOperationException {
        Field provider = UiModelCache.class.getDeclaredField("cacheProvider");
        provider.setAccessible(true);
        ((LoadingCache<?, ?>) provider.get(null)).invalidate(resourceSet);
    }

    private static List<Adapter> cacheAdapters(Notifier notifier) {
        List<Adapter> result = new ArrayList<>();
        for (Adapter adapter : notifier.eAdapters()) {
            if (adapter.getClass().getName().startsWith(UiModelCache.class.getName() + "$")) {
                result.add(adapter);
            }
        }
        return result;
    }
}
