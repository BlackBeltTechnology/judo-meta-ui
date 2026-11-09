package hu.blackbelt.judo.meta.ui.generator.engine;

/*-
 * #%L
 * Judo :: UI :: Model :: Generator :: Engine
 * %%
 * Copyright (C) 2018 - 2023 BlackBelt Technology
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

import com.github.jknack.handlebars.Context;
import com.github.jknack.handlebars.ValueResolver;
import com.google.common.collect.ImmutableMap;
import org.slf4j.Logger;
import hu.blackbelt.epsilon.runtime.execution.impl.BufferedSlf4jLogger;
import hu.blackbelt.judo.generator.commons.*;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.runtime.UiModel;
import hu.blackbelt.judo.meta.ui.support.UiModelResourceSupport;
import lombok.extern.slf4j.Slf4j;
import org.springframework.expression.spel.support.StandardEvaluationContext;

import java.io.*;
import java.nio.file.FileSystems;
import java.nio.file.PathMatcher;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.*;
import java.util.stream.Collectors;

import static hu.blackbelt.judo.generator.commons.ModelGenerator.callBindContextForTypeIfCan;
import static hu.blackbelt.judo.generator.commons.ModelGenerator.generateFile;

/**
 * This class loads descriptor yaml file and processing it.
 * The yaml file contains an entries describes the generation itself. On entry can
 * be used to generate several entries of files. @see {@link GeneratorTemplate}
 */
@Slf4j
public class UiGenerator {

    public static final String NAME = "name";
    public static final Boolean TEMPLATE_DEBUG = System.getProperty("templateDebug") != null;
    public static final String ADD_DEBUG_TO_TEMPLATE = "addDebugToTemplate";
    public static final String TEMPLATE = "template";

    public static final String SELF = "self";
    public static final String APPLICATIONS = "applications";
    public static final String APPLICATION = "application";
    public static final String MODEL = "model";

    private static GeneratorParameter<Application> mapUiParameters(UiGeneratorParameter parameter) {
        return GeneratorParameter.<Application>generatorParameter()
                .generatorContext(parameter.generatorContext)
                .discriminatorPredicate(parameter.applicationPredicate)
                .extraContextVariables(parameter.extraContextVariables)
                .targetDirectoryResolver(parameter.targetDirectoryResolver)
                .discriminatorTargetDirectoryResolver(parameter.applicationTargetDirectoryResolver)
                .discriminatorTargetNameResolver(a -> a.getFQName().replaceAll("[^\\.A-Za-z0-9_]", "_").toLowerCase())
                .log(parameter.log)
                .performExecutor(p -> execute(parameter))
                .validateChecksum(parameter.validateChecksum)
                .normalizerRegistry(parameter.normalizerRegistry)
                .build();
    }

    public static GeneratorResult<Application> execute(UiGeneratorParameter.UiGeneratorParameterBuilder builder) throws RuntimeException {
        return execute(builder.build());
    }

    public static GeneratorResult<Application> execute(UiGeneratorParameter parameter) throws RuntimeException {
        final AtomicBoolean loggerToBeClosed = new AtomicBoolean(false);
        Logger log = Objects.requireNonNullElseGet(parameter.log,
                                                () -> {
                                                    loggerToBeClosed.set(true);
                                                    return new BufferedSlf4jLogger(UiGenerator.log);
                                                });
        try {
            return execute(parameter.uiModel, mapUiParameters(parameter), log);
        } catch (ExecutionException | InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            if (loggerToBeClosed.get()) {
                try {
                    if (log instanceof Closeable) {
                        ((Closeable) log).close();
                    }
                } catch (Exception e) {
                    //noinspection ThrowFromFinallyBlock
                    throw new RuntimeException(e);
                }
            }
        }
    }

    private static GeneratorResult<Application> execute(UiModel uiModel, GeneratorParameter<Application> parameter, Logger log) throws InterruptedException, ExecutionException {
        // Template helpers memoize model-wide indexes per generation run (see ModelCache); the scope ends with the run.
        try (ModelCache.Handle ignored = ModelCache.open(uiModel.getResourceSet())) {
            return executeInCacheScope(uiModel, parameter, log);
        }
    }

    private static GeneratorResult<Application> executeInCacheScope(UiModel uiModel, GeneratorParameter<Application> parameter, Logger log) throws InterruptedException, ExecutionException {
        GeneratorResult<Application> result = GeneratorResult.<Application>generatorResult().build();

        UiModelResourceSupport modelResourceSupport = UiModelResourceSupport.uiModelResourceSupportBuilder()
                .resourceSet(uiModel.getResourceSet())
                .build();

        modelResourceSupport.getStreamOfUiApplication().forEach(
                app -> result.getGeneratedByDiscriminator().put(app, ConcurrentHashMap.newKeySet()));

        Set<Application> allApplications = modelResourceSupport
                .getStreamOfUiApplication()
                .collect(Collectors.toSet());

        Set<Application> applications = allApplications.stream()
                .filter(parameter.getDiscriminatorPredicate())
                .collect(Collectors.toSet());

        List<CompletableFuture<GeneratedFile>> tasks = new ArrayList<>();

        parameter.getGeneratorContext().getGeneratorModel().getTemplates().forEach(generatorTemplate -> {

            // Handlebars context builder
            // It creates parameters accessible within templates.
            // It returns the function, the context creation itself is called when template is processed.
            Function<Object, Context.Builder> defaultHandlebarsContextBuilder = o -> {
                ImmutableMap.Builder<String, Object> params = ImmutableMap.<String, Object>builder()
                    .put(ADD_DEBUG_TO_TEMPLATE, TEMPLATE_DEBUG)
                    .put(APPLICATIONS, allApplications)
                    .put(TEMPLATE, generatorTemplate)
                    .put(SELF, o)
                    .put(MODEL, uiModel);

                Map<String, ?> extraVariables = parameter.getExtraContextVariables().get();
                extraVariables.forEach((k, v) -> {
                    if (k != null && v != null) {
                        params.put(k, v);
                    }
                });

                Context.Builder contextBuilder = Context.newBuilder(params.build());
                if (parameter.getGeneratorContext().getValueResolvers().size() > 0) {
                    contextBuilder.push(parameter.getGeneratorContext().getValueResolvers().toArray(ValueResolver[]::new));
                }
                return contextBuilder;
            };

            // SpringEL Context builder
            Function<Object, StandardEvaluationContext> defaultSpringELContextProvider = o -> {
                StandardEvaluationContext templateContext = parameter.getGeneratorContext().createSpringEvaluationContext();
                templateContext.setVariable(ADD_DEBUG_TO_TEMPLATE, TEMPLATE_DEBUG);
                templateContext.setVariable(APPLICATIONS, allApplications);
                templateContext.setVariable(TEMPLATE, generatorTemplate);
                templateContext.setVariable(SELF, o);
                templateContext.setVariable(MODEL, uiModel);

                Map<String, ?> extraVariables = parameter.getExtraContextVariables().get();
                extraVariables.forEach(templateContext::setVariable);
                return templateContext;
            };

 //           StandardEvaluationContext evaluationContext = defaultSpringELContextProvider.apply(model);
            StandardEvaluationContext evaluationContext = defaultSpringELContextProvider.apply(new HashMap<>());

            final TemplateEvaulator templateEvaulator;
            try {
                templateEvaulator = generatorTemplate.getTemplateEvalulator(
                        parameter.getGeneratorContext(), evaluationContext);
            } catch (IOException e) {
                throw new RuntimeException("Could not evaluate template", e);
            }

            if (generatorTemplate.isActorTypeBased()) {
                applications.forEach(actorType -> {
                    evaluationContext.setVariable(APPLICATION, actorType);

                    Collection<?> processingList = new HashSet<>(Collections.singletonList(actorType));
                    if (templateEvaulator.getFactoryExpression() != null) {
                        processingList = templateEvaulator.getFactoryExpressionResultOrValue(generatorTemplate, actorType, Collection.class);
                    }
                    if (processingList == null) {
                        log.warn("Factory expression is defined, but returns null - " + generatorTemplate.toString());
                    } else {
                        for (Object element : processingList) {
                            tasks.add(CompletableFuture.supplyAsync(() -> {
                                StandardEvaluationContext templateContext = defaultSpringELContextProvider.apply(element);
                                templateContext.setVariable(APPLICATION, actorType);

                                Context.Builder contextBuilder = defaultHandlebarsContextBuilder.apply(element)
                                        .combine(APPLICATION, actorType);

                                callBindContextForTypeIfCan(parameter.getGeneratorContext(), StandardEvaluationContext.class, templateContext);
                                callBindContextForTypeIfCan(parameter.getGeneratorContext(), Map.class, parameter.getExtraContextVariables().get());

                                generatorTemplate.evalToContextBuilder(templateEvaulator, contextBuilder, templateContext);
                                GeneratedFile generatedFile = generateFile(parameter.getGeneratorContext(), templateContext, templateEvaulator, generatorTemplate, contextBuilder, log);
                                result.getGeneratedByDiscriminator().get(actorType).add(generatedFile);
                                return generatedFile;
                            }));
                        }
                    }
                });
            } else {
                evaluationContext.setVariable(TEMPLATE, generatorTemplate);
                Collection<?> processingList = new HashSet<>(Collections.singletonList(generatorTemplate));
                if (templateEvaulator.getTemplate() != null) {
                    processingList = new HashSet<>(Collections.singletonList(uiModel));
                }
                if (templateEvaulator.getFactoryExpression() != null) {
                    processingList = templateEvaulator.getFactoryExpressionResultOrValue(generatorTemplate, uiModel, Collection.class);
                }
                if (processingList == null) {
                    log.warn("Factory expression is defined, but returns null - " + generatorTemplate.toString());
                } else {
                    for (Object element : processingList) {
                        tasks.add(CompletableFuture.supplyAsync(() -> {

                            StandardEvaluationContext templateContext = defaultSpringELContextProvider.apply(element);
                            Context.Builder contextBuilder = defaultHandlebarsContextBuilder.apply(element);

                            callBindContextForTypeIfCan(parameter.getGeneratorContext(), StandardEvaluationContext.class, templateContext);
                            callBindContextForTypeIfCan(parameter.getGeneratorContext(), Map.class, parameter.getExtraContextVariables().get());

                            generatorTemplate.evalToContextBuilder(templateEvaulator, contextBuilder, evaluationContext);
                            GeneratedFile generatedFile = generateFile(parameter.getGeneratorContext(), templateContext, templateEvaulator, generatorTemplate, contextBuilder, log);
                            result.getGenerated().add(generatedFile);
                            return generatedFile;
                        }));
                    }
                }
            }
        });

        StreamHelper.performFutures(tasks);
        return result;
    }

    public static void generateToDirectory(UiGeneratorParameter.UiGeneratorParameterBuilder builder) throws Exception {
        generateToDirectory(builder.build());
    }

    public static void generateToDirectory(UiGeneratorParameter parameter) throws Exception {
        ModelGenerator.generateToDirectory(mapUiParameters(parameter));
    }

    public static void recalculateChecksumForDirectory(UiGeneratorParameter.UiGeneratorParameterBuilder builder) throws Exception {
        recalculateChecksumForDirectory(builder.build());
    }

    public static void resetChecksumsInDirectory(UiGeneratorParameter.UiGeneratorParameterBuilder builder) throws Exception {
        resetChecksumsInDirectory(builder.build());
    }

    public static void resetChecksumsInDirectory(UiGeneratorParameter parameter) throws Exception {

        GeneratorParameter<Application> genericParams = mapUiParameters(parameter);

        UiModelResourceSupport modelResourceSupport = UiModelResourceSupport.uiModelResourceSupportBuilder()
                .resourceSet(parameter.uiModel.getResourceSet())
                .build();

        Set<Application> applications = modelResourceSupport
                .getStreamOfUiApplication()
                .filter(genericParams.getDiscriminatorPredicate())
                .collect(Collectors.toSet());

        ModelGenerator.resetChecksumsInDirectory(genericParams, applications);
    }

    public static void cleanGeneratedFromChecksumInDirectory(UiGeneratorParameter.UiGeneratorParameterBuilder builder) throws Exception {
        cleanGeneratedFromChecksumInDirectory(builder.build());
    }

    public static void cleanGeneratedFromChecksumInDirectory(UiGeneratorParameter parameter) throws Exception {

        GeneratorParameter<Application> genericParams = mapUiParameters(parameter);

        UiModelResourceSupport modelResourceSupport = UiModelResourceSupport.uiModelResourceSupportBuilder()
                .resourceSet(parameter.uiModel.getResourceSet())
                .build();

        Set<Application> applications = modelResourceSupport
                .getStreamOfUiApplication()
                .filter(genericParams.getDiscriminatorPredicate())
                .collect(Collectors.toSet());

        ModelGenerator.cleanGeneratedFromChecksumInDirectory(genericParams, applications);
    }

    public static void synchronizeGitignoreInDirectory(UiGeneratorParameter.UiGeneratorParameterBuilder builder, Collection<String> ignoredFiles) throws Exception {
        synchronizeGitignoreInDirectory(builder.build(), ignoredFiles);
    }

    public static void synchronizeGitignoreInDirectory(UiGeneratorParameter parameter, Collection<String> ignoredFiles) throws Exception {

        GeneratorParameter<Application> genericParams = mapUiParameters(parameter);

        UiModelResourceSupport modelResourceSupport = UiModelResourceSupport.uiModelResourceSupportBuilder()
                .resourceSet(parameter.uiModel.getResourceSet())
                .build();

        Set<Application> applications = modelResourceSupport
                .getStreamOfUiApplication()
                .filter(genericParams.getDiscriminatorPredicate())
                .collect(Collectors.toSet());

        ModelGenerator.synchronizeGitignoreInDirectory(genericParams, applications, getIgnoredFileMatcher(ignoredFiles));
    }

    public static Function<String, Boolean> getIgnoredFileMatcher(Collection<String> ignoredGlobs) {
        return path -> {
            Boolean match = ignoredGlobs.stream().anyMatch((glob) -> {
                final PathMatcher pathMatcher = FileSystems.getDefault().getPathMatcher("glob:" + glob);
                return pathMatcher.matches(Paths.get(path));
            });
            return match;
        };
    }

    public static void recalculateChecksumForDirectory(UiGeneratorParameter parameter) throws Exception {

        GeneratorParameter<Application> genericParams = mapUiParameters(parameter);

        UiModelResourceSupport modelResourceSupport = UiModelResourceSupport.uiModelResourceSupportBuilder()
                .resourceSet(parameter.uiModel.getResourceSet())
                .build();

        Set<Application> applications = modelResourceSupport
                .getStreamOfUiApplication()
                .filter(genericParams.getDiscriminatorPredicate())
                .collect(Collectors.toSet());

        ModelGenerator.recalculateChecksumToDirectory(genericParams, applications);
    }


    public static String generalizeName(String str) {
        if (str == null || str.length() == 0) {
            return str;
        }
        boolean isUpperSnakeCae = !str.matches(negateRegex("([A-Z_0-9]*)"));
        if (isUpperSnakeCae) {
            return toCamelCase(Arrays.stream(str.split("_")).map(s -> capitalize(s)).collect(Collectors.joining()));
        } else if (str.matches(".*[.#@_,;:-].*")) {
            return toCamelCase(Arrays.stream(str.split("[.#@_,;:-]")).map(s -> firstToUpper(s)).collect(Collectors.joining()));
        }
        return toCamelCase(str);
    }

    public static  String negateRegex(String regex) {
        return "(?!(?:" + regex + ")$).*";
    }

    public static String toCamelCase(String str) {
        String[] words = str.split("(?=[A-Z])");
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < words.length; i++) {
            String word = words[i];
            if (i == 0) {
                word = word.isEmpty() ? word : word.toLowerCase();
            } else {
                word = word.isEmpty() ? word : capitalize(word);
            }
            builder.append(word);
        }
        return builder.toString();
    }

    public static String firstToUpper(String str) {
        if (str != null && str.length() > 1) {
            return str.substring(0, 1).toUpperCase() + str.substring(1);
        }
        return str;
    }

    private static String capitalize(String str) {
        if (str != null && str.length() > 1) {
            return str.substring(0,1).toUpperCase() + str.substring(1).toLowerCase();
        }
        return str;
    }

}
