# AGENTS.md — `model/src/main/java/hu/blackbelt/judo/meta/ui/runtime`

UI model runtime: load/save, validation entry points.

| File | Purpose |
|---|---|
| `PageContainerElements.java` | Derived element lists called from `ui.genmodel` bodies. `ofContainer(pc, type)` walks only `pc.eAllContents()` (exact-class match, `getPageContainer()==pc`, only for containers in `Application.pageContainers`); `ofApplication(app, type)`; `allActionDefinitions(pc)` (buttons once). Stable sort by once-computed FQName. Was app-wide scan per call (quadratic, rackinspect ui-react 23 s → 2.5 s). See change: page-container-derived-lists (JNG-6430) |
| `UiValidator.java` | `validateUi(...)` runs `UiEpsilonValidatorExecutor` when Epsilon is on the classpath, else `validateUiInJava`. `validateUiInJava(log, model, expErr, expWarn[, ignoreRootElementValidation])` runs `UiJavaValidator` (was a no-op comparing empty lists); wraps `UiJavaValidationException` in `UiValidationException`. See change: jng-6266-zeta-port. |
