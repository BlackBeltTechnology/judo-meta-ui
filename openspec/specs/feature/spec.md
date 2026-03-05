# feature Specification

## Purpose
Defines an Eclipse P2 feature that packages the UI metamodel plugin for installation into Eclipse IDE environments.

## Architecture
This module uses Tycho's `eclipse-feature` packaging to create a P2 feature descriptor that references the `model` Eclipse plugin and declares required dependencies on other P2 features (EMF, Epsilon, JUDO EPP).

## Requirements

### Requirement: P2 Feature Packaging
The module SHALL produce a valid Eclipse P2 feature containing the UI metamodel plugin.

#### Scenario: Build produces installable feature
- **GIVEN** the `model` module has been built as an eclipse-plugin
- **WHEN** `mvn package` is executed on the `feature` module
- **THEN** a P2 feature artifact is produced that includes the `hu.blackbelt.judo.meta.ui.model` plugin

### Requirement: Dependency Declaration
The feature SHALL declare dependencies on required Eclipse features (EMF, Epsilon runtime, JUDO genmodel generators).

#### Scenario: Feature includes required dependencies
- **GIVEN** the feature descriptor (`feature.xml`)
- **WHEN** the feature is installed into Eclipse
- **THEN** all required features are resolved from configured P2 repositories
