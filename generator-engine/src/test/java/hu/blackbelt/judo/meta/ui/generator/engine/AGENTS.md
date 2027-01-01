# `generator-engine/src/test/java/hu/blackbelt/judo/meta/ui/generator/engine` — UI engine tests

| File | Purpose |
|---|---|
| `EpsilonFreeEngineTest.java` | Asserts `UiGenerator.class` bytes reference no `hu/blackbelt/epsilon` and use commons `BufferedSlf4jLogger` (D1a, TP-36). See change: yaml-pipeline-generators |
| `EpsilonFreeManifestTest.java` | Reads `target/classes/META-INF/MANIFEST.MF`: no `hu.blackbelt.epsilon` in Import-Package, Export-Package has `hu.blackbelt.judo.meta.ui.generator.engine`. Excluded from `default-test`; runs in surefire execution `manifest-check` (verify phase). See change: yaml-pipeline-generators |
| `TestHelper.java` | `@TemplateHelper` for test templates, extends `StaticMethodValueResolver`. Static name converters: `plainName`, `cleanup`, `pathName`, `path`, `packageName`, `modelName`, `fqClass` (deprecated), `fqClassWithoutModel`. `packageName` returns null for two or fewer `::` segments. |
| `UiApplicationTest.java` | Generation test over UI application model; imports commons `BufferedSlf4jLogger`. See change: yaml-pipeline-generators |
| `UiGeneratorTest.java` | `testFileIgnore` checks `UiGenerator.getIgnoredFileMatcher`: patterns `pom.xml` and `**/pom.xml` match root and nested `pom.xml`, not `readme.txt`. |
