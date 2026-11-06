# AGENTS.md — `model/src/main/java/hu/blackbelt/judo/meta/ui/validation`

Zeta Java port of the UI EVL validation (`model/src/main/epsilon/validations`). Rules in `rules/`.

| File | Purpose |
|---|---|
| `UiJavaValidator.java` | Registers rule + extension classes, runs sequential `ValidationExecutor`. `validate(log, model[, ignoreRootElementValidation])` sets context attribute `ignoreRootElementValidation`; `validateUi(...)` matches expected errors/warnings (EVL semantics). See change: jng-6266-zeta-port. |
