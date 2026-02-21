# Template Engine & Overrides Specification

## Purpose
Defines the generator engine that produces files from UI models using Handlebars templates with Spring Expression Language (SpEL) for dynamic path computation, conditional generation, and factory-based iteration. Covers parallel processing, application-based generation, template overrides, YAML configuration, and the helper system. Built on top of `judo-generator-commons`. Implemented in `generator-engine/`.

## Source Files

- Engine: `generator-engine/src/main/java/hu/blackbelt/judo/meta/ui/generator/engine/`
  - `UiGenerator.java`, `UiGeneratorParameter.java`, `UiGeneratorTemplateMixin.java`
- Foundation: `judo-generator-commons` (external dependency)
- Tests: `generator-engine/src/test/java/`

## Requirements

### Requirement: Generation Entry Points

UiGenerator SHALL provide two entry points: `execute(UiGeneratorParameter)` returning in-memory GeneratorResult, and `generateToDirectory(UiGeneratorParameter)` writing files directly to the filesystem.

#### Scenario: Generate files in memory

**Given** a UiGeneratorParameter with a valid UiModel, template URIs, and a target directory resolver
**When** `UiGenerator.execute(parameter)` is called
**Then** a `GeneratorResult<Application>` is returned containing all generated files in memory

#### Scenario: Generate files to filesystem

**Given** a UiGeneratorParameter with the same configuration
**When** `UiGenerator.generateToDirectory(parameter)` is called
**Then** generated files are written to the directories resolved by `applicationTargetDirectoryResolver` and `targetDirectoryResolver`

---

### Requirement: Application-Based Generation

When a template's `applicationBased` field is `true`, the engine SHALL process the template once per filtered Application instance. Applications are filtered via `applicationPredicate`.

#### Scenario: Generate per-application files

**Given** a UiModel with two Applications `"AdminApp"` and `"PublicApp"`, and a template with `applicationBased: true` and `pathExpression: "'src/' + #application.name + '/index.ts'"`
**When** generation runs with default `applicationPredicate` (all pass)
**Then** two files are generated: `src/AdminApp/index.ts` and `src/PublicApp/index.ts`

#### Scenario: Filter applications with predicate

**Given** the same UiModel and template, but `applicationPredicate` is set to `app -> app.getName().equals("AdminApp")`
**When** generation runs
**Then** only `src/AdminApp/index.ts` is generated

---

### Requirement: YAML Descriptor Configuration

Templates SHALL be configured via YAML descriptors with fields: `name` (unique identifier), `templateName` (template file path), `pathExpression` (SpEL output path), `applicationBased`, `conditionExpression` (SpEL boolean skip), `factoryExpression` (SpEL collection iteration), `copy` (binary copy), `exclude` (override exclusion), `permission` (POSIX permissions), and `templateContext` (extra variables).

#### Scenario: Template with condition expression

**Given** a YAML descriptor with a template entry having `conditionExpression: "#application.pages.size() > 0"`
**When** generation processes an Application with zero pages
**Then** the template is skipped for that Application

#### Scenario: Template with factory expression

**Given** a YAML descriptor with a template entry having `factoryExpression: "#model.uiModelResourceSupport.getStreamOfUiPageDefinition().collect(T(java.util.stream.Collectors).toList())"` and `pathExpression: "'pages/' + #self.name + '.ts'"`
**When** generation runs
**Then** one file is generated per PageDefinition, with `#self` bound to each PageDefinition in turn

---

### Requirement: UI-Specific YAML Field Mapping

The `applicationBased` YAML field SHALL be mapped to the generic commons `actorTypeBased` field via `UiGeneratorTemplateMixin`.

#### Scenario: YAML mixin maps applicationBased to actorTypeBased

**Given** a YAML descriptor containing `applicationBased: true`
**When** the descriptor is deserialized
**Then** the generic `actorTypeBased` field is set to `true` via the `@JsonProperty("applicationBased")` mixin

---

### Requirement: Template Context Variables

Templates SHALL have access to context variables: `#self` (current element), `#application` (current Application), `#applications` (all filtered Applications), `#model` (UiModel), `#template` (current template config), extra context variables from `extraContextVariables`, and per-template variables from `templateContext` expressions.

#### Scenario: Access application name in Handlebars

**Given** a Handlebars template containing `{{application.name}}`
**When** the template is processed for Application `"MyApp"`
**Then** the output contains `"MyApp"`

#### Scenario: Access helper method in SpEL path expression

**Given** a template with `pathExpression: "#pathName(#application.name) + '/output.java'"` and a helper class with `public static String pathName(String name)` method
**When** the path is computed
**Then** the helper method is invoked and the result is used in the path

---

### Requirement: Parallel Template Processing

The engine SHALL process templates concurrently using `CompletableFuture`. Thread-safe result collection SHALL use `ConcurrentHashMap`. Context accessor classes SHALL use `ThreadLocal` for thread safety.

#### Scenario: Templates processed in parallel

**Given** a YAML descriptor with 10 template entries and a multi-application model
**When** generation runs
**Then** template/application combinations are processed concurrently via `CompletableFuture.supplyAsync()`
**And** all results are collected thread-safely

---

### Requirement: Helper System

Helpers SHALL be classes with static methods that become available in both Handlebars (as ValueResolvers) and SpEL (as functions). Discovery SHALL support explicit declaration and `@TemplateHelper` annotation scanning.

#### Scenario: Register and use a helper

**Given** a class annotated with `@TemplateHelper` extending `StaticMethodValueResolver` with method `public static String pathName(String fqName)`
**When** the helper is discovered via classpath scanning
**Then** `pathName` is available in Handlebars as `{{pathName application.name}}` and in SpEL as `#pathName(#application.name)`

---

### Requirement: Template Override Mechanism

Templates SHALL support file-based overrides (`.override.hbs` files that replace or decorate the original) and YAML-based overrides (matching by `name` to replace, exclude, or add templates). URI layering SHALL process later URIs as overrides of earlier ones.

#### Scenario: File-based template override

**Given** a base template `entity.hbs` and an override file `entity.override.hbs` containing `DECORATED START\n{{> entity.hbs}}\nDECORATED END`
**When** template resolution occurs
**Then** the override file is used instead of the base
**And** the override can include the original via the Handlebars partial `{{> entity.hbs}}`

#### Scenario: YAML-based template exclusion

**Given** a YAML override descriptor with `- name: testDelete` and `exclude: true`
**When** templates are resolved
**Then** the template named `testDelete` is removed from generation

#### Scenario: URI layering override

**Given** two template URIs: `mvn:base-templates:1.0` (loaded first) and `${basedir}/src/main/resources` (loaded second)
**When** both contain a template with the same path
**Then** the template from the second URI (local filesystem) overrides the first (Maven artifact)

## Cross-References

- Checksum and normalization system: see [checksum-and-sync](../checksum-and-sync/spec.md)
- Maven plugin (wraps the engine): see [maven-plugin](../maven-plugin/spec.md)
- UiModel (input to generation): see [model-api](../../runtime/model-api/spec.md)
- Application (the discriminator type): see [page-structure](../../metamodel/page-structure/spec.md)
