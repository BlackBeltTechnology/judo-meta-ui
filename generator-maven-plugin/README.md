# JUDO UI Generator Maven Plugin

This plugin manages and executes generators for JUDO UI models.

It generates text-based code/reports from a UI model with the given templates.

## Requirements

- Maven 3.9.4+ and Java 21

## Installation

Include the plugin as a dependency in your Maven project. Change `LATEST_VERSION` to the latest tagged version.

```xml
<plugin>
    <groupId>hu.blackbelt.judo.meta</groupId>
    <artifactId>judo-ui-generator-maven-plugin</artifactId>
    <version>LATEST_VERSION</version>
    ...
</plugin>
```

## Usage

Executing a template for a UI model:

```xml
<plugin>
    <groupId>hu.blackbelt.judo.meta</groupId>
    <artifactId>judo-ui-generator-maven-plugin</artifactId>
    <version>${judo-ui-archetype-version}</version>
    <executions>
        <execution>
            <id>execute-ui-test-model-from-artifact</id>
            <phase>test</phase>
            <goals>
                <goal>generate</goal>
            </goals>
            <configuration>
                <ui> <!-- 1 -->
                    mvn:hu.blackbelt.judo.tatami:judo-tatami-northwind-ui:${judo-tatami-version}!model/northwind-ui.model
                </ui>
                <uris> <!-- 2 -->
                    <uri>mvn:hu.blackbelt.judo.meta:judo-ui-example-project-template:${judo-ui-example-project-template-version}</uri>
                    <uri>${basedir}/src/main/resources</uri>
                </uris>
                <helpers> <!-- 3 -->
                    <helper>hu.blackbelt.judo.ui.example.project.project.UiProjectHelper</helper>
                </helpers>
                <type>example-project</type> <!-- 4 -->
                <destination>${basedir}/target/test-classes/ui/artifact</destination> <!-- 5 -->
                <templateParameters> <!-- 6 -->
                    <judoPlatformVersion>${judo-platform-version}</judoPlatformVersion>
                </templateParameters>
                <contextAccessor>hu.blackbelt.judo.ui.example.project.template.ApplicationTypeValueResolver</contextAccessor> <!-- 7 -->
                <scanDependencies>true</scanDependencies> <!-- 8 -->
                <applications></applications> <!-- 9 -->
            </configuration>
        </execution>
    </executions>

    <!--  these dependencies are just example models for testing. -->
    <dependencies>
        <dependency>
            <groupId>hu.blackbelt.judo.meta</groupId>
            <artifactId>hu.blackbelt.judo.meta.ui.model.northwind</artifactId>
            <version>${judo-meta-ui-version}</version>
        </dependency>

        <dependency>
            <groupId>hu.blackbelt.judo.meta</groupId>
            <artifactId>hu.blackbelt.judo.ui.example.project.template</artifactId>
            <version>${judo-ui-example-project-template-version}</version>
        </dependency>
    </dependencies>
</plugin>
```

### Configuration Parameters

In URI-type parameters, the format can be file or mvn with the following coordinate:
`mvn:<groupId>:<artifactId>[:<extension>[:<classifier>]]:<version>[!path/in/archive]`

1. **`<ui>`** - UI model URI. (Optional)

2. **`<uris>`** - Template URIs. Templates are loaded from these URIs. The order is reversed: first tries to load from the last URI, then steps back to previous ones. This creates a layered loader where templates can be extended and overridden with other template packages.

3. **`<helpers>`** - Helper classes containing methods usable in SpringEL (project YAML definition expressions) and Handlebars templates. Helper classes can be loaded from the plugin's classloaders, so the helper class can be present in the plugin's or project's dependencies. When a helper implements the `com.github.jknack.handlebars.ValueResolver` interface, it is automatically registered as a Handlebars value resolver. When `scanDependencies` is `true`, scanned helpers and explicitly given ones are merged.

4. **`<type>`** - Project type. Used to resolve the project descriptor YAML files. The YAML file name is `<project type>.yaml`. One template can contain several project type descriptions, so the same templates can be used for multiple project skeleton types.

5. **`<destination>`** - Destination path where the transformation output is generated. When no application or more than one application is defined, each application gets a different folder by name. Default: `${project.basedir}/target/classes/model`.

6. **`<templateParameters>`** - Template parameters. Defined parameters can be accessed in SpringEL and Handlebars templates with the same name.

7. **`<contextAccessor>`** - Used to store Handlebars/SpringEL/Parameters context accessible by type resolvers. When `scanDependencies` is `true`, classes annotated with `@hu.blackbelt.judo.generator.commons.annotations.ContextAccessor` are set as accessor. If multiple instances are present, an error is thrown.

   It can implement any of the following methods:
   - `public static void bindContext(com.github.jknack.handlebars.Context)` - Register Handlebars context. Called immediately before templating, so not recommended for calculating factory or path values.
   - `public static void bindContext(org.springframework.expression.spel.support.StandardEvaluationContext context)` - Registers Spring EL context. Called before any templating, usable in YAML and template context.
   - `public static void bindContext(java.util.Map<String, Object> parameters)` - Registers given external parameters. Called before any templating, usable in YAML and template context.

8. **`<scanDependencies>`** - Scans classpath for classes annotated with `@TemplateHelper` and `@ContextAccessor`.

9. **`<applications>`** - Applications used for generation. When not set, all applications are generated. Use comma-separated fully qualified names of application classes.

> **Recommendation:** Store context in `ThreadLocal`, because templating runs in multiple threads.

### Additional Configuration Parameters

10. **`<validateChecksum>`** - When `true` (default), the generator validates that existing generated files haven't been manually modified before overwriting them. Uses MD5 checksums tracked in `.generated-files`. Set to `false` to skip checksum validation.

11. **`<scanPackages>`** - Packages to scan for template helpers and context accessors (used in conjunction with `scanDependencies`).

## Generation

For code generation, Handlebars templates are used. The `<project type>.yaml` file describes what template is used and controls which parameters are passed. The UI model controls HOW the templates are used.

## Override Templates in Generation

Template overrides can contain a `<project type>.yaml` which can be empty - in that case, only existing templates can be overridden. The contents of project files can be used to override existing template definitions or add new templates. Override preferences are processed in reverse order, so the last defined override is strongest.

All templates can be decorated by suffixing the original file name with `.override.hbs`. When defined, the original can be included with the standard fragment syntax of Handlebars.

Another way to override is to redefine the template for the given template name.

## `<project type>.yaml` File

This file controls the generation process using the UI model and given helpers.

For expression processing, SpringEL expression language is used. Helpers are bound as both Handlebars and SpringEL helpers.

```yaml
- name: file_for_application                    # 1
  factoryExpression: "{#applications}"           # 2
  applicationBased: false                        # 3
  exclude: false                                 # 4
  pathExpression: >                              # 5
    'lib/' +
    #path(#pathName(#application.name)) + '/' +
    'file_for_application.test'
  templateName: lib/file_for_application.test.hbs  # 6
  templateContext:                                # 7
    - name: applicationAsVariable
      expression: "#self"
  copy: false                                    # 8
```

1. **`name`** - Name of the template. Can be used to redefine a template in a later override.
2. **`factoryExpression`** - Creates files. Returns a list of objects used as root context for the Handlebars template (`templateName`).
3. **`applicationBased`** - When true, the template is called for all application types and the `application` variable is defined.
4. **`exclude`** - Used in an override to exclude the template from generation. Only `name` is effective with this parameter.
5. **`pathExpression`** - Returns the path where the generated file is placed.
6. **`templateName`** - Template used for generation. Mutually exclusive with `template`.
7. **`templateContext`** - Puts expression results into template variables.
8. **`copy`** - Copies a binary file. The template file is used as binary (no templating). `factoryExpression` and `pathExpression` are still used.
9. **`conditionExpression`** - A SpringEL expression that returns a boolean. When specified, the template is only generated if the expression evaluates to `true`. Evaluated in the same context as `pathExpression` and `factoryExpression`.
10. **`template`** - Inline template content as a string. Use this instead of `templateName` for small, simple templates that don't warrant a separate `.hbs` file. Mutually exclusive with `templateName`.
11. **`permission`** - POSIX file permission string (e.g., `"rwxr-xr-x"`, `"rw-r--r--"`) applied to the generated file. Overrides the model-level `permission` for this specific template entry.
12. **`templateBaseUri`** - Base URI for resolving the template file. Normally set automatically from the YAML file's source URI. Can be overridden to load templates from a different location.

### Model-Level YAML Fields

In addition to the per-template fields above, the `<project type>.yaml` file supports model-level configuration:

```yaml
name: my-project                          # 1
permission: "rw-r--r--"                   # 2
normalizeContent: true                    # 3
fileNormalizers:                           # 4
  - preset: auto
templates:
  - name: ...
    ...
```

1. **`name`** - Name of the generator model.
2. **`permission`** - Default POSIX file permission string applied to all generated files. Individual template entries can override this with their own `permission` field.
3. **`normalizeContent`** - Whether to normalize file content before checksum comparison (default: `true`). When enabled, formatting-only changes (whitespace, import order, quote style, trailing commas) are ignored during checksum validation, preventing unnecessary regeneration.
4. **`fileNormalizers`** - File normalizers for content comparison. Defaults to the `auto` preset which covers common languages (Java, TypeScript, JavaScript, Rust, Go, Python, XML, HTML, CSS, JSON). Each normalizer can specify:
   - **`preset`** - Use a built-in preset: `auto` (all languages), `none` (disable), or a specific language (`java`, `ts`, `js`, `rust`, `go`, `python`, `xml`, `html`, `css`, `json`)
   - **`extensions`** - File extensions this normalizer applies to (e.g., `["ts", "tsx"]`)
   - **`removeDoubleSpaces`** - Collapse multiple spaces to single
   - **`removeTabs`** - Remove tab characters
   - **`removeNewLines`** - Remove newline characters
   - **`patterns`** - List of regex patterns for content normalization, each with `pattern`, `replacement`, and optional `flags`

## Ignore Files on Generation

Sometimes a developer needs to replace a generated file with a custom-developed file. In that case, the generator must ignore the given file to keep the edited version. Use the `.generator-ignore` file for this. It uses glob format, same as `.gitignore`.

## Ignore Files from Checksum Validation

Use the `.generator-checksum-ignore` file to exclude specific generated files from checksum validation. Files matching the glob patterns in this file will be regenerated without checking whether they were manually modified. This is useful for files that are always safe to overwrite (e.g., lock files, auto-generated indices). Uses the same glob format as `.gitignore`.

## Override Example

There are two templates: `base` and `override`. The effective output is calculated by rolling the `override` onto `base`. If the `override` template entry has the same `name`, all original definitions are replaced with the `override` version. When an `override` template does not contain the original name, nothing happens, except the `base` entry's `templateName` file is placed as an override template. The special `exclude` field excludes the `base` template.

### Base

```yaml
templates:
  - name: testOverride
    pathExpression: "#pathName(#application.name) + '/applicationToOverride'"
    templateName: test1/applicationToOverride.hbs
    applicationBased: true

  - name: testReplace
    pathExpression: "#pathName(#application.name) + '/applicationToReplace'"
    templateName: test1/applicationToReplace.hbs
    applicationBased: true

  - name: testDelete
    pathExpression: "#pathName(#application.name) + '/applicationToDelete'"
    templateName: test1/applicationToDelete.hbs
    applicationBased: true
```

Templates:
- `test1/applicationToDelete.hbs`
- `test1/applicationToOverride.hbs`
- `test1/applicationToReplace.hbs`

Effective output:
- `/applicationName/applicationToOverride`
- `/applicationName/applicationToReplace`
- `/applicationName/applicationToDelete`

### Override

```yaml
templates:
  - name: testReplace
    pathExpression: "#pathName(#application.name) + '/applicationReplaced'"
    templateName: test1/applicationReplaced.hbs
    applicationBased: true

  - name: testDelete
    exclude: true
```

Templates:
- `test1/applicationReplaced.hbs`
- `test1/applicationToOverride.override.hbs`

Effective output:
- `/applicationName/applicationToOverride` (with the content of `applicationToOverride.override.hbs`)
- `/applicationName/applicationReplaced`

## Recommended Fault-Tolerant Maven Lifecycle

When using a code formatter (e.g., Biome for TypeScript/JavaScript) alongside the generator, the following Maven lifecycle ordering ensures checksums remain consistent even when the build fails:

```
generate-sources:   generate            → generate files from templates
process-sources:    format (e.g. pnpm)  → formatter reformats generated files
process-sources:    syncGitignore       → update .gitignore for generated files
process-sources:    checksum            → checksums reflect formatted content
compile:            build               → may fail without affecting checksums
```

Key principles:

1. **Format before checksum** — Run the formatter in `process-sources` (not `compile`), so checksums are calculated on the final formatted content.
2. **Checksum before compile** — Place the `checksum` goal in `process-sources` (not `package`), so checksums are always updated regardless of whether the build succeeds or fails.
3. **No `resetChecksum` needed** — When checksums are calculated after formatting, the content normalizer handles the comparison between generated (unformatted) and existing (formatted) content, making `resetChecksum` unnecessary.
4. **Enable `formatWithErrors: true`** — For Biome, set `formatWithErrors: true` in `biome.json` so formatting never fails due to TypeScript errors, making the format step itself fault-tolerant.
