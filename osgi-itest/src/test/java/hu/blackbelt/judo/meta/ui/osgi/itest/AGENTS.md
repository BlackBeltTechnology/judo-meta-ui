# AGENTS.md — `osgi-itest/src/test/java/hu/blackbelt/judo/meta/ui/osgi/itest`

Pax Exam OSGi integration tests for the UI bundle, run in Karaf.

| File | Purpose |
| --- | --- |
| `KarafFeatureProvider.java` | Pax Exam helper for Karaf 4.3.3 with the same helper set as the JCL copy: `karafConfig`, `getOsgiService`, `getFreePort`, `sleepOrTimeout`. `getFreePort` releases its socket before the port is used. |
| `UiModelLoadITest.java` | Pax Exam test. `config()` installs `ui.osgi`; `getProvisonModelBundle()` sets `Ui-Models` to `name=<model>;file=model/<model>-ui.model`. `testModelValidation` validates that model. |
