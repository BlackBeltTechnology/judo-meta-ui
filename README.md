# JUDO UI Metamodel

This project defines the **UI metamodel** for the JUDO platform using the Eclipse Modeling Framework (EMF). It provides the Ecore-based metamodel, EMF-generated Java classes, an OSGi bundle for standalone use, and a Handlebars-based code generator engine with Maven plugin integration.

The metamodel describes UI concepts — applications, pages, containers, flex layouts, tables, buttons, inputs, links, tabs, and their data bindings — enabling model-driven UI code generation across the JUDO ecosystem.

## Module Overview

```mermaid
graph TD
    subgraph "Eclipse Layer"
        model["model<br/><i>Eclipse plugin</i>"]
        feature["feature<br/><i>P2 feature</i>"]
        site["site<br/><i>P2 update site</i>"]
    end

    subgraph "Standalone Layer"
        osgi["osgi<br/><i>OSGi bundle</i>"]
    end

    subgraph "Generator Layer"
        engine["generator-engine<br/><i>Handlebars + SpEL</i>"]
        plugin["generator-maven-plugin<br/><i>Maven Mojo</i>"]
    end

    subgraph "Test Layer"
        model_test["model-test"]
        osgi_itest["osgi-itest<br/><i>PAX Exam</i>"]
        plugin_test["generator-maven-plugin-test"]
    end

    model --> feature --> site
    model --> osgi
    osgi --> engine
    engine --> plugin

    model_test -.->|tests| model
    osgi_itest -.->|tests| osgi
    plugin_test -.->|tests| plugin
```

| Module | Packaging | Description |
|--------|-----------|-------------|
| `model` | eclipse-plugin | Ecore metamodel (`ui.ecore`, `ui.genmodel`) and EMF-generated Java code in `src-gen/`. Code generation driven by MWE2 workflow. |
| `model-test` | jar | JUnit 5 tests for model loading, validation (Epsilon EVL), execution context, and layout utilities. |
| `osgi` | bundle | Repackages model for non-Eclipse environments. Registers `UiModel` as OSGi service via `UiModelBundleTracker`. Exports `hu.blackbelt.judo.meta.ui.*` packages. |
| `osgi-itest` | jar | OSGi integration tests using PAX Exam with Apache Karaf 4.4.7. |
| `generator-engine` | bundle | Core generation engine. Processes Handlebars templates with SpringEL expressions, parallel execution, and checksum-based incremental generation. |
| `generator-maven-plugin` | maven-plugin | Maven plugin (`generate` goal) wrapping the generator engine for build-time code generation from UI models. |
| `generator-maven-plugin-test` | jar | Integration tests for the Maven plugin. |
| `feature` | eclipse-feature | Eclipse P2 feature definition for IDE installation. |
| `site` | eclipse-repository | Eclipse P2 update site — all built versions published as an update site. |

## Build

> **Note:** Requires JDK 21 and Maven 3.9.4+. A Maven wrapper (`./mvnw`) is included.

```bash
./mvnw clean install                    # Full build (all modules)
./mvnw clean install -DskipTests        # Skip tests
./mvnw clean test                       # Unit tests only
./mvnw clean verify                     # Including integration tests
./mvnw clean test -pl model-test        # Tests for a specific module
```

### Build Lifecycle

```mermaid
flowchart LR
    clean --> generate-sources
    generate-sources -->|"MWE2 workflow<br/>EMF code gen"| compile
    compile --> test
    test --> package
    package --> verify
    verify --> install

    package -->|"profile: sign-artifacts"| sign["GPG sign"]
    install -->|"profile: release-judong"| nexus["Deploy to JUDO Nexus"]
    install -->|"profile: release-central"| central["Deploy to Maven Central"]
```

### Maven Profiles

| Profile | Purpose |
|---------|---------|
| `modules` | Default — includes all submodules. Disable with `-DskipModules=true` to run Maven only on the parent POM. |
| `sign-artifacts` | GPG-sign all artifacts (requires GPG key configured in `settings.xml`). |
| `release-dummy` | Deploy to `/tmp` for local testing. |
| `release-judong` | Deploy to JUDO Nexus (`nexus.judo.technology`). |
| `release-central` | Deploy to Maven Central via Sonatype OSSRH. |
| `generate-github-asciidoc-diagrams` | Generate HTML documentation from AsciiDoc with PlantUML diagrams. |
| `update-source-code-license` | Update EPL-2.0 license headers across source files. |

### Maven Settings

The build references non-public artifacts, so the BlackBelt Nexus repository must be configured in your `~/.m2/settings.xml`:

```xml
<servers>
    <server>
        <id>blackbelt-nexus-mirror</id>
        <username>${env.BLACKBELT_NEXUS_USERNAME}</username>
        <password>${env.BLACKBELT_NEXUS_PASSWORD}</password>
    </server>
</servers>

<mirrors>
    <mirror>
        <id>blackbelt-nexus-mirror</id>
        <name>blackbelt-nexus-mirror</name>
        <url>https://nexus.blackbelt.cloud/repository/maven</url>
        <mirrorOf>central</mirrorOf>
    </mirror>
</mirrors>
```

## Metamodel Architecture

The Ecore metamodel (`model/model/ui.ecore`) defines the complete UI domain model:

```mermaid
classDiagram
    class NamedElement {
        <<abstract>>
        +name: String
        +sourceId: String
        +getSeparator() String
        +getFQName() String
        +getOwner() NamedElement
    }

    class Application {
        +pageDefinitions: PageDefinition[]
        +navigationItems: NavigationItem[]
    }

    class PageDefinition {
        +container: PageContainer
        +dataElement: ClassType
        +actions: Action[]
    }

    class VisualElement {
        <<abstract>>
        +col: int
        +row: int
        +label: String
    }

    class Container {
        +children: VisualElement[]
        +actionButtonGroups: ButtonGroup[]
    }

    class Flex {
        +direction: Axis
        +mainAxisAlignment: MainAxisAlignment
        +crossAxisAlignment: CrossAxisAlignment
    }

    class Table {
        +columns: Column[]
        +rows: Row[]
    }

    NamedElement <|-- Application
    NamedElement <|-- PageDefinition
    NamedElement <|-- VisualElement
    VisualElement <|-- Container
    Container <|-- Flex
    VisualElement <|-- Table
    VisualElement <|-- Button
    VisualElement <|-- Input
    VisualElement <|-- Link
    VisualElement <|-- TabController
    Application *-- PageDefinition
    PageDefinition *-- Container
    Container *-- VisualElement
```

### EMF Code Generation Pipeline

```mermaid
sequenceDiagram
    participant MWE2 as MWE2 Workflow
    participant Ecore as ui.ecore
    participant GenModel as ui.genmodel
    participant SrcGen as src-gen/

    MWE2->>SrcGen: 1. Clean src-gen/ directory
    MWE2->>Ecore: 2. Read metamodel
    MWE2->>GenModel: 3. Read generation configuration
    MWE2->>SrcGen: 4. EcoreGenerator → EMF interfaces & implementations
    MWE2->>SrcGen: 5. HelperGeneratorWorkflow → helper/utility classes
    MWE2->>SrcGen: 6. BuilderGeneratorWorkflow → fluent builder classes
    MWE2->>SrcGen: 7. RuntimeModelGeneratorWorkflow → runtime model support
```

> **Warning:** Never hand-edit files in `src-gen/`. They are regenerated by the MWE2 workflow. To run code generation inside Eclipse, execute the MWE2 workflow at `model/src/workflow/generateModel.mwe2`. XText, XTend, MWE, and MWE2 features must be installed.

## Key Dependencies

```mermaid
graph LR
    subgraph "Eclipse / EMF"
        EMF["Eclipse EMF 2.38"]
        Tycho["Tycho 4.0.13"]
        Xtext["Xtext 2.39"]
        MWE2["MWE2 2.13"]
    end

    subgraph "JUDO Ecosystem"
        GenCommons["judo-generator-commons"]
        EpsilonRT["epsilon-runtime 2.8"]
        GenModelGen["emf-genmodel-generator"]
        OSGiUtils["osgi-utils"]
        CliApi["judo-cli-api"]
    end

    subgraph "Runtime"
        OSGi["OSGi 7.0"]
        Spring["Spring 6.2.7"]
        Jackson["Jackson 2.17.2"]
        Lombok["Lombok 1.18.48"]
    end

    model --> EMF
    model --> Tycho
    model --> Xtext
    model --> MWE2
    osgi --> OSGi
    osgi --> OSGiUtils
    osgi --> EpsilonRT
    engine --> GenCommons
    engine --> Spring
    engine --> Jackson
    plugin --> CliApi
```

## Version Policy

Two versioning schemes coexist:

| Context | Format | Example |
|---------|--------|---------|
| Maven (development) | `major.minor.qualifier-SNAPSHOT` | `1.1.0-SNAPSHOT` |
| Eclipse/Tycho | `major.minor.qualifier.qualifier` | `1.1.0.qualifier` |
| CI build (develop) | `major.minor.qualifier.date_commitId_branch` | `1.1.0.20260125_abc123_develop` |
| Release | `major.minor.qualifier` | `1.1.0` |

The CI translates between Maven and Eclipse version formats using the Tycho versions plugin before each build.

## Eclipse Installation

The built P2 update site can be installed into Eclipse:

1. Download the ZIP release from [GitHub Releases](https://github.com/BlackBeltTechnology/judo-meta-ui/releases)
2. In Eclipse: **Help → Install New Software → Add → Archive** and select the ZIP, or use the P2 update site URL directly

Required Eclipse plugins for development: m2e, Epsilon, Modeling Tools (or use the prebuilt JUDO Eclipse distribution).

## Troubleshooting

**JUnit tests in Eclipse:** Tycho does not automatically add JUnit to the classpath. The workaround is a `Required-Bundle` entry in `MANIFEST.MF` (see [Eclipse bug 534587](https://bugs.eclipse.org/bugs/show_bug.cgi?id=534587)).

**Lombok:** Tycho does not support Lombok generation directly ([lombok#285](https://github.com/rzwitserloot/lombok/issues/285)). Lombok is not used in Eclipse plugin modules — all model code is generated via EMF.

## License

[Eclipse Public License 2.0](https://www.eclipse.org/org/documents/epl-2.0/EPL-2.0.txt)
