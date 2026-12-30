## MODIFIED Requirements

### Requirement: Bundle Activation
The `hu.blackbelt.judo.meta.ui.osgi` bundle SHALL activate successfully in an Apache Karaf 4.5.1 container.

#### Scenario: Deploy and activate bundle
- **GIVEN** an Apache Karaf 4.5.1 container provisioned with all required dependencies
- **WHEN** the `hu.blackbelt.judo.meta.ui.osgi` bundle is deployed
- **THEN** the bundle reaches the ACTIVE state without errors
