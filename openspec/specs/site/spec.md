# site Specification

## Purpose
Produces an Eclipse P2 update site that aggregates the UI metamodel feature and its dependencies into a single installable repository, publishable as a ZIP or hosted URL.

## Architecture
This module uses Tycho's `eclipse-repository` packaging to produce a P2 repository. The category definition lists the features to include and references required P2 repositories for dependency resolution. Version-specific JUDO update site URLs are embedded and updated via Maven profiles.

## Requirements

### Requirement: P2 Repository Generation
The module SHALL produce a valid P2 update site containing the UI metamodel feature.

#### Scenario: Build generates P2 site
- **GIVEN** the `feature` module has been built
- **WHEN** `mvn package` is executed on the `site` module
- **THEN** a P2 repository (ZIP artifact) is produced containing all required plugins and features

### Requirement: Eclipse Installation
The produced P2 site SHALL be installable into Eclipse via "Install New Software".

#### Scenario: Install from ZIP
- **GIVEN** the P2 site ZIP artifact
- **WHEN** a user adds it as an archive in Eclipse's "Install New Software" dialog
- **THEN** the UI metamodel feature and its editor are available for installation

#### Scenario: Install from URL
- **GIVEN** the P2 site published at a URL (e.g., GitHub Release)
- **WHEN** a user adds the URL in Eclipse's "Install New Software" dialog
- **THEN** the UI metamodel feature is discoverable and installable
