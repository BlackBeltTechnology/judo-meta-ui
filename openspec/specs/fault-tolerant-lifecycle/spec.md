# Fault-Tolerant Lifecycle Specification

## Purpose
Defines the recommended Maven lifecycle ordering for UI generator consumer projects that ensures checksums are always calculated on formatted content, build failures do not corrupt checksums, and `resetChecksum` is unnecessary.

## Requirements

### Requirement: Checksum calculation after formatting
The recommended Maven lifecycle SHALL calculate checksums after code formatting so that stored checksums always reflect the final formatted file content.

#### Scenario: Checksums match after Biome formatting
- **WHEN** the generator runs in `generate-sources`
- **AND** Biome formatting runs in `process-sources`
- **AND** checksum calculation runs in `process-sources` after formatting
- **THEN** stored checksums SHALL match the Biome-formatted file content
- **AND** the next build SHALL not produce false checksum mismatches

#### Scenario: Build failure does not corrupt checksums
- **WHEN** `pnpm build` fails in `compile` phase due to a TypeScript error
- **AND** formatting and checksum calculation already completed in `process-sources`
- **THEN** checksums SHALL remain consistent with the formatted files
- **AND** the next build SHALL proceed without checksum errors

### Requirement: Format with errors tolerance
The generated `biome.json` SHALL set `formatWithErrors: true` so that Biome formatting never fails due to TypeScript syntax errors.

#### Scenario: Biome formats despite TS error
- **WHEN** a generated `.ts` file has a TypeScript syntax error
- **AND** Biome runs with `formatWithErrors: true`
- **THEN** Biome SHALL format the file as best it can without failing
- **AND** the build pipeline SHALL continue to checksum calculation

#### Scenario: Biome fails with formatWithErrors false
- **WHEN** `formatWithErrors` is `false` (old behavior)
- **AND** a generated `.ts` file has a syntax error
- **THEN** Biome SHALL fail
- **AND** checksums SHALL not be calculated
- **AND** the next build SHALL have stale checksums

### Requirement: Remove resetChecksum from lifecycle
The `resetChecksum` goal SHALL be removed from the recommended lifecycle because it is unnecessary when checksums are calculated after formatting with normalization enabled.

#### Scenario: No resetChecksum needed
- **WHEN** checksums are calculated in `process-sources` after formatting
- **AND** normalization is enabled
- **THEN** the generator SHALL correctly compare normalized generated content against normalized existing content
- **AND** `resetChecksum` is not needed to resolve mismatches

### Requirement: Recommended lifecycle ordering
The Maven lifecycle for UI generator consumers SHALL follow this order:

1. `generate-sources`: `generate` goal
2. `process-sources`: `pnpm format` (Biome)
3. `process-sources`: `synchronizeGitignore` goal
4. `process-sources`: `checksum` goal
5. `compile`: `pnpm build`

#### Scenario: Full lifecycle succeeds
- **WHEN** all phases complete successfully
- **THEN** generated files SHALL be formatted
- **AND** checksums SHALL reflect formatted content
- **AND** `.gitignore` SHALL be synchronized
- **AND** the application SHALL be built

#### Scenario: Build fails but checksums are safe
- **WHEN** `pnpm build` fails in `compile`
- **THEN** generated files SHALL still be formatted (from `process-sources`)
- **AND** checksums SHALL still be calculated (from `process-sources`)
- **AND** `.gitignore` SHALL still be synchronized (from `process-sources`)
- **AND** only the application build is affected
