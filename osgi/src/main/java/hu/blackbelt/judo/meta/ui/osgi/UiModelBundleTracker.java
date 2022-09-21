package hu.blackbelt.judo.meta.ui.osgi;

/*-
 * #%L
 * Judo :: Ui :: Model :: OSGi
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

import hu.blackbelt.judo.meta.ui.runtime.UiModel;
import hu.blackbelt.osgi.utils.osgi.api.BundleCallback;
import hu.blackbelt.osgi.utils.osgi.api.BundleTrackerManager;
import hu.blackbelt.osgi.utils.osgi.api.BundleUtil;
import lombok.extern.slf4j.Slf4j;
import org.osgi.framework.Bundle;
import org.osgi.framework.BundleContext;
import org.osgi.framework.ServiceRegistration;
import org.osgi.framework.VersionRange;
import org.osgi.service.component.ComponentContext;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Deactivate;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.Designate;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static java.util.Optional.ofNullable;

@Component(immediate = true)
@Slf4j
@Designate(ocd = UiModelBundleTracker.TrackerConfig.class)
public class UiModelBundleTracker {

    public static final String QUERY_MODELS = "Ui-Models";

    @ObjectClassDefinition(name="Ui Model Bundle Tracker")
    public @interface TrackerConfig {
        @AttributeDefinition(
                name = "Tags",
                description = "Which tags are on the loaded model when there is no one defined in bundle"
        )
        String tags() default "";
    }

    @Reference
    BundleTrackerManager bundleTrackerManager;

    Map<String, ServiceRegistration<UiModel>> uiModelRegistrations = new ConcurrentHashMap<>();

    Map<String, UiModel> uiModels = new HashMap<>();

    TrackerConfig config;

    @Activate
    public void activate(final ComponentContext componentContext, final TrackerConfig trackerConfig) {
        this.config = trackerConfig;
        bundleTrackerManager.registerBundleCallback(this.getClass().getName(),
                new UiRegisterCallback(componentContext.getBundleContext()),
                new UiUnregisterCallback(),
                new UiBundlePredicate());
    }

    @Deactivate
    public void deactivate(final ComponentContext componentContext) {
        bundleTrackerManager.unregisterBundleCallback(this.getClass().getName());
    }

    private static class UiBundlePredicate implements Predicate<Bundle> {
        @Override
        public boolean test(Bundle trackedBundle) {
            return BundleUtil.hasHeader(trackedBundle, QUERY_MODELS);
        }
    }

    private class UiRegisterCallback implements BundleCallback {

        BundleContext bundleContext;

        public UiRegisterCallback(BundleContext bundleContext) {
            this.bundleContext = bundleContext;
        }


        @Override
        public void accept(Bundle trackedBundle) {
            List<Map<String, String>> entries = BundleUtil.getHeaderEntries(trackedBundle, QUERY_MODELS);


            for (Map<String, String> params : entries) {
                String key = params.get(UiModel.NAME);
                if (uiModelRegistrations.containsKey(key)) {
                    log.error("Ui model already loaded: " + key);
                } else {
                    if (params.containsKey(UiModel.META_VERSION_RANGE)) {
                        VersionRange versionRange = new VersionRange(params.get(UiModel.META_VERSION_RANGE).replaceAll("\"", ""));
                        if (versionRange.includes(bundleContext.getBundle().getVersion())) {
                            // Unpack model
                            try {
                                        UiModel uiModel = UiModel.loadUiModel(
                                        UiModel.LoadArguments.uiLoadArgumentsBuilder()
                                                .inputStream(trackedBundle.getEntry(params.get("file")).openStream())
                                                .name(params.get(UiModel.NAME))
                                                .version(trackedBundle.getVersion().toString())
                                                .checksum(Optional.ofNullable(params.get(UiModel.CHECKSUM)).orElse("notset"))
                                                .tags(Stream.of(ofNullable(params.get(UiModel.TAGS)).orElse(config.tags()).split(",")).collect(Collectors.toSet()))
                                                .acceptedMetaVersionRange(Optional.of(versionRange.toString()).orElse("[0,99)")));

                                log.info("Registering Ui model: " + uiModel);

                                ServiceRegistration<UiModel> modelServiceRegistration = bundleContext.registerService(UiModel.class, uiModel, uiModel.toDictionary());
                                uiModels.put(key, uiModel);
                                uiModelRegistrations.put(key, modelServiceRegistration);

                            } catch (IOException | UiModel.UiValidationException e) {
                                log.error("Could not load Psm model: " + params.get(UiModel.NAME) + " from bundle: " + trackedBundle.getBundleId(), e);
                            }
                        }
                    }
                }
            }
        }

        @Override
        public Thread process(Bundle bundle) {
            return null;
        }
    }

    private class UiUnregisterCallback implements BundleCallback {

        @Override
        public void accept(Bundle trackedBundle) {
            List<Map<String, String>> entries = BundleUtil.getHeaderEntries(trackedBundle, QUERY_MODELS);
            for (Map<String, String> params : entries) {
                String key = params.get(UiModel.NAME);

                if (uiModels.containsKey(key)) {
                    ServiceRegistration<UiModel> modelServiceRegistration = uiModelRegistrations.get(key);

                    if (modelServiceRegistration != null) {
                        log.info("Unregistering Ui model: " + uiModels.get(key));
                        modelServiceRegistration.unregister();
                        uiModelRegistrations.remove(key);
                        uiModels.remove(key);
                    }
                } else {
                    log.error("Ui Model is not registered: " + key);
                }
            }
        }

        @Override
        public Thread process(Bundle bundle) {
            return null;
        }
    }

}
