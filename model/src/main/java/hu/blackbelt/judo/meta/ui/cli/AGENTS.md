# AGENTS.md — `model/src/main/java/hu/blackbelt/judo/meta/ui/cli`

CLI integration for UI models: FQN resolution and model validation.

| File | Purpose |
| --- | --- |
| `UiFqnResolverImpl.java` | `FqnResolver` for `ui`. `resolve`, `getFqn`, `findByPattern` delegate to a cache and return empty when no cache is bound. `computeFqn` special-cases `Application` (name), `MimeType` (`type/subType`), `Theme` (`<app>::Theme`) and `Frame` (`<container>::Frame`). |
| `UiValidatorImpl.java` | `ModelValidator` with type `ui`. `validate` throws `IllegalArgumentException` for non-`UiModel` input. Runs `UiEpsilonValidatorExecutor` and wraps failures in `CliValidationException`. |
