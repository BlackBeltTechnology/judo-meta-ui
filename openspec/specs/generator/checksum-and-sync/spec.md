# Checksum System & Synchronization Specification

## Purpose
Defines the checksum system that enables smart regeneration: tracking generated files, detecting manual modifications, avoiding unnecessary overwrites, and content normalization for formatter tolerance. Also covers gitignore synchronization and file exclusion mechanisms. Provided by `judo-generator-commons` and exposed through `UiGenerator`. Implemented in `judo-generator-commons` and `generator-engine/`.

## Source Files

- Foundation (judo-generator-commons):
  - `ModelGenerator.java`, `ChecksumUtil.java`, `ContentComparator.java`, `FileNormalizerRegistry.java`, `FileTypeNormalizer.java`, `NormalizerPresets.java`, `NormalizerPattern.java`, `GeneratorIgnore.java`, `ChecksumIgnore.java`, `GitIgnoreSynchronizer.java`, `GeneratorFileEntry.java`
- UI layer: `UiGenerator.java`

## Requirements

### Requirement: Checksum Index Tracking

The system SHALL maintain a `.generated-files` CSV file mapping relative file paths to MD5 checksums. Per-application indices SHALL use `.generated-files-<appName>`.

#### Scenario: New file added to index

**Given** a generation run that produces a file `src/main/java/User.java`
**When** the file is written to disk
**Then** an entry `src/main/java/User.java,<md5>` is added to `.generated-files`

#### Scenario: Per-application index

**Given** an application named `"AdminApp"`
**When** generation produces files for this application
**Then** a `.generated-files-AdminApp` file tracks those files' checksums

---

### Requirement: Write Decision Flow

For each generated file, the system SHALL: (1) calculate MD5 of new content, (2) check for existing checksum entry, (3) if no entry exists, write and index the file, (4) if entry exists and current file matches saved checksum, compare new content and write only if different, (5) if entry exists and current file differs from saved checksum (manual modification detected), attempt normalized comparison and check `.generator-checksum-ignore` before deciding.

#### Scenario: Write new file with no prior entry

**Given** a generated file `src/Order.java` with no entry in `.generated-files`
**When** the write decision flow executes
**Then** the file is written to disk and added to the checksum index

#### Scenario: Skip unchanged file

**Given** a file `src/Order.java` whose current disk content matches the saved checksum AND whose new generated content is identical
**When** the write decision flow executes
**Then** the file is NOT rewritten (skipped)

#### Scenario: Overwrite changed generation output

**Given** a file `src/Order.java` whose current disk content matches the saved checksum but the new generated content differs
**When** the write decision flow executes
**Then** the file IS overwritten with new content and the checksum is updated

#### Scenario: Detect manual modification and error

**Given** a file `src/Order.java` whose current disk MD5 differs from the saved checksum (user edited it) and normalized comparison also finds a mismatch, and the file is NOT in `.generator-checksum-ignore`
**When** the write decision flow executes
**Then** an error is thrown indicating manual modification was detected

#### Scenario: Manual modification tolerated via checksum-ignore

**Given** a manually modified file matching a pattern in `.generator-checksum-ignore`
**When** the write decision flow executes
**Then** the file is overwritten without error and the checksum is updated

---

### Requirement: Content Normalization

ContentComparator SHALL normalize file content before comparison using FileTypeNormalizer rules (CRLF to LF, regex patterns, whitespace normalization) to tolerate changes from code formatters (Biome, Prettier, etc.).

#### Scenario: Formatted file matches via normalization

**Given** a generated TypeScript file and its Prettier-formatted version on disk (differing only in quote styles and trailing commas)
**When** `ContentComparator.compareNormalized()` is called with the TypeScript normalizer
**Then** the files are considered "semantically equal" and no manual modification error is thrown

#### Scenario: No normalizer for extension falls back to exact comparison

**Given** a file `config.toml` with no registered normalizer
**When** `ContentComparator.compareNormalized()` is called
**Then** exact byte comparison is used

---

### Requirement: Built-in Normalizer Presets

The `auto` preset (default) SHALL include normalizers for: Java (.java - remove imports, collapse newlines), TypeScript (.ts/.tsx - remove imports, normalize quotes, trailing commas/semicolons), JavaScript (.js/.jsx/.mjs/.cjs), Rust (.rs), Go (.go), Python (.py), XML (.xml), HTML (.html/.htm), CSS (.css), and JSON (.json). The `none` preset SHALL disable all normalization.

#### Scenario: Auto preset normalizes Java imports

**Given** two Java files identical except for import statement ordering
**When** the Java normalizer is applied and the results are compared
**Then** the files are considered equal (imports are stripped before comparison)

#### Scenario: None preset uses exact comparison

**Given** a YAML configuration with `fileNormalizers: [{preset: none}]`
**When** normalization is attempted
**Then** no normalization is applied; exact byte comparison is used for all file types

---

### Requirement: File Exclusion via .generator-ignore

Files matching glob patterns in `.generator-ignore` SHALL NOT be written to disk, NOT be added to the checksum index, and NOT be deleted during cleanup.

#### Scenario: Ignore pom.xml from generation

**Given** a `.generator-ignore` file containing `pom.xml`
**When** the generator produces a `pom.xml` file
**Then** the file is not written to disk and not tracked in `.generated-files`

---

### Requirement: Checksum Ignore via .generator-checksum-ignore

Files matching glob patterns in `.generator-checksum-ignore` SHALL be overwritten even if manually modified, without producing an error.

#### Scenario: Force overwrite a checksum-ignored file

**Given** a `.generator-checksum-ignore` file containing `**/generated-schema.json` and the file has been manually modified
**When** the generator produces a new version
**Then** the file is overwritten without error and the checksum is updated

---

### Requirement: GitIgnore Synchronization

The system SHALL maintain a managed block in `.gitignore` between `# JUDO GENERATOR BLOCK START` and `# JUDO GENERATOR BLOCK END` markers, listing all tracked generated files. Content outside the block SHALL never be modified.

#### Scenario: Synchronize gitignore with generated files

**Given** a `.generated-files` index containing `src/User.java` and `src/Order.java`
**When** `UiGenerator.synchronizeGitignoreInDirectory()` is called
**Then** `.gitignore` contains a managed block with `/src/User.java` and `/src/Order.java`
**And** any content outside the managed block is preserved unchanged

#### Scenario: Exclude ignored files from gitignore block

**Given** a `.generator-ignore` containing `pom.xml`
**When** gitignore synchronization runs
**Then** `pom.xml` is NOT included in the managed block

---

### Requirement: Checksum Management Operations

UiGenerator SHALL provide: `recalculateChecksumForDirectory()` to recalculate checksums on formatted content, `resetChecksumsInDirectory()` to force full regeneration, and `cleanGeneratedFromChecksumInDirectory()` to delete tracked files whose checksums match.

#### Scenario: Recalculate checksums after formatting

**Given** generated files that were reformatted by a code formatter
**When** `recalculateChecksumForDirectory()` is called
**Then** all checksums in `.generated-files` are updated to match the formatted file content

#### Scenario: Reset checksums forces full regeneration

**Given** a `.generated-files` index with 50 entries
**When** `resetChecksumsInDirectory()` is called
**Then** all checksum entries are cleared, forcing full regeneration on the next `generate` run

#### Scenario: Clean generated files safely

**Given** tracked generated files, some with matching checksums and some manually modified
**When** `cleanGeneratedFromChecksumInDirectory()` is called
**Then** only files whose current disk MD5 matches the saved checksum are deleted

## Cross-References

- Template engine (generates the files): see [template-engine](../template-engine/spec.md)
- Maven plugin (exposes as goals): see [maven-plugin](../maven-plugin/spec.md)
