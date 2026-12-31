# osgi-itest Specification

## Purpose
Provides OSGi integration tests that verify the `osgi` bundle activates correctly, registers services, and resolves packages within an Apache Karaf container using the PAX Exam test framework.

## Architecture
Tests run inside a PAX Exam provisioned Karaf 4.4.7 container. The test framework deploys the `osgi` bundle along with its dependencies and verifies that the OSGi runtime correctly resolves the bundle and its services.

## Requirements

### Requirement: Bundle Activation
The `hu.blackbelt.judo.meta.ui.osgi` bundle SHALL activate successfully in an Apache Karaf 4.5.1 container.

#### Scenario: Deploy and activate bundle
- **GIVEN** an Apache Karaf 4.5.1 container provisioned with all required dependencies
- **WHEN** the `hu.blackbelt.judo.meta.ui.osgi` bundle is deployed
- **THEN** the bundle reaches the ACTIVE state without errors

### Requirement: Service Registration Verification
The integration tests SHALL verify that `UiModelBundleTracker` correctly registers `UiModel` services when model bundles are present.

#### Scenario: Model service available after bundle start
- **GIVEN** the `osgi` bundle is active and a test bundle with `Ui-Models` header is deployed
- **WHEN** the container stabilizes
- **THEN** a `UiModel` OSGi service is available for lookup

### Requirement: Dependency Resolution
All required packages (EMF, OSGi utilities, Epsilon runtime, SLF4J) SHALL resolve correctly in the Karaf container.

#### Scenario: Package imports resolve
- **GIVEN** the `osgi` bundle's `Import-Package` declarations
- **WHEN** the bundle is deployed in Karaf
- **THEN** all package imports resolve without `ClassNotFoundException` or `NoClassDefFoundError`
