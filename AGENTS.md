# Judo Meta UI - Project Documentation

## Project Overview

**Repository:** BlackBeltTechnology/judo-meta-ui
**License:** Eclipse Public License 2.0 (EPL-2.0)
**Java Version:** 21
**Build System:** Maven 3.9.4+ with Tycho (Eclipse build tooling)

This is an Eclipse/Tycho-based metamodel project that:
1. **Defines** a UI metamodel via EMF/Ecore for representing user interface components, pages, navigation, actions, and data bindings
2. **Generates** Java code from the model using MWE2 workflows
3. **Provides** both Eclipse plugin and OSGi standalone runtime
4. **Implements** validation rules using Epsilon (EVL)
5. **Includes** a Handlebars-based code generator engine and Maven plugin for UI project generation

## Code Instructions

1. First think through the problem, read the codebase for relevant files.
2. Before you make any major changes, check in with me and I will verify the plan.
3. Please every step of the way just give me a high level explanation of what changes you made.
4. Make every task and code change you do as simple as possible. We want to avoid making any massive or complex changes. Every change should impact as little code as possible. Everything is about simplicity.
5. Maintain a documentation file that describes how the architecture of the app works inside and out.
6. Never speculate about code you have not opened. If the user references a specific file, you MUST read the file before answering. Make sure to investigate and read relevant files BEFORE answering questions about the codebase. Never make any claims about code before investigating unless you are certain of the correct answer - give grounded and hallucination-free answers.
7. For implementation use TDD (Test-Driven Development): write or update tests first to define the expected behaviour, verify they fail, then write the minimal implementation to make them pass.
8. Use DRY (Don't Repeat Yourself): extract reusable logic into separate classes, utilities, or components. If the same pattern appears in multiple places, refactor it into a shared helper.

## Directory Structure

```
judo-meta-ui/
├── model/                          # Core UI metamodel (Ecore)
├── model-test/                     # Unit tests for metamodel and validation
├── generator-engine/               # Handlebars-based code generator engine
├── generator-maven-plugin/         # Maven plugin for UI project generation
├── generator-maven-plugin-test/    # Integration tests for the Maven plugin
├── osgi/                           # OSGi bundle repackaging
├── osgi-itest/                     # OSGi integration tests (Pax Exam)
├── feature/                        # Eclipse feature (model)
├── site/                           # Eclipse P2 update site
└── openspec/                       # OpenSpec change management
```

## Core Modules

### Model Definition Layer

| Module | Type | Purpose |
|--------|------|---------|
| `model/` | eclipse-plugin | Core UI metamodel via Ecore (`ui.ecore`). Generates EMF code, builders, helpers. Contains EVL validation rules. |
| `model-test/` | test | Unit tests for UI metamodel using JUnit 5, includes validation tests |

### Generator Layer

| Module | Type | Purpose |
|--------|------|---------|
| `generator-engine/` | bundle | Handlebars-based code generator with parallel template processing, Spring EL expressions, checksum-based regeneration |
| `generator-maven-plugin/` | maven-plugin | Maven plugin wrapping the generator engine with goals: generate, checksum, clean, reset-checksum, synchronize-gitignore |
| `generator-maven-plugin-test/` | test | Integration tests for the Maven plugin |

### Runtime/OSGi Layer

| Module | Type | Purpose |
|--------|------|---------|
| `osgi/` | bundle | Repackages model for OSGi environments using Apache Felix Bundle Plugin |
| `osgi-itest/` | test | Pax Exam integration tests for Karaf container |

### Distribution Layer

| Module | Type | Purpose |
|--------|------|---------|
| `feature/` | eclipse-feature | Bundles core model plugin |
| `site/` | eclipse-repository | P2 update site for Eclipse distribution |

## UI Metamodel Structure

The core metamodel (`model/model/ui.ecore`) defines these key areas:

### Core UI Elements

| Class | Purpose |
|-------|---------|
| `NamedElement` | Base class for all named elements with name, sourceId, and annotations |
| `VisualElement` | Base for all visual components with size, alignment, fit, constraints |
| `LabeledElement` | Elements with labels and icons |
| `Container` | Base container for children and action button groups |

### Layout Components

| Class | Purpose |
|-------|---------|
| `Flex` | Flex container with direction, alignment, and sizing |
| `Spacer` | Empty space element |
| `TabController` | Tab navigation controller |
| `Tab` | Individual tab definition |
| `Divider` | Visual separator |

### Input Components

| Class | Purpose |
|-------|---------|
| `Input` (abstract) | Base for all input fields |
| `TextInput` | Text input with mask, regexp, maxLength |
| `TextArea` | Multi-line text input |
| `NumericInput` | Numeric input with scale/precision |
| `Checkbox` | Boolean checkbox input |
| `Switch` | Boolean switch input |
| `PasswordInput` | Password field |
| `DateInput` | Date picker |
| `DateTimeInput` | DateTime picker with duration units |
| `EnumerationRadio` | Radio buttons for enums |
| `EnumerationCombo` | Combo box for enums |
| `BinaryTypeInput` | Binary data input |

### Display Components

| Class | Purpose |
|-------|---------|
| `Text` | Static text display |
| `Label` | Label component |
| `Formatted` | Formatted display with format patterns |
| `IconImage` | Icon display |

### Complex Components

| Class | Purpose |
|-------|---------|
| `Table` | Data table with columns, filters, actions, pagination |
| `Link` | Navigation link with parts and actions |
| `Button` | Action button with confirmation dialogs |
| `Column` | Table column definition |
| `Filter` | Table filter definition |

### Page Structure

| Class | Purpose |
|-------|---------|
| `Application` | Root application with navigation, pages, data types, theme |
| `PageDefinition` | Page definition with container and actions |
| `PageContainer` | Container specialized for pages (extends Flex) |
| `NavigationController` | Navigation hierarchy |
| `NavigationItem` | Individual navigation items |

### Action System

| Class | Purpose |
|-------|---------|
| `ActionDefinition` (abstract) | Base for all actions |
| `AddActionDefinition` | Add action |
| `CreateActionDefinition` | Create action |
| `DeleteActionDefinition` | Delete action |
| `RemoveActionDefinition` | Remove action |
| `SetActionDefinition` | Set action |
| `UnsetActionDefinition` | Unset action |
| `CallOperationActionDefinition` | Operation call action |
| `OpenPageActionDefinition` | Page navigation action |
| `RefreshActionDefinition` | Refresh action |
| `FilterActionDefinition` | Filter action |

### Data Package

| Class | Purpose |
|-------|---------|
| `ClassType` | Class definitions for data binding |
| `AttributeType` | Attribute definitions |
| `RelationType` | Relationships between types |
| `OperationType` | Operations |
| `OperationParameterType` | Operation parameters |
| `EnumerationMember` | Enumeration values |
| `DataType` | Base data type |
| `MimeType` | MIME type definitions |
| `Annotation` | Metadata annotations |

### Key Enums

| Enum | Values |
|------|--------|
| `Axis` | HORIZONTAL, VERTICAL |
| `MainAxisAlignment` | Flex main axis alignment options |
| `CrossAxisAlignment` | Flex cross axis alignment options |
| `Sort` | ASC, DESC, NONE |
| `PageContainerType` | Form, Table, View |
| `DialogSize` | Dialog sizing options |
| `FilterOperationType` | Filter comparison operations |
| `ConfirmationType` | NONE, CONDITIONAL, MANDATORY |

## Validation Framework

### EVL (Epsilon Validation Language)
- Located in `model/src/main/epsilon/validations/`
- Main entry: `ui.evl`, `ui-plugin-validation.evl`
- Component-specific rules: `action.evl`, `actionDefinition.evl`, `actionGroup.evl`, `button.evl`, `column.evl`, `iconImage.evl`, `label.evl`, `link.evl`, `namedElement.evl`, `navigationItem.evl`, `pageDefinition.evl`, `table.evl`, `tab.evl`
- Uses Epsilon runtime for model validation

### Runtime Validation Classes
- `UiValidator.java` - Main validation entry point
- `UiValidatorExecutor.java` - Validator executor interface
- `UiEpsilonValidatorExecutor.java` - EVL validation implementation
- `UiUtils.java` - Utility functions for validation
- `UiValidationException.java` - Validation exception

### CLI Integration
- `UiValidatorImpl.java` - CLI validator (implements judo-cli-api ModelValidator)
- `UiFqnResolverImpl.java` - Fully qualified name resolver

## Generator Engine

The generator engine (`generator-engine/`) provides Handlebars-based code generation:

### Key Classes

| Class | Purpose |
|-------|---------|
| `UiGenerator.java` | Main generator with template processing and parallel execution |
| `UiGeneratorParameter.java` | Generator parameter configuration |
| `UiGeneratorTemplateMixin.java` | Template mixin helpers |

### Features
- **Handlebars templates** (.hbs files) for code generation
- **Spring EL expressions** for dynamic content
- **Parallel template processing** with CompletableFuture
- **Checksum-based regeneration** - only regenerates changed files
- **Content normalization** - whitespace-tolerant file comparison via `FileNormalizerRegistry`. Normalizers strip imports, collapse whitespace, normalize quote styles, and remove trailing commas before comparing checksums. The `auto` preset (default) covers Java, TypeScript, JavaScript, Rust, Go, Python, XML, HTML, CSS, and JSON. This prevents unnecessary regeneration when only formatting changes (e.g., from Biome or Prettier) are detected.
- **File permissions** - POSIX file permissions can be set globally via `GeneratorModel.permission` or per-template via `GeneratorTemplate.permission` in the YAML descriptor
- **Conditional generation** - `conditionExpression` on template entries allows conditional file generation based on SpringEL expressions
- **Template override mechanism** (.override.hbs)
- **Git ignore synchronization**
- **Checksum ignore** - `.generator-checksum-ignore` file excludes specific files from checksum validation
- **Template scanning and discovery**

## Generator Maven Plugin

The Maven plugin (`generator-maven-plugin/`) wraps the generator engine:

### Goals

| Goal | Mojo | Purpose |
|------|------|---------|
| `generate` | `UiProjectGenerateMojo` | Generate UI project from model |
| `checksum` | `UiProjectChecksumMojo` | Manage file checksums |
| `clean` | `UiProjectCleanMojo` | Clean generated files |
| `reset-checksum` | `UiProjectResetChecksumMojo` | Reset file checksums |
| `synchronize-gitignore` | `UiProjectSynchronizeGitignoreMojo` | Update .gitignore for generated files |

### Features
- Template parameter resolution from properties, environment variables, and system properties
- Helper class scanning and loading
- Context accessor support
- Variable precedence configuration

## Technology Stack

### Core Technologies
- **Eclipse Modeling Framework (EMF)** - Metamodel foundation
- **Ecore** - Model definition language
- **MWE2** (Model Workflow Engine) - Code generation workflows
- **Epsilon** 2.8.0 - Model validation (EVL)
- **Tycho** 4.0.13 - Eclipse plugin build

### Generator Technologies
- **Handlebars** - Template engine for code generation
- **Spring EL** - Expression language for dynamic content

### Runtime
- **Apache Karaf** - OSGi container
- **Apache Felix** - OSGi bundle plugin
- **Pax Exam** - OSGi testing

### Build & Quality
- **Maven** 3.9.4+ with wrapper
- **JaCoCo** - Code coverage
- **JUnit 5** - Testing framework
- **Lombok** - Annotation processing

## Build Commands

```bash
# Standard build
mvn clean install
# or with wrapper
./mvnw clean install

# Build without tests
./mvnw clean install -DskipTests

# Run specific test class
./mvnw test -pl model-test -Dtest="ClassName"
```

### Maven Profiles

| Profile | Purpose |
|---------|---------|
| `modules` | Includes all submodules (default) |
| `sign-artifacts` | GPG signing for release |
| `release-central` | Maven Central deployment |
| `release-judong` | Internal Judo repository |

## Code Generation Flow

1. **MWE2 Workflow** (`model/src/workflow/generateModel.mwe2`)
   - Generates EMF code from `ui.ecore`
   - Produces GenModel-based Java classes
   - Generates builders and helpers

2. **Model Compilation**
   - Tycho compiles eclipse-plugin modules
   - OSGi bundle compilation with Felix

3. **Feature/Site Building**
   - P2 metadata generation
   - Feature packaging
   - Update site assembly

## Key Configuration Files

| File | Purpose |
|------|---------|
| `pom.xml` | Parent POM with module definitions and plugin management |
| `.mvn/jvm.config` | JVM arguments for Maven build |
| `model/model/ui.ecore` | Core metamodel definition |
| `model/model/ui.genmodel` | EMF code generation model |

## Development Environment

**Required:**
- Java 21 JDK
- Maven 3.9.4+
- Eclipse IDE with:
  - m2e (Maven integration)
  - Epsilon plugin
  - EMF/Ecore modeling tools

## Git Workflow

- **Main Branch:** `develop`
- **Versioning:** SNAPSHOT-based development (currently 1.1.0-SNAPSHOT)
- **Version Placeholder:** `$VERSION_PLACEHOLDER$` in model metadata
- **Release Process:** CI/CD via GitHub Actions

## Recommended Build Lifecycle for Consumer Projects

When consumer projects use a code formatter (e.g., Biome) alongside the generator, the recommended Maven lifecycle ordering is:

```
generate-sources → generate (templates)
process-sources  → format (e.g. pnpm format) → syncGitignore → checksum
compile          → build (may fail without corrupting checksums)
```

This ordering ensures:
- Checksums are always calculated on formatted content
- Build failures do not leave stale checksums
- The content normalizer handles comparison between generated and formatted content
- `resetChecksum` is unnecessary with this ordering

## Important Notes

1. **Understand EMF/Ecore patterns** before modifying model code
2. **Respect Tycho build constraints** when modifying Eclipse plugins
3. **Validation rules** use EVL (Epsilon Validation Language) located in `model/src/main/epsilon/validations/`
4. **Generator engine** uses Handlebars templates with Spring EL - understand the template override mechanism before modifying generation
5. **Use OpenSpec for significant changes** - See `openspec/AGENTS.md` for proposal workflow

## Key Classes

| Class | Purpose |
|-------|---------|
| `UiValidator` | Main validation entry point |
| `UiEpsilonValidatorExecutor` | EVL validation implementation |
| `UiGenerator` | Main code generator engine |
| `UiGeneratorParameter` | Generator configuration |
| `UiProjectGenerateMojo` | Maven plugin generation goal |
| `UiUtils` | Utility functions for UI model operations |

## Related Documentation

- `README.adoc` - Project overview
- `AGENTS.md` - Project documentation for AI assistants
- `openspec/AGENTS.md` - OpenSpec workflow for spec-driven development
