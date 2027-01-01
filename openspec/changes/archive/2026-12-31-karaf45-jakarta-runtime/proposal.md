## Why

This change is part of the multi-module feature: **karaf45-jakarta-runtime**

### Master Feature Context
> Batch position 3 of 4. `karaf45-jakarta-spike` has the verdict `GO`; the scope comes from its findings.

## Why

Karaf 4.4 does not run on JDK 25, so the Karaf runtime of JUDO is limited to Java 21. Karaf 4.5 supports both. It runs on Java 21, which lets JUDO move the container first and the JDK later.

Karaf 4.5 uses Jakarta EE. Inside one container a bundle that uses `javax.ws.rs` or `javax.servlet` cannot work with services of the `jakarta` packages. Libraries, runtime, generators and application code therefore have to move together.

## What Changes

- **BREAKING**: Karaf 4.4.7 and 4.4.8 become 4.5.1, still on Java 21.
- **BREAKING**: REST, servlet and JAXB move from `javax.*` to `jakarta.*` in runtime, generators and templates. All other `javax` packages stay, because Karaf 4.5 and the libraries still work with them.
- CXF moves to 4.2.5, Jetty to 12, Jackson to 2.23.1. CXF 4 has no Karaf support any more, so JUDO maintains its own feature file and five classes.
- **BREAKING**: a new major version. Karaf 4.4 and the `javax` line get no more fixes after the switch.
- A migration guide for custom operations, interceptors and hand-written REST code.

## Capabilities

### New Capabilities
- `jakarta-karaf-runtime`: running JUDO applications on Karaf 4.5 with Jakarta APIs.

### Modified Capabilities
None at master level.

## Impact

- **19 modules** need real changes. Most work: `judo-platform`, `judo-runtime-core`, `cxf-jaxrs-application-manager`.
- **20 modules** only need the conversion script, for their integration tests.
- **Applications**: regenerate, and convert custom code that uses `javax` APIs.
- `judo-documentation` gets the migration guide; two of its pages show `javax.ws.rs` code.
- **`standalone-guice-runtime`** uses the same `judo-runtime-core` and moves to Jakarta too. Its application jars are rebuilt, or converted with Eclipse Transformer. Decided on 2026-12-30.
- **Out of scope**: JDK 25, removing Karaf, Spring Boot 4, the lightweight Karaf services (`karaf-web`, `karaf-light`).


### Module-Specific Context (judo-meta-ui)
# judo-meta-ui — module agent doctrine

## Module purpose

`judo-meta-ui` is the estate's authority on *what a generated JUDO application's
user interface is*, before a single line of frontend code exists: it owns the
`ui` Ecore metamodel (`model/model/ui.ecore`, nsURIs
`http://blackbelt.hu/judo/meta/ui` and `http://blackbelt.hu/judo/meta/ui/data`,
116 classifiers), so a screen is a typed EMF instance rather than hand-written
React. An `Application` owns `PageDefinition`s; a page owns `PageContainer` /
`Flex` / `Tab` / `TabController` layout with `Size`, `SizeConstraint`, `Align`
and `Spacer`; a container owns `Table` + `Column`, `Label`, `Link`, `Frame`,
`Divider`, `IconImage` and the whole input family (`TextInput`, `TextArea`,
`NumericInput`, `PasswordInput`, `DateInput`, `DateTimeInput`, `TimeInput`,
`Checkbox`, `Switch`, `EnumerationCombo`, `EnumerationRadio`,
`EnumerationToggleButtonbar`, `TrinaryLogicCombo`, `BinaryTypeInput`) under
`InputValueConstraint`. Every user gesture is a `Button` bound to an `Action`
whose behaviour is one of ~50 `ActionDefinition` subtypes — `OpenPageActionDefinition`,
`OpenCreateFormActionDefinition`, `OpenAddSelectorActionDefinition`,
`CallOperationActionDefinition`, `Bulk*`, `Autocomplete*`, `Filter*`,
`Refresh*`, `Export*`, `Back`, `Cancel`, `Custom` — optionally gated by a
`Confirmation`. `NavigationController` / `NavigationItem` /
`AccessBasedNavigation` describe the shell menu, `Authentication` + `Claim` the
identity surface, `Theme` the look. The `ui/data` sub-package (`ClassType`,
`RelationType`, `AttributeType`, `EnumerationType`, `OperationType`,
`OperationParameterType`, plus the primitive `*Type`s) is the anchor that binds
each visual element back to the ASM/ESM type it actually renders — that binding
is why the model is generatable rather than decorative.

Instances are **not** authored by hand: `judo-tatami-client`'s
`judo-tatami-esm2ui` transformation derives the `Application` graph from an ESM
model, and `runtime/judo-tatami-pipeline` drives that step. Downstream, the
Handlebars template repositories under `template/` — `judo-ui-react-template`
(the primary React frontend), `judo-ui-flutter-template`,
`judo-ui-typescript-rest-template`, `judo-ui-e2e-template` — consume a UI model
instance. The engine that runs them ships **here**: `generator-engine`
(`UiGenerator`) plus `judo-ui-generator-maven-plugin`, so this repository owns
both the schema and the machine that turns it into frontend source.

**Repository:** BlackBeltTechnology/judo-meta-ui ·
**Artifact:** `hu.blackbelt.judo.meta:hu.blackbelt.judo.meta.ui`
(packaging `pom`, version `${revision}` = `1.1.0-SNAPSHOT`) ·
**License:** EPL-2.0 · **Java:** 21 · **Build:** Maven 3.9.4+ / Eclipse Tycho 4.0.13.

## Reactor map

The root `pom.xml` declares its `<modules>` inside the `modules` profile, which
is active unless `-DskipModules=true` is passed. Build order is the declared
order — `model` produces the artifact every other module consumes.

<modules>
  <module>model</module>
  <module>model-test</module>
  <module>osgi</module>
  <module>osgi-itest</module>
  <module>generator-engine</module>
  <module>generator-maven-plugin</module>
  <module>generator-maven-plugin-test</module>
  <module>feature</module>
  <module>site</module>
</modules>

| Module | Artifact / packaging | What it contributes |
|---|---|---|
| `model` | `…meta.ui.model`, `eclipse-plugin` | The metamodel and everything derived from it: `ui.ecore` + `ui.genmodel`, the MWE2 workflow that regenerates `src-gen/` (EMF interfaces, `*Impl`, factory, package, builders, helpers, runtime model support), both validation paths — the fifteen Epsilon EVL scripts and the annotation-based Zeta rules (`UiJavaValidator`, `UiModelProvider`, `UiJavaValidationException`, rule classes `ActionValidations`, `ButtonValidations`, `ButtonGroupValidations`, `ColumnValidations`, `IconImageValidations`, `LabelValidations`, `NamedElementValidations`, `NavigationItemValidations`, `TabValidations`, extension `NamedElementExtensions`) — and the hand-written runtime (`UiModel` loading, `UiValidator`, `UiExecutionContext`, `UiUtils` layout helpers). Every other reactor module consumes or repackages this one. |
| `model-test` | `…meta.ui.model.test`, `jar` | JUnit 5 proof that the runtime behaves: `UiModel` load/save round-trips, `UiValidator` EVL outcomes, the `UiExecutionContext` builder API, and `UiUtils` layout computation. Depends on `model` at test scope, so it exercises the published API rather than internals. |
| `osgi` | `…meta.ui.osgi`, `bundle` (Felix) | Repackages `model` for non-Eclipse OSGi containers: `Export-Package` is `hu.blackbelt.judo.meta.ui*` only; `Import-Package` lists the 7 Epsilon packages plus `hu.blackbelt.epsilon.*` / `org.eclipse.epsilon.*` all `resolution:=optional` (0 embedded Epsilon classes, 0 mandatory Epsilon imports, no re-export); ships `UiModelBundleTracker`, which discovers bundles carrying the `Ui-Models` manifest header and registers their `UiModel` as OSGi services. See change: split-etl-artifacts. |
| `osgi-itest` | `…meta.ui.osgi.itest`, `jar` | Pax Exam tests that boot an Apache Karaf 4.4.7 container and assert the bundle really resolves there — activation and service registration, the check unit tests structurally cannot make. |
| `generator-engine` | `…meta.ui.generator-engine`, `bundle` | `UiGenerator`: loads a UI model, filters it down to the `Application`s in scope, and executes Handlebars templates with SpringEL expressions in parallel over `CompletableFuture`. Owns layered template overrides, `.generator-ignore` handling, and checksum-based incremental generation with user-modification detection and obsolete-file cleanup. Each `UiGenerator` run is wrapped in `ModelCache.open(uiModel.getResourceSet())` (helper memoization scope). See change: JNG-6430 |
| `generator-maven-plugin` | `judo-ui-generator-maven-plugin`, `maven-plugin` | The build-time face of the engine: a `generate` goal bound to `generate-resources` that resolves the UI model artifact, scans the plugin classpath for `@TemplateHelper` and `@ContextAccessor` classes, loads property files, and delegates to `UiGenerator.generateToDirectory()`. This is what a frontend template project actually invokes. |
| `generator-maven-plugin-test` | `…generator-maven-plugin-test`, `jar` | Integration tests that run the plugin end-to-end against fixture templates, covering the override layering and checksum behaviour the engine unit tests cannot reach from inside. |
| `feature` | `…meta.ui.feature`, `eclipse-feature` | The installable Eclipse feature grouping the plugin so the metamodel is consumable from an IDE workspace. Pure descriptor module — no sources. |
| `site` | `…meta.ui.site`, `eclipse-repository` | Builds the P2 update site published for "Install New Software" and consumed as a P2 repository by downstream Tycho builds. |

## Build commands

Use the bundled Maven wrapper (`./mvnw`), never a repo-root `mvn`.

```bash
./mvnw clean install                          # Full build (all modules)
./mvnw clean install -DskipTests              # Skip tests
./mvnw clean test                             # Unit tests only
./mvnw clean verify                           # Including integration tests
./mvnw clean test -pl model-test              # Tests for a specific module
./mvnw clean test -pl model-test -Dtest=UiModelLoaderTest  # Single test class
```

**Code generation in Eclipse:** right-click `model/src/workflow/generateModel.mwe2`
→ Run As → MWE2 Workflow.

### Maven profiles

| Profile | Purpose |
|---------|---------|
| `modules` | Active by default (`skipModules != true`). Includes all nine submodules. Disable with `-DskipModules=true`. |
| `sign-artifacts` | GPG-sign all artifacts. |
| `release-dummy` | Deploy to `/tmp` for local testing. |
| `release-judong` | Deploy to JUDO Nexus (`nexus.judo.technology`). |
| `release-central` | Deploy to Maven Central via Sonatype OSSRH. |
| `generate-github-asciidoc-diagrams` | Generate documentation diagrams. |
| `update-source-code-license` | Update EPL-2.0 license headers. |

## Technology stack

- **Eclipse EMF** 2.38.0 (Common 2.41.0) — Ecore metamodel framework
- **Eclipse Tycho** 4.0.13 — Eclipse plugin / feature / P2 site builds
- **Xtext** 2.39.0 and **MWE2** 2.13.0 — code-generation workflow infrastructure
- **Epsilon** 2.8.0 — EVL constraint checking
- **OSGi** 7.0.0 — modular runtime
- **Spring Framework** 6.2.7 — SpEL expression evaluation inside the generator
- **Jackson** 2.17.2 — JSON processing
- **Lombok** 1.18.48 — boilerplate reduction, delombok for Javadoc (non-Tycho modules only)
- **Maven** 3.9.4+ (wrapper `./mvnw`), **JUnit Jupiter** 5.9.1, **Surefire** 3.5.1
- **Pax Exam** 4.13.5 + **Karaf** 4.4.7 — OSGi integration testing
- **JaCoCo** 0.8.16, **SonarQube** 3.9.1 — coverage and quality metrics

**JUDO ecosystem dependencies:** `hu.blackbelt.judo.generator:judo-generator-commons`
(shared generator utilities, the `@TemplateHelper` / `@ContextAccessor`
annotations), `hu.blackbelt.epsilon:epsilon-runtime-*`,
`hu.blackbelt.eclipse:emf-genmodel-generator` and its
`hu.blackbelt.judo.eclipse` variant, `hu.blackbelt.osgi.utils:osgi-api`,
`hu.blackbelt.judo.cli:judo-cli-api`.

## Architecture pointers

- `model/model/ui.ecore` — the metamodel and single source of truth for every UI type; `model/model/ui.genmodel` controls how EMF generates Java from it.
- `model/src/workflow/generateModel.mwe2` — MWE2 workflow orchestrating EMF code generation plus builder, helper and runtime-model generation into `model/src-gen/`.
- `model/src/main/epsilon/validations/` — the EVL constraint scripts, one per concern: `action.evl`, `actionDefinition.evl`, `actionGroup.evl`, `button.evl`, `column.evl`, `iconImage.evl`, `label.evl`, `link.evl`, `namedElement.evl`, `navigationItem.evl`, `pageDefinition.evl`, `tab.evl`, `table.evl`, `ui.evl`, `ui-plugin-validation.evl`. `UiValidator` executes them. `model/src/main/java/hu/blackbelt/judo/meta/ui/validation/` holds the Zeta (annotation-based Java) counterpart driven by `UiJavaValidator`.
- The root `pom.xml` is the parent POM: version and dependency management, plugin management, and every profile listed above.
- Test logging is driven by the repo-root `logback-test.xml`.
- `.mvn/extensions.xml` wires the `wagon-file` and `wagon-webdav-jackrabbit` extensions; `.mvn/jvm.config` sets the JVM options Maven runs under.
- [README.md](./README.md) — project overview, build instructions, architecture diagrams.
- [.github/CIFLOW.md](./.github/CIFLOW.md) — branching strategy, version numbering, GitHub Actions pipeline.
- [generator-maven-plugin/README.md](./generator-maven-plugin/README.md) — plugin configuration, template system, override mechanism.

## Development environment

**Required:** Java 21 JDK · Maven 3.9.4+ (or `./mvnw`) · BlackBelt Nexus
credentials in `~/.m2/settings.xml` — non-public dependencies do not resolve
without them.

**For Eclipse IDE development:** m2e, Epsilon and Modeling Tools plugins (or the
prebuilt JUDO Eclipse); XText, XTend, MWE and MWE2 features for running the
code-generation workflows.

## Git workflow

- **Main branch:** `develop`
- **Versioning:** `1.1.0-SNAPSHOT`; CI computes `1.1.0.YYYYMMDD_HHmmss_commitId_branchName` for development builds
- **Branching model:** GitFlow — `develop`, `feature/JNG-xxx_*`, `bugfix/JNG-xxx_*`, `support/JNG-xxx_*`, `hotfix/JNG-xxx_*`, `release/*`, `master`
- **Commit rule:** every commit must reference a JIRA ticket (`JNG-xxx`)
- **CI:** GitHub Actions on JDK 21 Zulu — builds on push to `develop` and on PRs to `develop` / `master` / `release/*` / `increment/*`

## Scope guard — invariants an edit must not break

1. **Never hand-edit `model/src-gen/`** — it is regenerated from `ui.ecore` + `ui.genmodel` by the MWE2 workflow on every build. Hand-written code belongs in `src/main/java/`.
2. **Tycho + Maven version duality is tooling-owned** — Maven `-SNAPSHOT` maps to Eclipse `.qualifier`; the Tycho versions plugin performs the translation. Never hand-sync them.
3. **Lombok cannot be used in Eclipse plugin modules** — Tycho does not support Lombok annotation processing; all model code there is EMF-generated.
4. **Template overrides are layered** — template URIs in the `generator-maven-plugin` configuration load in reverse order (last wins). A template can be replaced, decorated via `.override.hbs`, or excluded.
5. **Checksum tracking is load-bearing** — the generator engine tracks file checksums to drive incremental generation, detect user modifications, and clean up obsolete output. Breaking it silently overwrites user edits.
6. **Validation has exactly two homes** — Epsilon EVL scripts under `model/src/main/epsilon/validations/` (run by `UiValidator`) and Zeta annotation rules under `model/src/main/java/hu/blackbelt/judo/meta/ui/validation/rules/` (run by `UiJavaValidator`). A constraint added to one and not the other silently diverges the two paths; do not scatter equivalent checks anywhere else.
7. **`Ui-Models` manifest header is a contract** — `UiModelBundleTracker` discovers and registers `UiModel` instances from bundles carrying it. Downstream bundles depend on that header name.
8. **Nexus credentials required** — see Development environment.

## Code instructions

1. First think through the problem, read the codebase for relevant files.
2. Before you make any major changes, check in with me and I will verify the plan.
3. Please every step of the way just give me a high level explanation of what changes you made.
4. Make every task and code change you do as simple as possible. We want to avoid making any massive or complex changes. Every change should impact as little code as possible. Everything is about simplicity.
5. Maintain a documentation file that describes how the architecture of the app works inside and out.
6. Never speculate about code you have not opened. If the user references a specific file, you MUST read the file before answering. Make sure to investigate and read relevant files BEFORE answering questions about the codebase. Never make any claims about code before investigating unless you are certain of the correct answer - give grounded and hallucination-free answers.
7. For implementation use TDD (Test-Driven Development): write or update tests first to define the expected behaviour, verify they fail, then write the minimal implementation to make them pass.
8. Use DRY (Don't Repeat Yourself): extract reusable logic into separate classes, utilities, or components. If the same pattern appears in multiple places, refactor it into a shared helper.

<!-- dox-doctrine -->
## Documentation Update Protocol (WRITE discipline)

Per-directory `AGENTS.md` files form a tree. Each directory `AGENTS.md` is the
per-file record for the files in that directory. This module-root `AGENTS.md`
holds doctrine + architecture pointers only — never a per-file index.

**Keep the root lean.** This file loads into every agent turn — every byte costs
tokens on every turn. A verbose root file buries the rules the model must follow
(signal dilution) and measurably degrades adherence; a lean file keeps doctrine
salient. Default assumption: your update does NOT belong in the root — route it
by the table below.

**Route every doc update by kind:**

| Kind of update | Goes in |
|---|---|
| New file in a directory, or its per-file detail / change history | Nearest directory `AGENTS.md`. Add a `` | `<basename>` | <purpose> | `` row, path-alphabetical. |
| Data flow, protocol, architecture rationale | `docs/architecture.md` or a `docs/<topic>.md` |
| End-user / developer setup | `README.md` |
| Cross-cutting rule every agent needs every turn (rare) | this module-root `AGENTS.md` |

**Read before editing (chain walk).** Before editing a file, read the nearest
`AGENTS.md` chain root→leaf so you know the file's recorded purpose, contracts,
and change history. Do not edit blind.

**Update after editing (closeout pass).** After changing a file, update its row
in the nearest directory `AGENTS.md`: find the file's row, update its purpose in
place; if absent, add it in path-alphabetical order. New directory → scaffold
its `AGENTS.md`. One row per file. The purpose carries a one-line summary, key
exported symbols, contracts/invariants, and `See change: <id>` history.

**Row style (caveman).** Short declarative fragments. Drop articles. Subject →
verb → object, present tense. One fact per row. Prefer concrete tokens (paths,
symbols, env vars) over prose. Keep identifiers verbatim.

**Size rule — split an over-large directory `AGENTS.md` file-based.** pi
auto-injects a directory `AGENTS.md` on every turn when cwd sits at/below it, so
an over-large directory `AGENTS.md` is not supported. Split it file-based: a row
exceeding the length threshold promotes to a per-file `<File>.AGENTS.md`
sidecar carrying that file's full detail (including every `See change:`). The
sidecar is pull-only — its name is not `AGENTS.md`, so pi never auto-injects it
— yet it stays search-indexed (`agents` doc_type). The directory `AGENTS.md`
keeps a one-line summary plus a `→ see `<File>.AGENTS.md`` pointer. Rows within
the threshold stay verbatim (lossless).

## Finding docs (READ discipline)

`kb_*` tools are faster and cheaper than raw search — they return a one-line
purpose + key exports per file, not raw bytes. **This fires on the ACTION, not
the intent** — before you `grep`/`rg` for a symbol, `cat`/read a file to learn
what it does, or chase an import, the kb call goes first. It fires **even
mid-task when you already know the file**; knowing the file does not exempt you.
When your reflex is the left column, run the right column instead:

| You're about to… | Do this FIRST instead |
|---|---|
| `grep -rn "SymbolName" src/` — find where a fn / type / const lives | `kb_search --doc-type agents "SymbolName"` — tree indexes key exports per file |
| `grep -rn "feature\|topic" src/` — how does X work / where's X handled | `kb_search "feature topic"` |
| `cat` / read a file just to learn its purpose before editing | `kb agents <path>` — one-line purpose + exports + change history |
| chase imports / callers across files | `kb_neighbors <path\|heading>` |
| read one doc section in full | `kb_get <path> <section>` |

**Fall-through (explicit):** if the kb call returns nothing relevant, `rg` /
source read is allowed — then add the missing directory `AGENTS.md` row per the
WRITE discipline. kb does NOT replace grep; it goes first.


## What Changes

Changes specific to `judo-meta-ui` as part of the karaf45-jakarta-runtime feature.
See design.md and tasks.md for implementation details.
