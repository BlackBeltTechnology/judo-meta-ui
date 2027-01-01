# `generator-engine/src/main/java/hu/blackbelt/judo/meta/ui/generator/engine` — UI-side binding of the shared `judo-generator-commons` template engine

| File | Purpose |
|---|---|
| `UiGenerator.java` | Runs Handlebars/SpEL templates over a UI model. Uses commons `hu.blackbelt.judo.generator.commons.BufferedSlf4jLogger` (no Epsilon dep). See change: yaml-pipeline-generators |
| `UiGeneratorParameter.java` | Parameter holder for `UiGenerator` entry points. |
| `UiGeneratorTemplateMixin.java` | Abstract Jackson mixin: maps template property `applicationBased` to `actorTypeBased` (constructor parameter and `isActorTypeBased()`). Passed as `generatorTemplateMixin` by `UiProjectGenerateMojo`. |
