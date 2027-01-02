# AGENTS.md — `model-test/src/test/java/hu/blackbelt/judo/meta/ui/runtime`

UI model runtime + validation tests.

| File | Purpose |
|---|---|
| `PageContainerElementsEquivalenceTest.java` | `PageContainerElements` vs former genmodel bodies (copied in test) on `../generator-maven-plugin-test/src/test/resources/*-ui.model` (+ React itest models when `../../../template/judo-ui-react-template` is a sibling checkout): same elements, same FQName order, every Application and PageContainer. See change: page-container-derived-lists (JNG-6430) |
| `UiExecutionContextTest.java` | Smoke test: `uiModelResourceSupportBuilder()` builds an empty `UiModelResourceSupport` for a `urn:` URI. Passes when nothing throws; no assertions. |
| `UiModelCacheAdapterRaceTest.java` | Cache expires while another thread reads adapters or changes the UI model: same adapter instance stays, no failed cache creation, no leftover adapter. Rounds: `-DuiModelCacheRaceRounds`. See change: JNG-6463. |
| `UiModelCacheTest.java` | `UiModelCache` tests on a small two-page model: one instance per `ResourceSet`, cached type lookups, clear on model change, concurrent reads, null input. `getRelatedDialogs` / `skipSelf` content is not asserted, only non-null and same instance. |
| `UiModelGenerator.java` | Builds synthetic valid UI models for the performance tests: `new UiModelGenerator(ModelSize).generate()`, sizes `SMALL` (1000) to `RACKINSPECT_LIKE` (22000 target elements). Creates pages, buttons, tables, tabs and navigation, but no `Action` or `ActionDefinition`. |
| `UiModelLoaderTest.java` | `@Disabled`. Loads `target/test-classes/model/northwind-ui.model` with `UiModel.loadUiModel` and logs every element; asserts nothing. |
| `UiUtilTest.java` | `testGetTables`: `PageContainer.getTables()` finds tables at every depth of nested `Flex` containers, on a model that also passes `UiValidator.validateUi`. `printElement` prints a layout tree for debugging and is not called. |
| `UiValidationEquivalenceTest.java` | EVL vs Zeta on a `RACKINSPECT_LIKE` model from `UiModelGenerator`: same set of failed constraint names (elements and counts not compared), and Zeta faster on average. Runs only with `-DrunPerformanceTests=true`. |
| `UiValidationPerformanceTest.java` | EVL vs Zeta benchmark on all four `UiModelGenerator.ModelSize` values: 3 warmup + 5 measured runs, same error constraint names, Zeta at least 2x faster (`MINIMUM_SPEEDUP_FACTOR`). Runs only with `-DrunPerformanceTests=true`. |
| `UiValidationTest.java` | Rule tests; most run on EVL and JAVA (`ValidatorType`), incl. the FAB rules. See change: jng-6266-zeta-port. |
| `UiValidatorJavaFallbackTest.java` | `UiValidator.validateUiInJava` reports errors, matches expectations, honours `ignoreRootElementValidation`. See change: jng-6266-zeta-port. |
