## Context

Part of feature: **karaf45-jakarta-runtime**

## Upstream Changes

## Upstream Module Changes

### cxf-jaxrs-application-manager

**API Surface:**

- `src/main/java/hu/blackbelt/jaxrs/CxfServerManager.java: public void startApplication(final Long applicationId, final Application application, final Bundle registeringBundle, final List<Object> providers)`

- `src/main/java/hu/blackbelt/jaxrs/osgi/BundleDelegatingClassLoader.java: public class BundleDelegatingClassLoader extends ClassLoader`

- `src/main/java/hu/blackbelt/jaxrs/osgi/BundleDelegatingClassLoader.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/BundleDelegatingClassLoader.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/BundleDelegatingClassLoader.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/BundleDelegatingClassLoader.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/BundleDelegatingClassLoader.java: public Bundle getBundle()`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CXFExtensionBundleListener.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CXFExtensionBundleListener.java: public void bundleChanged(BundleEvent event)`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CXFExtensionBundleListener.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CXFExtensionBundleListener.java: public Object load(ClassLoader cl, Bus b)`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CXFExtensionBundleListener.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CXFExtensionBundleListener.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CXFExtensionBundleListener.java: public Extension cloneNoObject()`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CxfOsgiActivator.java: public class CxfOsgiActivator implements BundleActivator`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CxfOsgiActivator.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CxfOsgiActivator.java: public void start(BundleContext context)`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CxfOsgiActivator.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CxfOsgiActivator.java: public void stop(BundleContext context)`

- `src/main/java/hu/blackbelt/jaxrs/osgi/HttpServiceTrackerCust.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/HttpServiceTrackerCust.java: public void removedService(ServiceReference<HttpService> reference, HttpService service)`

- `src/main/java/hu/blackbelt/jaxrs/osgi/HttpServiceTrackerCust.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/HttpServiceTrackerCust.java: public void modifiedService(ServiceReference<HttpService> reference, HttpService service)`

- `src/main/java/hu/blackbelt/jaxrs/osgi/HttpServiceTrackerCust.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/HttpServiceTrackerCust.java: public HttpService addingService(ServiceReference<HttpService> reference)`

- `src/main/java/hu/blackbelt/jaxrs/osgi/ServletExporter.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/ServletExporter.java: public void updated(Dictionary properties) throws ConfigurationException`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: public class CxfServerManagerTest`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: public void setUp() throws Exception`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: @Override`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: public Bus getBus()`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: public void tearDown()`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: public void usesBundleThatRegisteredTheApplication()`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: public void usesBundleOfApplicationClassWhenServiceIsAlreadyUnregistered()`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: public void keepsBundleOnRestart()`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: @Override`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: @Override`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: public Map<String, Object> getProperties()`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: public String get()`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: @Override`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: public Bundle getBundle()`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: @Override`


**Files changed:** 27

- `AGENTS.md`

- `CHANGELOG.md`

- `README.md`

- `examples/echo/Echo.java`

- `llms.txt`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `.../specs/application-management/spec.md`

- `.../specs/cxf-server/spec.md`

- `.../specs/providers/spec.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `pom.xml`

- `.../hu/blackbelt/jaxrs/ApplicationManager.java`

- `.../java/hu/blackbelt/jaxrs/ApplicationStore.java`

- `.../java/hu/blackbelt/jaxrs/CxfServerManager.java`

- `.../java/hu/blackbelt/jaxrs/ServerManager.java`

- `.../hu/blackbelt/jaxrs/SharedProviderStore.java`

- `.../jaxrs/application/BasicApplication.java`

- `.../jaxrs/osgi/BundleDelegatingClassLoader.java`


### karaf-features


**Files changed:** 20

- `AGENTS.md`

- `karaf-features-apache-arrow/pom.xml`

- `.../src/main/feature/feature.xml`

- `karaf-features-common/pom.xml`

- `karaf-features-common/src/main/feature/feature.xml`

- `karaf-features-eclipse-emf/pom.xml`

- `karaf-features-google/pom.xml`

- `karaf-features-google/src/main/feature/feature.xml`

- `karaf-features-jackson/pom.xml`

- `.../src/main/feature/feature.xml`

- `karaf-features-jasperreports/pom.xml`

- `karaf-features-jxls/pom.xml`

- `.../src/main/feature/feature.xml`

- `karaf-features-xdocreport/pom.xml`

- `.../src/main/feature/feature.xml`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `pom.xml`


### mapper


**Files changed:** 10

- `AGENTS.md`

- `README.md`

- `.../blackbelt/mapper/itest/CoercerServiceTest.java`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `.../karaf45-jakarta-runtime/specs/features/spec.md`

- `.../specs/mapper-itest/spec.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `pom.xml`


### openapi-generator-cxf-jaxrs-client-osgi-ds

**API Surface:**

- `src/test/java/hu/blackbelt/openapi/JakartaOutputTest.java: public class JakartaOutputTest`

- `src/test/java/hu/blackbelt/openapi/JakartaOutputTest.java: public static final TemporaryFolder OUTPUT = new TemporaryFolder()`

- `src/test/java/hu/blackbelt/openapi/JakartaOutputTest.java: public static void generate()`

- `src/test/java/hu/blackbelt/openapi/JakartaOutputTest.java: public void generatedFilesDoNotUseOldApis()`

- `src/test/java/hu/blackbelt/openapi/JakartaOutputTest.java: public void generatedCodeUsesJakarta()`

- `src/test/java/hu/blackbelt/openapi/JakartaOutputTest.java: public void generatedPomTargetsCxf4()`


**Files changed:** 17

- `AGENTS.md`

- `README.md`

- `llms.txt`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `.../karaf45-jakarta-runtime/specs/codegen/spec.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `pom.xml`

- `.../codegen/JavaCXFClientOsgiDsCodegen.java`

- `.../resources/JavaJaxRS/cxf/osgi/ds/api.mustache`

- `.../JavaJaxRS/cxf/osgi/ds/api_test.mustache`

- `.../resources/JavaJaxRS/cxf/osgi/ds/model.mustache`

- `.../cxf/osgi/ds/modelServiceActivator.mustache`

- `.../resources/JavaJaxRS/cxf/osgi/ds/pojo.mustache`

- `.../resources/JavaJaxRS/cxf/osgi/ds/pom.mustache`

- `.../hu/blackbelt/openapi/JakartaOutputTest.java`


### osgi-asciidoc-converter


**Files changed:** 8

- `AGENTS.md`

- `llms.txt`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `.../karaf45-jakarta-runtime/specs/itest/spec.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `pom.xml`


### osgi-configuration-mapper

**API Surface:**

- `src/test/java/hu/blackbelt/configuration/mapper/DefaultTemplatedConfigSetTest.java: public void init() throws IOException, InvalidSyntaxException, InterruptedException`


**Files changed:** 12

- `AGENTS.md`

- `CONTRIBUTING.md`

- `README.md`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `.../specs/configuration-mapper/spec.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `pom.xml`

- `src/main/bindings/SkipElementProperties.xjc`

- `.../OsgiTemplatedConfigurationSetHandler.java`

- `.../mapper/DefaultTemplatedConfigSetTest.java`


### java-embedded-compiler


**Files changed:** 22

- `AGENTS.md`

- `CONTRIBUTING.md`

- `README.md`

- `java-embedded-compiler-ecj/pom.xml`

- `.../compiler/ecj/EclipseCompilerUtilTest.java`

- `.../rest/northwind/services/CategoryInfo.java`

- `.../rest/northwind/services/CategoryInfo.java`

- `.../src/test/resources/jakarta.ws.rs-api-4.0.0.jar`

- `.../src/test/resources/javax.ws.rs-api-2.1.1.jar`

- `java-embedded-compiler-jdt/pom.xml`

- `.../api/filemanager/JdtCompilerUtilTest.java`

- `.../rest/northwind/services/CategoryInfo.java`

- `.../rest/northwind/services/CategoryInfo.java`

- `.../src/test/resources/jakarta.ws.rs-api-4.0.0.jar`

- `.../src/test/resources/javax.ws.rs-api-2.1.1.jar`

- `llms.txt`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `.../specs/integration-tests/spec.md`


### osgi-email


**Files changed:** 14

- `AGENTS.md`

- `README.md`

- `llms.txt`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `.../specs/integration-tests/spec.md`

- `.../specs/karaf-features/spec.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `osgi-email-itest/pom.xml`

- `.../src/test/resources/test-features.xml`

- `osgi-email-karaf-features/pom.xml`

- `.../src/main/feature/feature.xml`

- `pom.xml`


### judo-meta-jql


**Files changed:** 8

- `AGENTS.md`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `.../specs/osgi-itest/spec.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `osgi-itest/src/test/resources/test-features.xml`

- `pom.xml`


### judo-meta-jsl


**Files changed:** 7

- `AGENTS.md`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `osgi-itest/src/test/resources/test-features.xml`

- `pom.xml`


### judo-zeta


**Files changed:** 12

- `AGENTS.md`

- `README.md`

- `docs/validation/architecture/overview.md`

- `docs/validation/reference/troubleshooting.md`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `.../java/hu/blackbelt/judo/zeta/itest/AGENTS.md`

- `osgi-itest/src/test/resources/AGENTS.md`

- `osgi-itest/src/test/resources/test-features.xml`

- `pom.xml`


### osgi-filestore

**API Surface:**

- `filestore-servlet/src/main/java/hu/blackbelt/osgi/filestore/servlet/JakartaUploadContext.java: @Override`

- `filestore-servlet/src/main/java/hu/blackbelt/osgi/filestore/servlet/JakartaUploadContext.java: public String getCharacterEncoding()`

- `filestore-servlet/src/main/java/hu/blackbelt/osgi/filestore/servlet/JakartaUploadContext.java: @Override`

- `filestore-servlet/src/main/java/hu/blackbelt/osgi/filestore/servlet/JakartaUploadContext.java: public String getContentType()`

- `filestore-servlet/src/main/java/hu/blackbelt/osgi/filestore/servlet/JakartaUploadContext.java: @Override`

- `filestore-servlet/src/main/java/hu/blackbelt/osgi/filestore/servlet/JakartaUploadContext.java: public int getContentLength()`

- `filestore-servlet/src/main/java/hu/blackbelt/osgi/filestore/servlet/JakartaUploadContext.java: @Override`

- `filestore-servlet/src/main/java/hu/blackbelt/osgi/filestore/servlet/JakartaUploadContext.java: public long contentLength()`

- `filestore-servlet/src/main/java/hu/blackbelt/osgi/filestore/servlet/JakartaUploadContext.java: @Override`

- `filestore-servlet/src/main/java/hu/blackbelt/osgi/filestore/servlet/JakartaUploadContext.java: public InputStream getInputStream() throws IOException`

- `filestore-servlet/src/test/java/hu/blackbelt/osgi/filestore/servlet/MultipartLimitsTest.java: @Override`

- `filestore-servlet/src/test/java/hu/blackbelt/osgi/filestore/servlet/MultipartLimitsTest.java: public boolean isFinished()`

- `filestore-servlet/src/test/java/hu/blackbelt/osgi/filestore/servlet/MultipartLimitsTest.java: @Override`

- `filestore-servlet/src/test/java/hu/blackbelt/osgi/filestore/servlet/MultipartLimitsTest.java: public boolean isReady()`

- `filestore-servlet/src/test/java/hu/blackbelt/osgi/filestore/servlet/MultipartLimitsTest.java: @Override`

- `filestore-servlet/src/test/java/hu/blackbelt/osgi/filestore/servlet/MultipartLimitsTest.java: public void setReadListener(final ReadListener listener)`


**Files changed:** 25

- `AGENTS.md`

- `filestore-itest/pom.xml`

- `.../osgi/filestore/itest/FilestoreTest.java`

- `filestore-servlet/pom.xml`

- `.../hu/blackbelt/osgi/filestore/servlet/AGENTS.md`

- `.../filestore/servlet/AbstractUploadListener.java`

- `.../osgi/filestore/servlet/DownloadServlet.java`

- `.../filestore/servlet/JakartaUploadContext.java`

- `.../osgi/filestore/servlet/UploadAction.java`

- `.../osgi/filestore/servlet/UploadListener.java`

- `.../osgi/filestore/servlet/UploadServlet.java`

- `.../osgi/filestore/servlet/UploadUtils.java`

- `.../filestore/servlet/utils/CorsProcessor.java`

- `.../osgi/filestore/servlet/BlankTokenTest.java`

- `.../filestore/servlet/MultipartLimitsTest.java`

- `.../servlet/ServletConfigurationWarningTest.java`

- `.../osgi/filestore/servlet/WithoutOsgiTest.java`

- `.../filestore/servlet/utils/CorsProcessorTest.java`

- `llms.txt`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`



## Module: judo-meta-ui

### Module Architecture (from AGENTS.md)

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


## Design

## Context

The largest and riskiest step of the Java 25 work. It is done on Java 21, so that it can be released and used on its own.

## Goals / Non-Goals

**Goals:** the same application behaviour on Karaf 4.5, proven by the same tests.
**Non-Goals:** supporting `javax` and `jakarta` applications in one container.

## Decisions

**D1 One coordinated branch.** All modules move on one feature branch in rank order. Merging half of it would leave `develop` without a working platform. Pull requests merge upstream first, in one session.

**D2 Mechanical conversion first.** One commit per module contains only the scripted package change. Manual fixes follow in separate commits, so that reviewers can skip the first one. The script is `convert-jakarta.py`. Run on all 39 modules on 2026-12-30 it left two places for a manual change, and a second run changed nothing. It also removes the CXF features from `test-features.xml`: the tests of the model modules install them without need, and do not start on Karaf 4.5 with them.

**D3 Convert three APIs only.** `javax.ws.rs`, `javax.servlet` and `javax.xml.bind` become `jakarta`. The trial ran with everything else on `javax`: `annotation`, `inject`, `mail`, `json`, `validation`, `transaction`. OSGi `Import-Package` ranges, SCR descriptors, `feature.xml` files, templates (`*.hbs`) and string literals are converted too.

**D4 Old JAXB for libraries.** A library that needs `javax.xml.bind` gets it from the ServiceMix bundles, as in the trial. docx4j is the known open case (finding F13).

**D5 No maintenance of the old line.** Decided by Robert Csakany on 2026-12-30: no support for the old Karaf, so there are no maintenance branches. Published `javax` releases stay available, but get no fixes. Because of that, `develop` must stay releasable until all pull requests are ready: they are merged together, and the last release before the merge is named in the migration guide. The 18 modules whose published result changes get the next major version. The 20 script-only modules and `judo-meta-jsl` change only their tests and keep their version, because a new major version of a model would force everything that uses it to be rebuilt.

**D6 JNG-6488 step 3 comes first.** Guice 6 and Guava 33 change the same Karaf features. JNG-6488 is done.

**D7 One variant.** Only the Jakarta variant is published, no `javax` twin per release. `guice-cxf` and `guice-jetty` move to CXF 4 and Jetty 12 together with the rest, coordinated with `standalone-guice-runtime`, which is developed at the same time.

**D9 What the script alone is enough for.** Tried on JDK 21 with the published versions of the other modules: 20 modules build and pass their tests after the script. In 17 of them the log confirms Karaf 4.5.1. `judo-meta-query` and `mapper` pass, but keep no Karaf log. `judo-rdbms-schema` has no test in Karaf. `osgi-email`, `judo-tatami` and `judo-meta-jsl` need more, see their module tasks.

**D10 CXF features belong to `karaf-features`.** All other feature files for third-party libraries are there. The repository is `mvn:hu.blackbelt.karaf.features/apache-cxf-features/${karaf-features-version}/xml/features`; it replaces `mvn:org.apache.cxf.karaf/apache-cxf/...` and needs `jackson-features` next to it. The feature names stay the same, but only the ones JUDO uses exist.

**D11 Branch versions.** The local build uses the snapshots of the other modules, but CI uses the versions in `pom.xml`. After each group of ranks, the `<name>-version` properties of the next modules are set to the versions published from this branch (`..._feature_JNG_6548_Karaf45Jakarta`). Otherwise their CI runs with the old `develop` versions and fails. The release after the merge replaces them.

**D8 Known start problem.** Starts of Northwind sometimes stall, also on Karaf 4.4 (JNG-6526). A stalled start is repeated and counted, not treated as a failure of this change.

## Risks / Trade-offs

- Spring stays on 5.3, which gets no free updates any more. Spring 6 needs Jakarta transactions, but Pax TransX is still `javax`.
- PostgreSQL, the reference projects, frontends and performance were not part of the trial.
- Missing `Import-Package` changes only show at runtime. Integration tests must start every feature, not only compile.
- 39 modules on one branch drift from `develop`. The branch should be short-lived.

## Batch run

JDK 21. Expect stops: this change is not mechanical everywhere.

