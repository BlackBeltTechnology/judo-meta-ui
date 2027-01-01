# AGENTS.md — `generator-maven-plugin/src/main/java/hu/blackbelt/judo/meta/ui/generator/maven/plugin`

Maven mojos of the UI generator. All goals extend `AbstractUiProjectMojo` and delegate to `UiGenerator`.

| File | Purpose |
| --- | --- |
| `AbstractUiProjectMojo.java` | Abstract base mojo. Parameters `ui`, `destination` (default `${project.basedir}/target/backend-project`), `modelName`, `applications`. `execute()` sets the context classloader, builds the parameter and calls abstract `performExecutionOnUiParameters`. Maps `URISyntaxException` and `IOException` to `MojoExecutionException`. |
| `UiProjectChecksumMojo.java` | Goal `checksum`. Calls `UiGenerator.recalculateChecksumForDirectory`. |
| `UiProjectCleanMojo.java` | Goal `clean`. Calls `UiGenerator.cleanGeneratedFromChecksumInDirectory`. |
| `UiProjectGenerateMojo.java` | Goal `generate`, default phase `GENERATE_RESOURCES`. Required `type`. Parameters `uris`, `helpers`, `scanPackages`, `scanDependencies` and `validateChecksum` (both default true), `parameterFiles` (default `generator-parameter.properties`), `variablePrecedence`. Warns when no `@TemplateHelper` class is found. |
| `UiProjectResetChecksumMojo.java` | Goal `resetChecksum`. Calls `UiGenerator.resetChecksumsInDirectory`. |
| `UiProjectSynchronizeGitignoreMojo.java` | Goal `synchronizeGitignore`. Parameter `ignoredFiles` (default empty). Calls `UiGenerator.synchronizeGitignoreInDirectory`. |
