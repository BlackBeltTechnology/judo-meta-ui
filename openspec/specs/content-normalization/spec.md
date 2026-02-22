# Content Normalization Specification

## Purpose
Defines the content normalization system that prevents unnecessary file regeneration when differences are limited to formatting (whitespace, import ordering, quote styles, trailing commas). Covers the normalizer registry pass-through in `UiGeneratorParameter`, default normalizer presets, and Biome formatting tolerance for TypeScript/JavaScript files.

## Requirements

### Requirement: Normalizer registry pass-through
The `UiGeneratorParameter` SHALL include an optional `normalizerRegistry` field of type `FileNormalizerRegistry`. The `UiGenerator.mapUiParameters()` method SHALL pass this field through to the underlying `GeneratorParameter`.

#### Scenario: Explicit normalizer registry provided
- **WHEN** a caller sets `normalizerRegistry` on `UiGeneratorParameter`
- **THEN** the same `FileNormalizerRegistry` instance SHALL be set on the `GeneratorParameter` built by `mapUiParameters()`

#### Scenario: No normalizer registry provided
- **WHEN** a caller does not set `normalizerRegistry` on `UiGeneratorParameter`
- **THEN** the field SHALL default to `null`
- **AND** `GeneratorParameter.getEffectiveNormalizerRegistry()` SHALL fall back to building a registry from `GeneratorModel`'s `normalizeContent` and `fileNormalizers` settings

### Requirement: Default normalizers enabled by default
When `normalizerRegistry` is null and the YAML descriptor does not explicitly disable normalization, the auto preset normalizers SHALL be active. This means checksum comparison uses normalized content for supported file types (java, ts, tsx, js, jsx, mjs, cjs, rust, go, python, xml, html, css, json).

#### Scenario: Default auto-preset normalization
- **WHEN** the YAML descriptor does not set `normalizeContent` or `fileNormalizers`
- **AND** `normalizerRegistry` is null on `UiGeneratorParameter`
- **THEN** `GeneratorModel` defaults SHALL apply (`normalizeContent: true`, `fileNormalizers: auto preset`)
- **AND** checksum comparison SHALL use normalized content for supported file types

#### Scenario: Normalization disabled via YAML
- **WHEN** the YAML descriptor sets `normalizeContent: false`
- **THEN** checksum comparison SHALL use raw file content without normalization

### Requirement: Whitespace-only changes do not trigger regeneration
When normalization is enabled, files whose content differs only in whitespace (extra spaces, tabs, blank lines) SHALL be considered identical for checksum purposes.

#### Scenario: Extra blank lines in generated file
- **WHEN** normalization is enabled (default)
- **AND** a generated `.java` file differs from the existing file only by extra blank lines
- **THEN** the generator SHALL NOT overwrite the existing file

#### Scenario: Import order changes do not trigger regeneration
- **WHEN** normalization is enabled (default)
- **AND** a generated `.java` or `.ts` file differs from the existing file only in import statement ordering
- **THEN** the generator SHALL NOT overwrite the existing file

#### Scenario: Meaningful content change triggers regeneration
- **WHEN** normalization is enabled (default)
- **AND** a generated file has actual code changes beyond whitespace and imports
- **THEN** the generator SHALL overwrite the existing file

### Requirement: Biome formatting tolerance for TS/JS files
The `ts` and `js` normalizer presets SHALL normalize quote style and trailing commas so that Biome-formatted files and generator-produced files compare as identical when only formatting differs.

#### Scenario: Quote style change does not trigger regeneration
- **WHEN** normalization is enabled (default)
- **AND** a generated `.ts` file uses double quotes (`"`)
- **AND** the existing file uses single quotes (`'`) due to Biome formatting
- **AND** no other meaningful content differs
- **THEN** the generator SHALL NOT overwrite the existing file

#### Scenario: Trailing comma change does not trigger regeneration
- **WHEN** normalization is enabled (default)
- **AND** a generated `.tsx` file does not have trailing commas
- **AND** the existing file has trailing commas added by Biome
- **AND** no other meaningful content differs
- **THEN** the generator SHALL NOT overwrite the existing file

#### Scenario: Combined Biome formatting does not trigger regeneration
- **WHEN** normalization is enabled (default)
- **AND** a generated `.ts` file differs from the existing file only in quote style, trailing commas, import ordering, and whitespace (all typical Biome changes)
- **THEN** the generator SHALL NOT overwrite the existing file

#### Scenario: Real code change in Biome-formatted file triggers regeneration
- **WHEN** normalization is enabled (default)
- **AND** a developer has added new logic to a Biome-formatted `.ts` file
- **AND** the generator produces updated content with different logic
- **THEN** the generator SHALL detect the meaningful change and protect the file (checksum mismatch)

### Requirement: Backward compatibility
Adding the `normalizerRegistry` field SHALL NOT change the behavior of existing configurations that do not use it.

#### Scenario: Existing configurations unchanged
- **WHEN** an existing Maven configuration does not set `normalizerRegistry`
- **AND** the YAML descriptor does not reference normalization fields
- **THEN** generation output SHALL be identical to the previous behavior
