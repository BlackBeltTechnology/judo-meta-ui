# AGENTS.md — `model-test/src/test/java/hu/blackbelt/judo/meta/ui/runtime`

UI model runtime + validation tests.

| File | Purpose |
|---|---|
| `UiValidationTest.java` | Rule tests; most run on EVL and JAVA (`ValidatorType`), incl. the FAB rules. See change: jng-6266-zeta-port. |
| `UiValidatorJavaFallbackTest.java` | `UiValidator.validateUiInJava` reports errors, matches expectations, honours `ignoreRootElementValidation`. See change: jng-6266-zeta-port. |
