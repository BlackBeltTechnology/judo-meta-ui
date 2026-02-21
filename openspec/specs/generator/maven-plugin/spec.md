# Maven Plugin Specification

## Purpose
Defines the Maven plugin (`judo-ui-generator-maven-plugin`) that provides 5 goals integrating the generator engine into Maven builds: generate, checksum, clean, reset-checksum, and synchronize-gitignore. Covers model resolution from Maven artifacts, template parameter resolution with configurable precedence, helper class scanning, context accessor binding, and classloader setup. Implemented in `generator-maven-plugin/`.

## Source Files

- Plugin: `generator-maven-plugin/src/main/java/hu/blackbelt/judo/meta/ui/generator/maven/plugin/`
  - `AbstractUiProjectMojo.java`, `UiProjectGenerateMojo.java`, `UiProjectChecksumMojo.java`, `UiProjectCleanMojo.java`, `UiProjectResetChecksumMojo.java`, `UiProjectSynchronizeGitignoreMojo.java`
- Tests: `generator-maven-plugin-test/`

## Requirements

### Requirement: Generate Goal

The `generate` goal (UiProjectGenerateMojo, phase GENERATE_RESOURCES, thread-safe) SHALL generate files from the UI model using Handlebars templates. It SHALL require a `type` parameter (YAML descriptor name) and support `uris`, `helpers`, `templateParameters`, `contextAccessor`, `scanDependencies`, `scanPackages`, `validateChecksum`, `parameterDirectory`, `parameterFiles`, and `variablePrecedence`.

#### Scenario: Basic generation from Maven artifact

**Given** a Maven POM with the generate goal configured with `ui` set to `mvn:my.group:my-model:1.0!model/my-ui.model` and `type` set to `my-project`
**When** Maven executes the `generate-sources` phase
**Then** the plugin resolves the UI model from the Maven artifact, loads the `my-project.yaml` descriptor, and generates files to the `destination` directory

#### Scenario: Generation with template URIs from multiple sources

**Given** a generate goal with `uris` containing `mvn:base-templates:1.0` and `${basedir}/src/main/resources`
**When** generation runs
**Then** templates from the Maven artifact are loaded first (base), then local filesystem templates override them (later URIs override earlier)

---

### Requirement: Checksum Goal

The `checksum` goal (UiProjectChecksumMojo, phase GENERATE_RESOURCES) SHALL recalculate checksums for all tracked generated files, typically run after code formatters.

#### Scenario: Recalculate checksums after formatting

**Given** generated files that were reformatted by Biome/Prettier
**When** Maven executes the checksum goal
**Then** all checksums in `.generated-files` are updated to match the formatted content

---

### Requirement: Clean Goal

The `clean` goal (UiProjectCleanMojo, phase CLEAN) SHALL remove all generated files tracked in `.generated-files` whose checksums match (safe cleanup, preserving manually modified files).

#### Scenario: Clean generated files safely

**Given** tracked generated files, some unmodified and some manually edited
**When** Maven executes the clean goal
**Then** only files with matching checksums are deleted; manually modified files are preserved

---

### Requirement: Reset Checksum Goal

The `reset-checksum` goal (UiProjectResetChecksumMojo, phase CLEAN) SHALL clear all stored checksums, forcing full regeneration on the next `generate` run.

#### Scenario: Force full regeneration

**Given** a `.generated-files` index with many entries
**When** Maven executes the reset-checksum goal
**Then** all checksum entries are cleared

---

### Requirement: Synchronize Gitignore Goal

The `synchronize-gitignore` goal (UiProjectSynchronizeGitignoreMojo, phase PROCESS_RESOURCES) SHALL update `.gitignore` with generated file entries in a managed block. It SHALL support `ignoredFiles` parameter for glob patterns of files to keep in git.

#### Scenario: Update gitignore with generated files

**Given** generated files tracked in `.generated-files`
**When** Maven executes the synchronize-gitignore goal
**Then** `.gitignore` is updated with a managed block listing all tracked files

#### Scenario: Exclude files from gitignore via ignoredFiles

**Given** an `ignoredFiles` configuration containing `pom.xml`
**When** synchronize-gitignore runs
**Then** `pom.xml` is not added to the managed block even if it's in `.generated-files`

---

### Requirement: Variable Precedence

Template parameters SHALL be resolved from 5 sources in configurable order (default: projectProperties, templateVariables, propertiesFiles, environmentVariables, systemProperties — later overrides earlier). All parameter names SHALL be normalized to camelCase.

#### Scenario: System property overrides template variable

**Given** a `templateParameters` entry `javaVersion=11` and a system property `-DjavaVersion=17`
**When** the template parameter `javaVersion` is resolved with default precedence
**Then** the resolved value is `17` (systemProperties overrides templateVariables)

#### Scenario: Name generalization to camelCase

**Given** an environment variable `JAVA_VERSION=17`
**When** template parameters are resolved
**Then** the parameter is available as `javaVersion` (JAVA_VERSION normalized to camelCase)

---

### Requirement: Helper Class Scanning

The plugin SHALL discover helper classes via explicit `<helpers>` configuration and automatic classpath scanning for `@TemplateHelper` annotations (when `scanDependencies=true`). Both sources SHALL be merged.

#### Scenario: Explicit and scanned helpers merged

**Given** a `helpers` configuration listing `my.package.ExplicitHelper` and a classpath dependency containing a class annotated with `@TemplateHelper`
**When** helper discovery runs with `scanDependencies=true`
**Then** both the explicitly listed helper and the scanned helper are available in templates

---

### Requirement: Context Accessor Binding

The plugin SHALL discover a context accessor via `@ContextAccessor` annotation (at most one) or explicit `<contextAccessor>` configuration (overrides automatic). The accessor SHALL support binding methods for Handlebars Context, SpEL StandardEvaluationContext, and Map parameters.

#### Scenario: Explicit context accessor overrides automatic

**Given** an explicit `<contextAccessor>my.package.MyAccessor</contextAccessor>` configuration and a classpath class annotated with `@ContextAccessor`
**When** context accessor discovery runs
**Then** `my.package.MyAccessor` is used (explicit overrides automatic)

---

### Requirement: Artifact Resolution

The plugin SHALL resolve UI models and template URIs from Maven artifacts via the format `mvn:<groupId>:<artifactId>[:<extension>[:<classifier>]]:<version>[!path/in/archive]`. Archive extraction SHALL support ZIP/JAR, TAR, TAR.GZ, and TAR.BZ2.

#### Scenario: Resolve model from Maven artifact with archive path

**Given** a `ui` parameter set to `mvn:hu.blackbelt:judo-ui-model:1.0!model/ui.model`
**When** the plugin resolves the model
**Then** the artifact `hu.blackbelt:judo-ui-model:1.0` is downloaded and `model/ui.model` is extracted from the archive

---

### Requirement: Classloader Setup

The plugin SHALL create a custom URLClassLoader combining project compile classpath elements, plugin dependency artifacts, and the plugin's own classloader URLs.

#### Scenario: Helpers from project dependencies accessible

**Given** a project dependency containing a `@TemplateHelper` class
**When** the plugin's classloader is set up
**Then** the helper class is loadable from the combined classloader

## Cross-References

- Template engine (what the generate goal invokes): see [template-engine](../template-engine/spec.md)
- Checksum system (what the checksum/clean goals manage): see [checksum-and-sync](../checksum-and-sync/spec.md)
- UiModel (input model): see [model-api](../../runtime/model-api/spec.md)
