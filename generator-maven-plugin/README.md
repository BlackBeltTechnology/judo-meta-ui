# JUDO UI Generator Maven Plugin

This Maven plugin executes Handlebars-based code generation from JUDO UI models. It produces text-based code, project scaffolding, and reports by combining a UI model with layered template packages and SpringEL expressions.

## Quick Start

Add the plugin to your `pom.xml`:

```xml
<plugin>
    <groupId>hu.blackbelt.judo.meta</groupId>
    <artifactId>judo-ui-generator-maven-plugin</artifactId>
    <version>${judo-meta-ui-version}</version>
    <executions>
        <execution>
            <id>generate-ui</id>
            <phase>generate-resources</phase>
            <goals>
                <goal>generate</goal>
            </goals>
            <configuration>
                <ui>mvn:com.example:my-ui-model:1.0.0!model/my-ui.model</ui>
                <type>my-project-type</type>
                <uris>
                    <uri>mvn:com.example:my-templates:1.0.0</uri>
                </uris>
                <destination>${project.basedir}/target/generated</destination>
            </configuration>
        </execution>
    </executions>
</plugin>
```

## Generation Flow

```mermaid
sequenceDiagram
    participant Maven as Maven Build
    participant Mojo as UiProjectGenerateMojo
    participant Engine as UiGenerator
    participant Templates as Handlebars Templates
    participant Disk as Output Directory

    Maven->>Mojo: execute (generate goal)
    Mojo->>Mojo: Resolve UI model from artifact
    Mojo->>Mojo: Scan classpath for @TemplateHelper classes
    Mojo->>Mojo: Load property files & build variable map
    Mojo->>Mojo: Create ModelGeneratorContext
    Mojo->>Engine: generateToDirectory(UiGeneratorParameter)
    Engine->>Engine: Filter Applications by predicate
    loop For each template definition
        loop For each Application/Element (parallel)
            Engine->>Templates: Evaluate Handlebars + SpEL
            Templates-->>Engine: Generated content
            Engine->>Disk: Write file with checksum
        end
    end
    Engine-->>Mojo: GeneratorResult
```

## Configuration Parameters

### Required

| Parameter | Description |
|-----------|-------------|
| `type` | Generator descriptor type. Determines which `<type>.yaml` project descriptor file to load. One template package can contain multiple project types. |

### Model & Output

| Parameter | Default | Description |
|-----------|---------|-------------|
| `ui` | — | UI model artifact reference. Format: `mvn:<groupId>:<artifactId>[:<extension>[:<classifier>]]:<version>[!path/in/archive]` |
| `destination` | `${project.basedir}/target/backend-project` | Output directory. When multiple applications are generated, each gets its own subdirectory by name. |
| `modelName` | auto-detected | Explicit model name. If omitted, derived from the first application in the model. |
| `applications` | all | Comma-separated fully qualified names of applications to generate. When not set, all applications in the model are generated. |

### Templates & Helpers

| Parameter | Default | Description |
|-----------|---------|-------------|
| `uris` | — | Template/helper directory URIs (file paths or Maven artifact references). Loaded in reverse order — last URI takes precedence, enabling layered template overrides. |
| `helpers` | — | Explicit list of helper class fully qualified names. Helpers can provide methods for both SpringEL and Handlebars templates. |
| `scanDependencies` | `true` | Auto-scan classpath for classes annotated with `@TemplateHelper` and `@ContextAccessor`. Scanned helpers are merged with explicitly listed ones. |
| `scanPackages` | — | Restrict classpath scanning to specific packages. |
| `contextAccessor` | — | Fully qualified name of the context accessor class (or auto-discovered via `@ContextAccessor` annotation). |

### Variables & Properties

| Parameter | Default | Description |
|-----------|---------|-------------|
| `templateParameters` | — | Key-value pairs accessible in SpringEL and Handlebars templates. |
| `parameterDirectory` | `${project.basedir}` | Directory to search for property files. |
| `parameterFiles` | `generator-parameter.properties` | Property files to load as template variables. |
| `variablePrecedence` | `projectProperties, templateVariables, propertiesFiles, environmentVariables, systemProperties` | Order in which variable sources are resolved (last wins). |
| `validateChecksum` | `true` | Enable checksum validation for incremental generation. |

## Template System

### Project Descriptor (`<type>.yaml`)

The YAML descriptor controls which templates are executed, what data they receive, and where their output goes. All expressions use SpringEL with access to the UI model and registered helpers.

```yaml
templates:
  - name: file_for_application          # Template identifier (used for overrides)
    factoryExpression: "{#applications}" # SpEL expression returning a list of root objects
    applicationBased: false             # If true, template runs once per application
    exclude: false                      # Set true in override to remove this template
    pathExpression: >                   # SpEL expression returning the output file path
      'lib/' +
      #path(#pathName(#application.name)) + '/' +
      'file_for_application.test'
    templateName: lib/file_for_application.test.hbs  # Handlebars template file
    templateContext:                     # Additional context variables for the template
      - name: applicationAsVariable
        expression: "#self"
    copy: false                         # If true, copy the template as binary (no templating)
```

### Template Overrides

Templates support a layered override system:

1. **Replace a template** — Define an entry in the override YAML with the same `name` but different `templateName` or `pathExpression`. All fields from the original are replaced.

2. **Decorate a template** — Create a file with the suffix `.override.hbs` (e.g., `applicationToOverride.override.hbs`). The original template can be included using standard Handlebars partial syntax.

3. **Exclude a template** — Set `exclude: true` on an entry with a matching `name`. Only the `name` field is needed.

Override packages are processed in reverse order: the last defined URI in `<uris>` has the highest precedence.

### Example: Override Behavior

**Base templates:**
```yaml
templates:
  - name: testOverride
    templateName: test1/applicationToOverride.hbs
    applicationBased: true
  - name: testReplace
    templateName: test1/applicationToReplace.hbs
    applicationBased: true
  - name: testDelete
    templateName: test1/applicationToDelete.hbs
    applicationBased: true
```

**Override package:**
```yaml
templates:
  - name: testReplace
    templateName: test1/applicationReplaced.hbs
    applicationBased: true
  - name: testDelete
    exclude: true
```

With override template file `test1/applicationToOverride.override.hbs`, the effective output is:

| Template | Result |
|----------|--------|
| `testOverride` | Rendered using `applicationToOverride.override.hbs` (decorated) |
| `testReplace` | Rendered using `applicationReplaced.hbs` (replaced) |
| `testDelete` | Excluded — no output generated |

### Helper Classes

Helper classes provide methods usable in both SpringEL expressions (YAML) and Handlebars templates:

- Annotate with `@hu.blackbelt.judo.generator.commons.annotations.TemplateHelper` for auto-discovery
- If a helper implements `com.github.jknack.handlebars.ValueResolver`, it is automatically registered as a Handlebars value resolver

### Context Accessor

A context accessor class (annotated with `@ContextAccessor`) can bind to the generation context. It may implement any combination of:

| Method Signature | Purpose |
|-----------------|---------|
| `public static void bindContext(Context)` | Bind Handlebars context (called just before templating) |
| `public static void bindContext(StandardEvaluationContext)` | Bind SpringEL context (called before any templating — usable in YAML and templates) |
| `public static void bindContext(Map<String, Object>)` | Bind external parameters map |

> **Tip:** Store context in `ThreadLocal` because templating runs in multiple threads.

## Ignoring Generated Files

To prevent the generator from overwriting a manually customized file, add the file path to a `.generator-ignore` file in the output directory. The file uses glob format (same syntax as `.gitignore`).

## Checksum-Based Incremental Generation

The generator tracks file checksums to support:

- **Incremental generation** — only regenerate files whose templates or model data changed
- **User modification detection** — skip files the developer has manually edited
- **Cleanup** — remove generated files that are no longer produced by templates

Control this behavior with the `validateChecksum` parameter (default: `true`).
