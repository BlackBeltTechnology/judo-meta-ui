# AGENTS.md — `osgi/src/main/java/hu/blackbelt/judo/meta/ui/osgi`

OSGi extender for UI models. Loads models from bundles that declare a `Ui-Models` header.

| File | Purpose |
| --- | --- |
| `UiModelBundleTracker.java` | Registers UI model services from `Ui-Models` header entries (params `name`, `file`). Only `IOException` and `UiModel.UiValidationException` are caught. A missing `file` param is passed to `getEntry` unchecked; a runtime exception from there is not caught. |
