# JUDO Meta UI - Project Documentation

## Project Overview


**Repository:** BlackBeltTechnology/judo-meta-ui
**License:** Eclipse Public License 2.0 (EPL-2.0)
**Java Version:** 21
**Build System:** Maven 3.9.4+ with Eclipse Tycho 4.0.13

1. Defines the **UI metamodel** for the JUDO platform using EMF (Eclipse Modeling Framework) — applications, pages, containers, tables, buttons, inputs, links, tabs, flex layouts, and their data bindings
2. Provides EMF-generated Java model code (`src-gen/`) via MWE2 workflows with builder pattern, helpers, and runtime model support
3. Ships as both an **Eclipse plugin** (with P2 feature/site) and a standalone **OSGi bundle** for non-Eclipse environments
4. Includes a **Handlebars-based code generator engine** with SpringEL expressions, parallel template execution, and checksum-based incremental generation
5. Wraps the generator engine in a **Maven plugin** (`generate` goal) for build-time UI code generation

## Code Instructions

1. First think through the problem, read the codebase for relevant files.
2. Before you make any major changes, check in with me and I will verify the plan.
3. Please every step of the way just give me a high level explanation of what changes you made.
4. Make every task and code change you do as simple as possible. We want to avoid making any massive or complex changes. Every change should impact as little code as possible. Everything is about simplicity.
5. Maintain a documentation file that describes how the architecture of the app works inside and out.
6. Never speculate about code you have not opened. If the user references a specific file, you MUST read the file before answering. Make sure to investigate and read relevant files BEFORE answering questions about the codebase. Never make any claims about code before investigating unless you are certain of the correct answer - give grounded and hallucination-free answers.
7. For implementation use TDD (Test-Driven Development): write or update tests first to define the expected behaviour, verify they fail, then write the minimal implementation to make them pass.
8. Use DRY (Don't Repeat Yourself): extract reusable logic into separate classes, utilities, or components. If the same pattern appears in multiple places, refactor it into a shared helper.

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
├── model/                    # Eclipse plugin: Ecore metamodel + EMF-generated code
│   ├── model/                #   ui.ecore, ui.genmodel
│   ├── src/main/epsilon/     #   Epsilon EVL validation scripts
│   ├── src/workflow/         #   MWE2 code generation workflow
│   └── src-gen/              #   Generated EMF Java sources (DO NOT EDIT)
├── model-test/               # JUnit 5 tests for model loading, validation, utilities
├── osgi/                     # OSGi bundle repackaging model for standalone use
├── osgi-itest/               # OSGi integration tests (PAX Exam + Karaf)
├── generator-engine/         # Core Handlebars/SpEL generation engine
├── generator-maven-plugin/   # Maven plugin wrapping the generator engine
├── generator-maven-plugin-test/ # Integration tests for the Maven plugin
├── feature/                  # Eclipse P2 feature definition
├── site/                     # Eclipse P2 update site
├── .github/workflows/        # GitHub Actions CI/CD workflows
└── .mvn/                     # Maven wrapper and extensions
```

## Core Modules

### Metamodel Layer

| Module | Type | Purpose |
|--------|------|---------|
| `model/` | eclipse-plugin | Ecore metamodel (`ui.ecore`) and EMF-generated Java code. MWE2 workflow generates EMF interfaces, implementations, builders, helpers, and runtime model support into `src-gen/`. |
| `model-test/` | jar | Unit tests for `UiModel` loading, `UiValidator` (Epsilon EVL), `UiExecutionContext` builder API, and `UiUtils` layout utilities. |

### Integration Layer

| Module | Type | Purpose |
|--------|------|---------|
| `osgi/` | bundle | Repackages model for non-Eclipse OSGi environments. `UiModelBundleTracker` discovers bundles with `Ui-Models` manifest header and registers `UiModel` as OSGi services. Exports all `hu.blackbelt.judo.meta.ui.*` packages. |
| `osgi-itest/` | jar | OSGi integration tests using PAX Exam with Apache Karaf 4.4.7. Verifies bundle activation and service registration. |

### Generator Layer

| Module | Type | Purpose |
|--------|------|---------|
| `generator-engine/` | bundle | Core generation engine (`UiGenerator`). Loads UI model, filters applications, processes Handlebars templates with SpringEL expressions in parallel via `CompletableFuture`. Supports checksum-based incremental generation, layered template overrides, and `.generator-ignore` files. |
| `generator-maven-plugin/` | maven-plugin | Maven Mojo (`generate` goal, `generate-resources` phase). Resolves UI model artifacts, scans classpath for `@TemplateHelper` and `@ContextAccessor` classes, loads property files, and delegates to `UiGenerator.generateToDirectory()`. |
| `generator-maven-plugin-test/` | jar | Integration tests for the Maven plugin. |

### Eclipse Distribution

| Module | Type | Purpose |
|--------|------|---------|
| `feature/` | eclipse-feature | P2 feature definition for Eclipse IDE installation. |
| `site/` | eclipse-repository | P2 update site — all built versions compiled as installable update sites. |

## Technology Stack

### Core Technologies
- **Eclipse EMF** 2.38.0 (Ecore metamodel framework) / 2.41.0 (Common)
- **Eclipse Tycho** 4.0.13 (Eclipse build orchestration for Maven)
- **Xtext** 2.39.0 (language infrastructure)
- **MWE2** 2.13.0 (Modeling Workflow Engine for code generation)
- **Epsilon** 2.8.0 (model validation via EVL scripts)
- **OSGi** 7.0.0 (modular runtime)
- **Spring Framework** 6.2.7 (SpEL expression evaluation in generator)
- **Jackson** 2.17.2 (JSON processing)
- **Lombok** 1.18.34 (boilerplate reduction, delombok for Javadoc)

### Build & Quality
- **Maven** 3.9.4+ (with wrapper `./mvnw`)
- **JUnit Jupiter** 5.9.1 (unit testing)
- **PAX Exam** 4.13.5 + Karaf 4.4.7 (OSGi integration testing)
- **JaCoCo** 0.8.12 (code coverage)
- **SonarQube** 3.9.1 (code quality metrics)
- **Maven Surefire** 3.5.1 (test execution)

### JUDO Ecosystem Dependencies
- `hu.blackbelt.judo.generator:judo-generator-commons` — shared generator utilities, `@TemplateHelper` / `@ContextAccessor` annotations
- `hu.blackbelt.epsilon:epsilon-runtime-*` — Epsilon model transformation and validation runtime
- `hu.blackbelt.eclipse:emf-genmodel-generator` — EMF code generation support
- `hu.blackbelt.judo.eclipse:emf-genmodel-generator` — JUDO-specific EMF code generation extensions
- `hu.blackbelt.osgi.utils:osgi-api` — OSGi utility APIs
- `hu.blackbelt.judo.cli:judo-cli-api` — CLI API integration

## Build Commands

```bash
./mvnw clean install                          # Full build (all modules)
./mvnw clean install -DskipTests              # Skip tests
./mvnw clean test                             # Unit tests only
./mvnw clean verify                           # Including integration tests
./mvnw clean test -pl model-test              # Tests for a specific module
./mvnw clean test -pl model-test -Dtest=UiModelLoaderTest  # Single test class
```

### Maven Profiles

| Profile | Purpose |
|---------|---------|
| `modules` | Default — includes all submodules. Disable with `-DskipModules=true`. |
| `sign-artifacts` | GPG-sign all artifacts. |
| `release-dummy` | Deploy to `/tmp` for local testing. |
| `release-judong` | Deploy to JUDO Nexus (`nexus.judo.technology`). |
| `release-central` | Deploy to Maven Central via Sonatype OSSRH. |
| `generate-github-asciidoc-diagrams` | Generate documentation diagrams. |
| `update-source-code-license` | Update EPL-2.0 license headers. |

## Key Configuration Files

| File | Purpose |
|------|---------|
| `pom.xml` | Parent POM with version management, dependency management, plugin configuration, and profile definitions |
| `model/model/ui.ecore` | Ecore metamodel — the single source of truth for all UI model types |
| `model/model/ui.genmodel` | EMF generation model — controls how Java code is generated from the Ecore |
| `model/src/workflow/generateModel.mwe2` | MWE2 workflow — runs EMF code generation, builder generation, helper generation, and runtime model generation |
| `model/src/main/epsilon/validations/*.evl` | Epsilon Validation Language scripts — model constraint checking for actions, buttons, columns, labels, links, navigation items, pages, tables, tabs |
| `logback-test.xml` | Test logging configuration (root level) |
| `.mvn/extensions.xml` | Maven extensions (wagon-file, wagon-webdav-jackrabbit) |
| `.mvn/jvm.config` | JVM options for Maven execution |

## Development Environment

**Required:**
- Java 21 JDK
- Maven 3.9.4+ (or use included `./mvnw` wrapper)
- BlackBelt Nexus credentials in `~/.m2/settings.xml` (for non-public dependencies)

**For Eclipse development:**
- m2e, Epsilon, Modeling Tools plugins (or use prebuilt JUDO Eclipse)
- XText, XTend, MWE, MWE2 features (for running code generation workflows)

## Git Workflow

- **Main Branch:** `develop`
- **Versioning:** `1.1.0-SNAPSHOT` (CI computes `1.1.0.YYYYMMDD_HHmmss_commitId_branchName` for development builds)
- **Branching Model:** GitFlow — `develop`, `feature/JNG-xxx_*`, `bugfix/JNG-xxx_*`, `support/JNG-xxx_*`, `hotfix/JNG-xxx_*`, `release/*`, `master`
- **Commit Rule:** Every commit must reference a JIRA ticket (`JNG-xxx`)
- **CI:** GitHub Actions with JDK 21 Zulu — builds on push to `develop` and PRs to `develop`/`master`/`release/*`/`increment/*`

## Important Notes

1. **Never hand-edit files in `model/src-gen/`** — these are regenerated by the MWE2 workflow from `ui.ecore` and `ui.genmodel`
2. **Tycho + Maven coexistence** — Maven `-SNAPSHOT` versions map to Eclipse `.qualifier` versions; the CI handles translation via Tycho versions plugin
3. **Lombok is not used in Eclipse plugin modules** — Tycho does not support Lombok directly; all model code is EMF-generated
4. **Template overrides are layered** — URIs in `generator-maven-plugin` configuration are loaded in reverse order (last wins); templates can be replaced, decorated (`.override.hbs`), or excluded
5. **Checksum tracking** — the generator engine tracks file checksums for incremental generation, user modification detection, and cleanup of obsolete files
6. **Validation rules** — model constraints are defined as Epsilon EVL scripts in `model/src/main/epsilon/validations/` and executed via `UiValidator`
7. **OSGi service registration** — `UiModelBundleTracker` in the `osgi` module automatically discovers and registers `UiModel` instances from bundles with the `Ui-Models` manifest header

## Related Documentation

- [README.md](./README.md) — project overview, build instructions, and architecture diagrams
- [CI/CD Flow](./.github/CIFLOW.md) — branching strategy, version numbering, and GitHub Actions pipeline
- [Generator Maven Plugin](./generator-maven-plugin/README.md) — plugin configuration, template system, and override mechanism
