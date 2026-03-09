# generator-maven-plugin-test Specification

## Purpose
Provides integration tests for the `generator-maven-plugin`, verifying that the Maven plugin goals (`generate`, `clean`, `checksum`) work correctly in a real Maven build context.

## Architecture
Tests exercise the Maven plugin by running generation against test UI models and template packages, then verifying the output files, checksums, and cleanup behavior.

## Requirements

### Requirement: End-to-End Generation Test
The integration tests SHALL verify that the `generate` goal produces correct output from a test UI model and template package.

#### Scenario: Generate from test model
- **GIVEN** a test UI model artifact and template package configured in the test POM
- **WHEN** the `generate` goal is executed
- **THEN** generated files appear in the target directory matching expected template output

### Requirement: Template Override Test
The integration tests SHALL verify that layered template overrides work correctly through the Maven plugin.

#### Scenario: Override replaces base template
- **GIVEN** a base template package and an override package with a matching template `name`
- **WHEN** the `generate` goal executes with both URIs configured
- **THEN** the override template's output is used instead of the base template's output

### Requirement: Checksum Validation Test
The integration tests SHALL verify that checksum-based incremental generation preserves user-modified files.

#### Scenario: User-modified file preserved
- **GIVEN** a previously generated file whose content has been manually changed
- **WHEN** the `generate` goal runs again with `validateChecksum = true`
- **THEN** the user-modified file is not overwritten
