# AGENTS.md — `model/src/main/java/hu/blackbelt/judo/meta/ui/runtime`

UI model runtime: load/save, validation entry points.

| File | Purpose |
|---|---|
| `UiValidator.java` | `validateUi(...)` runs `UiEpsilonValidatorExecutor` when Epsilon is on the classpath, else `validateUiInJava`. `validateUiInJava(log, model, expErr, expWarn[, ignoreRootElementValidation])` runs `UiJavaValidator` (was a no-op comparing empty lists); wraps `UiJavaValidationException` in `UiValidationException`. See change: jng-6266-zeta-port. |
