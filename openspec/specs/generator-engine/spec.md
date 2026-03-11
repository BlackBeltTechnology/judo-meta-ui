# generator-engine Specification

## Purpose
Provides the core code generation engine that transforms JUDO UI models into text-based output (source code, configuration files, project scaffolding) using Handlebars templates with SpringEL expressions, parallel execution, and checksum-based incremental generation.

## Architecture
The engine centers on `UiGenerator`, which accepts a `UiGeneratorParameter` configuration and processes templates against a `UiModel`. Generation is parallelized via `CompletableFuture` — each template/application combination runs as an independent task.

Key classes:
- `UiGenerator` — static methods for generation, checksum management, and gitignore synchronization
- `UiGeneratorParameter` — Lombok builder wrapping `UiModel`, application filter, context variables, and target directories
- `UiGeneratorTemplateMixin` — Jackson mixin mapping `applicationBased` to the `isActorTypeBased()` method

Template context variables available during generation: `applications`, `application`, `model`, `self`, `template`, plus any `extraContextVariables`.

## Requirements

### Requirement: Template-Based Code Generation
`UiGenerator.execute()` SHALL process Handlebars templates against a `UiModel` and return a `GeneratorResult<Application>` containing all generated files grouped by application.

#### Scenario: Generate for all applications
- **GIVEN** a `UiModel` with two applications and a `UiGeneratorParameter` with no application filter
- **WHEN** `UiGenerator.execute(parameter)` is called
- **THEN** templates are evaluated for both applications and the result contains generated files for each

#### Scenario: Generate for filtered applications
- **GIVEN** a `UiModel` with three applications and a `UiGeneratorParameter` with an `applicationPredicate` matching one application
- **WHEN** `UiGenerator.execute(parameter)` is called
- **THEN** only the matching application's files are generated

### Requirement: Parallel Template Execution
The generator SHALL execute template tasks in parallel using `CompletableFuture.supplyAsync()`.

#### Scenario: Multiple templates processed concurrently
- **GIVEN** a generator context with 10 template definitions
- **WHEN** generation executes
- **THEN** template tasks are submitted as CompletableFutures and executed concurrently

### Requirement: Application-Based vs Global Templates
Templates with `applicationBased = true` SHALL be executed once per application; templates with `applicationBased = false` SHALL be executed once per factory expression result.

#### Scenario: Application-based template
- **GIVEN** a template with `applicationBased: true` and a model with 3 applications
- **WHEN** generation executes
- **THEN** the template is invoked 3 times, once per application, with the `application` context variable set

#### Scenario: Factory-expression-based template
- **GIVEN** a template with `factoryExpression: "{#applications}"` and `applicationBased: false`
- **WHEN** generation executes
- **THEN** the factory expression is evaluated and the template is invoked once per result element

### Requirement: Template Context Variables
The Handlebars and SpringEL context SHALL include `applications`, `application`, `model`, `self`, `template`, and any extra context variables from the parameter.

#### Scenario: Access model in template
- **GIVEN** a Handlebars template referencing `{{model.name}}`
- **WHEN** the template is rendered
- **THEN** the UiModel's name is inserted into the output

### Requirement: Directory-Based Generation
`UiGenerator.generateToDirectory()` SHALL write generated files to the configured target directories.

#### Scenario: Write files to disk
- **GIVEN** a `UiGeneratorParameter` with `targetDirectoryResolver` pointing to an output directory
- **WHEN** `UiGenerator.generateToDirectory(parameter)` is called
- **THEN** generated files are written to the resolved directory structure

### Requirement: Checksum-Based Incremental Generation
The generator SHALL track file checksums to support incremental generation, user modification detection, and cleanup.

#### Scenario: Skip user-modified file
- **GIVEN** a previously generated file that the user has manually edited (checksum mismatch)
- **WHEN** generation runs with `validateChecksum = true`
- **THEN** the user-modified file is not overwritten

#### Scenario: Clean obsolete generated files
- **GIVEN** generated files tracked by checksums, some of which are no longer produced by templates
- **WHEN** `UiGenerator.cleanGeneratedFromChecksumInDirectory(parameter)` is called
- **THEN** obsolete generated files are removed

### Requirement: Gitignore Synchronization
`UiGenerator.synchronizeGitignoreInDirectory()` SHALL update `.gitignore` files based on a provided set of glob patterns.

#### Scenario: Match files against ignore patterns
- **GIVEN** a collection of glob patterns including `"**/pom.xml"`
- **WHEN** `UiGenerator.getIgnoredFileMatcher(patterns)` is applied to `"rest/pom.xml"`
- **THEN** the matcher returns `true`

### Requirement: Name Normalization
`UiGenerator.generalizeName()` SHALL convert various naming conventions (UPPER_SNAKE_CASE, kebab-case, etc.) to camelCase.

#### Scenario: Convert UPPER_SNAKE_CASE
- **WHEN** `generalizeName("MY_VARIABLE_NAME")` is called
- **THEN** the result is `"myVariableName"`
