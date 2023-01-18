package hu.blackbelt.judo.meta.ui.generator.engine;

import com.google.common.collect.ImmutableMap;
import hu.blackbelt.epsilon.runtime.execution.api.Log;
import hu.blackbelt.judo.meta.ui.Application;
import lombok.Builder;
import lombok.NonNull;

import java.io.File;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

@Builder(builderMethodName = "uiGeneratorParameter")
public final class UiGeneratorParameter {
    UiGeneratorContext generatorContext;

    @Builder.Default
    Predicate<Application> applicationPredicate = a -> true;

    @NonNull
    Function<Application, File> applicationTargetDirectoryResolver;

    @NonNull
    Supplier<File> targetDirectoryResolver;

    Log log;

    @Builder.Default
    Supplier<Map<String, ?>> extraContextVariables = () -> ImmutableMap.of();
}
