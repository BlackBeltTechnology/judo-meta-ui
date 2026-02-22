## Why

The `judo-generator-commons` library has added several new features (content normalization, file permissions, checksum ignore, conditional templates) that the UI generator-engine and generator-maven-plugin do not yet delegate or expose. This means consumers of the UI generator cannot use these capabilities, creating a feature gap between what the framework supports and what the UI plugin offers.

Additionally, in real-world usage (e.g. kopogtato-manager frontend-react), Biome formatting runs after generation and reformats generated `.ts/.tsx` files (quote style, trailing commas, import organization, whitespace). This causes checksum mismatches on the next build — the generator produces unformatted content, but the stored checksum is from Biome-formatted content. Furthermore, if a TypeScript compile error causes the build to fail mid-way, checksums are left stale because the `checksum` goal in the `package` phase never runs.

## What Changes

### Normalizer pass-through (judo-meta-ui)
- Add `normalizerRegistry` field to `UiGeneratorParameter` and pass it through to the underlying `GeneratorParameter` in `UiGenerator.mapUiParameters()`. This unblocks the default normalizers (auto preset) that `GeneratorModel` already enables by default — currently blocked because the field is not passed through.
- Default normalizers include presets for: java, ts/tsx, js/jsx, rust, go, python, xml, html, css, json. These strip imports and normalize whitespace for checksum comparison, preventing unnecessary regeneration when only formatting changes.

### Enhanced TS/JS normalizer (judo-generator-commons)
- Enhance the `ts` and `js` normalizer presets to also normalize quote style (`"` ↔ `'`) and trailing commas, matching what Biome changes. This ensures checksum comparison is tolerant of Biome formatting.

### Fault-tolerant build lifecycle (template/consumer guidance)
- The recommended Maven lifecycle SHALL move `checksum` calculation to `process-sources` (after format) rather than `package`, so that a build failure does not leave stale checksums.
- The generated `biome.json` SHALL set `formatWithErrors: true` so formatting never fails due to TS errors, making the format step fault-tolerant.
- Remove `resetChecksum` from the lifecycle — it is unnecessary when checksums are calculated after formatting in the same phase.

### Documentation
- Document support for `normalizeContent` and `fileNormalizers` in the YAML descriptor
- Document support for `conditionExpression`, inline `template`, per-template `permission`, and `templateBaseUri` fields in generator template YAML files
- Document global `permission` field in the YAML descriptor for POSIX file permissions on generated files
- Document `.generator-checksum-ignore` file support
- Document recommended Maven lifecycle ordering for fault-tolerant builds

### Tests
- Add test cases verifying that checksum comparison works correctly with normalization enabled — specifically that whitespace-only, import-order, quote-style, and trailing-comma changes do not trigger unnecessary regeneration

## Capabilities

### New Capabilities
- `content-normalization`: Support for whitespace-tolerant file comparison and content normalization via `FileNormalizerRegistry`, `FileTypeNormalizer`, and `NormalizerPresets` in the UI generator pipeline. Includes Biome-aware normalization for TS/JS files.
- `fault-tolerant-lifecycle`: Recommended Maven lifecycle ordering that ensures checksums are always consistent and build failures do not corrupt checksum state. Includes `formatWithErrors: true` in Biome config.
- `file-permissions`: Support for POSIX file permissions on generated files, both globally (via `GeneratorModel.permission`) and per-template (via `GeneratorTemplate.permission`)
- `template-enhancements`: Support for `conditionExpression` (conditional generation), inline `template` content, and `templateBaseUri` in generator template YAML descriptors

### Modified Capabilities

No existing specs to modify.

## Impact

- **judo-generator-commons**: `ts` and `js` normalizer presets enhanced with quote normalization and trailing comma stripping patterns.
- **generator-engine**: `UiGeneratorParameter` gains a new optional field (`normalizerRegistry`). `UiGenerator.mapUiParameters()` updated to pass it through. Fully backward-compatible since the field defaults to null. When null, `GeneratorParameter.getEffectiveNormalizerRegistry()` falls back to `GeneratorModel`'s auto preset, enabling default normalizers automatically.
- **generator-maven-plugin**: No new Maven parameters needed. Normalization and permissions are configured via the YAML descriptor.
- **generator-maven-plugin README**: Updated to document all new YAML template fields, `.generator-checksum-ignore`, and recommended lifecycle ordering.
- **Consumer projects (e.g. kopogtato-manager)**: Recommended to restructure Maven lifecycle: format → checksum in `process-sources`, remove `resetChecksum`, set `formatWithErrors: true`.
- **AGENTS.md**: Updated to document new generator capabilities.
- **Dependencies**: No new dependencies. All features come from the existing `judo-generator-commons` dependency.
