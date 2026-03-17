# generator-maven-plugin Specification

## Purpose
Provides Maven plugin goals that wrap the `generator-engine` for build-time UI code generation, checksum management, and generated file cleanup, enabling seamless integration of UI model generation into Maven build lifecycles.

## Architecture
The plugin provides multiple Maven MOJOs extending `AbstractUiProjectMojo`, which handles UI model resolution from Maven artifacts (supporting `mvn:` URIs and file paths), archive extraction, and Aether-based dependency resolution.

Key classes:
- `AbstractUiProjectMojo` — base class with model loading, artifact resolution, and archive handling
- `UiProjectGenerateMojo` — `generate` goal (phase: `generate-resources`): template-based code generation
- `UiProjectCleanMojo` — `clean` goal: removes generated files tracked by checksums
- `UiProjectChecksumMojo` — `checksum` goal: recalculates file checksums
- `UiProjectResetChecksumMojo` — resets all checksums
- `UiProjectSynchronizeGitignoreMojo` — synchronizes `.gitignore` with generated file patterns

## Requirements

### Requirement: Generate Goal Execution
The `generate` goal SHALL load a UI model, scan for template helpers, and produce generated files in the target directory.

#### Scenario: Standard generation from Maven artifact
- **GIVEN** a `<configuration>` with `<ui>` pointing to a Maven artifact and `<type>` specifying a project descriptor
- **WHEN** `mvn generate-resources` executes the `generate` goal
- **THEN** the UI model is loaded, templates are processed, and files are written to `<destination>`

#### Scenario: Generation with layered template overrides
- **GIVEN** multiple `<uri>` entries in `<uris>` configuration
- **WHEN** the `generate` goal executes
- **THEN** templates are loaded in reverse URI order (last URI has highest precedence)

### Requirement: Classpath Scanning for Helpers
When `scanDependencies` is `true`, the plugin SHALL scan the classpath for classes annotated with `@TemplateHelper` and `@ContextAccessor`.

#### Scenario: Auto-discover template helpers
- **GIVEN** a dependency JAR containing classes annotated with `@TemplateHelper`
- **WHEN** the `generate` goal executes with `<scanDependencies>true</scanDependencies>`
- **THEN** the annotated classes are registered as both Handlebars and SpringEL helpers

#### Scenario: Merge explicit and scanned helpers
- **GIVEN** explicit `<helpers>` configuration and `scanDependencies = true`
- **WHEN** the `generate` goal executes
- **THEN** explicitly listed helpers are merged with classpath-scanned helpers

### Requirement: Variable Resolution with Precedence
Template variables SHALL be resolved from multiple sources in configurable precedence order.

#### Scenario: Default variable precedence
- **GIVEN** the same variable defined in both `<templateParameters>` and system properties
- **WHEN** the `generate` goal executes with default `variablePrecedence`
- **THEN** the system properties value wins (last in default precedence: `projectProperties, templateVariables, propertiesFiles, environmentVariables, systemProperties`)

#### Scenario: Custom variable precedence
- **GIVEN** `<variablePrecedence>` configured as `templateVariables, systemProperties`
- **WHEN** a variable is defined in both sources
- **THEN** the `systemProperties` value wins (last entry takes precedence)

### Requirement: Artifact Resolution
`AbstractUiProjectMojo` SHALL resolve artifacts from `mvn:` URIs using the Maven Aether repository system.

#### Scenario: Resolve model from mvn: URI
- **GIVEN** `<ui>mvn:com.example:my-model:1.0.0!model/ui.model</ui>`
- **WHEN** the Mojo executes
- **THEN** the artifact is resolved from configured repositories and the model file is extracted from the specified path within the archive

#### Scenario: Resolve model from file path
- **GIVEN** `<ui>/path/to/model.xml</ui>` (a direct file path)
- **WHEN** the Mojo executes
- **THEN** the model is loaded directly from the filesystem

### Requirement: Clean Goal
The `clean` goal SHALL remove generated files that are tracked by checksums.

#### Scenario: Remove tracked generated files
- **GIVEN** a target directory with checksum-tracked generated files
- **WHEN** `mvn clean` executes the `clean` goal
- **THEN** generated files are removed and user-modified files are preserved

### Requirement: Checksum Goal
The `checksum` goal SHALL recalculate checksums for all files in the generated directory.

#### Scenario: Recalculate after manual changes
- **GIVEN** a target directory where some generated files were manually edited
- **WHEN** `mvn generate-resources` executes the `checksum` goal
- **THEN** checksums are updated to reflect the current file contents

### Requirement: Model Name Auto-Detection
When `modelName` is not explicitly configured, the plugin SHALL extract it from the first application in the loaded UI model.

#### Scenario: Auto-detect model name
- **GIVEN** no `<modelName>` is configured and the UI model contains an application named "MyApp"
- **WHEN** the Mojo loads the model
- **THEN** `modelName` is set based on the first application's name
