# Template Enhancements Specification

## Purpose
Defines additional template configuration capabilities for the YAML generator descriptor, including conditional generation, inline template content, template base URI resolution, and checksum ignore file support.

## Requirements

### Requirement: Conditional generation via conditionExpression
Each template entry in the YAML descriptor SHALL support a `conditionExpression` field containing a SpringEL expression that returns a boolean. When the expression evaluates to `false`, the template SHALL not generate output.

#### Scenario: Condition evaluates to true
- **WHEN** a template entry has `conditionExpression: "#application.name != 'admin'"`
- **AND** the current application name is not `admin`
- **THEN** the template SHALL generate output normally

#### Scenario: Condition evaluates to false
- **WHEN** a template entry has `conditionExpression: "#application.name != 'admin'"`
- **AND** the current application name is `admin`
- **THEN** the template SHALL NOT generate any output file

#### Scenario: No condition expression
- **WHEN** a template entry does not set `conditionExpression`
- **THEN** the template SHALL always generate output (existing behavior)

### Requirement: Inline template content
Each template entry in the YAML descriptor SHALL support a `template` field as an alternative to `templateName`. When `template` is set, its value SHALL be used as the Handlebars template content directly, without loading from a file.

#### Scenario: Inline template used
- **WHEN** a template entry sets `template: "{{application.name}}"`
- **AND** does not set `templateName`
- **THEN** the generator SHALL use the inline content as the Handlebars template

#### Scenario: templateName takes precedence
- **WHEN** a template entry sets both `template` and `templateName`
- **THEN** `templateName` SHALL take precedence and the file-based template SHALL be used

### Requirement: Template base URI
Each template entry in the YAML descriptor SHALL support a `templateBaseUri` field that provides a base URI for resolving the template file path.

#### Scenario: Template resolved with base URI
- **WHEN** a template entry sets `templateBaseUri: "custom/base"`
- **AND** sets `templateName: "component.hbs"`
- **THEN** the template SHALL be resolved relative to the base URI

### Requirement: Checksum ignore file
The generator SHALL support a `.generator-checksum-ignore` file using glob patterns (same format as `.gitignore`). Files matching patterns in this file SHALL be excluded from checksum validation during regeneration.

#### Scenario: File matches checksum ignore pattern
- **WHEN** `.generator-checksum-ignore` contains `*.config`
- **AND** a generated file `app.config` exists
- **THEN** the generator SHALL skip checksum validation for `app.config`
- **AND** the file SHALL always be regenerated regardless of content changes

#### Scenario: No checksum ignore file
- **WHEN** no `.generator-checksum-ignore` file exists
- **THEN** all generated files SHALL be subject to normal checksum validation
