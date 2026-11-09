# AGENTS.md — `model-test/src/test/java/hu/blackbelt/judo/meta/ui/runtime`

UI model runtime + validation tests.

| File | Purpose |
|---|---|
| `PageContainerElementsEquivalenceTest.java` | `PageContainerElements` vs former genmodel bodies (copied in test) on `../generator-maven-plugin-test/src/test/resources/*-ui.model` (+ React itest models when `../../../template/judo-ui-react-template` is a sibling checkout): same elements, same FQName order, every Application and PageContainer. See change: page-container-derived-lists (JNG-6430) |
| `UiValidationTest.java` | Rule tests; most run on EVL and JAVA (`ValidatorType`), incl. the FAB rules. See change: jng-6266-zeta-port. |
| `UiValidatorJavaFallbackTest.java` | `UiValidator.validateUiInJava` reports errors, matches expectations, honours `ignoreRootElementValidation`. See change: jng-6266-zeta-port. |
