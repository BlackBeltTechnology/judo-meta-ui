package hu.blackbelt.judo.meta.ui.generator.engine;

import hu.blackbelt.judo.generator.commons.GeneratedFile;
import hu.blackbelt.judo.meta.ui.Application;
import lombok.Builder;
import lombok.Getter;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Builder(builderMethodName = "uiGeneratorResult")
@Getter
public final class UiGeneratorResult {

    @Builder.Default
    Map<Application, Collection<GeneratedFile>> generatedByApplications = new ConcurrentHashMap<>();

    @Builder.Default
    Collection<GeneratedFile> generated = new CopyOnWriteArrayList<>();
}
