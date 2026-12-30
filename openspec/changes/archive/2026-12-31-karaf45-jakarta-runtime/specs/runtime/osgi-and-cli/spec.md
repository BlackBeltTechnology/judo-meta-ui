## MODIFIED Requirements

### Requirement: OSGi Integration Testing

Integration tests SHALL use Apache Karaf 4.5.1, Pax Exam, and JUnit 4. Tests SHALL provision bundles with TinyBundles containing model files and Ui-Models manifest headers.

#### Scenario: Integration test loads model in Karaf

**Given** a Pax Exam test class with `@RunWith(PaxExam.class)` and a `@Configuration` method provisioning a TinyBundle with `Ui-Models` header and model file
**When** the test runs in the Karaf container
**Then** the `@Inject UiModel uiModel` field is populated with the loaded model
**And** `uiModel.getResourceSet()` is not null
