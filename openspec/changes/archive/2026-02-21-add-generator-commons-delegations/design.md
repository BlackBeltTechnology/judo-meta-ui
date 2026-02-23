## Context

The `judo-generator-commons` library (`GeneratorParameter`, `GeneratorModel`, `GeneratorTemplate`) has evolved with new capabilities that the UI generator layer does not yet pass through. The UI layer consists of two modules:

- **generator-engine** (`UiGeneratorParameter`, `UiGenerator`) — wraps `GeneratorParameter` and delegates to `ModelGenerator`
- **generator-maven-plugin** (`UiProjectGenerateMojo` and siblings) — builds `UiGeneratorParameter` from Maven configuration and delegates to `UiGenerator`

Currently `UiGeneratorParameter` mirrors most fields from `GeneratorParameter` but is missing `normalizerRegistry`. Template YAML fields like `conditionExpression`, inline `template`, and `permission` already work at the commons level but are undocumented in the UI plugin.

In real-world usage (kopogtato-manager), Biome formatting runs after generation and changes:
- Quote style (`"` → `'`)
- Trailing commas (added)
- Import organization/reordering
- Whitespace/indentation

This causes checksum mismatches. Additionally, if the build fails mid-way (e.g. TS compile error), the `checksum` goal in `package` never runs, leaving stale checksums.

## Goals / Non-Goals

**Goals:**
- Pass through `normalizerRegistry` from `UiGeneratorParameter` to `GeneratorParameter` so content normalization works end-to-end
- Enhance `ts`/`js` normalizer presets in `judo-generator-commons` to handle Biome-specific formatting changes (quotes, trailing commas)
- Define a fault-tolerant Maven lifecycle ordering that ensures checksums are always consistent
- Document all generator-commons YAML template fields that already work but are not mentioned in UI plugin docs

**Non-Goals:**
- Making normalization 100% identical to Biome output — the goal is to make the normalizer tolerant of Biome formatting, not to replicate it perfectly
- Changing the default behavior for projects that don't use Biome
- Exposing `permission` as a Maven plugin parameter — POSIX permissions are set via the YAML descriptor

## Decisions

### 1. Add `normalizerRegistry` to `UiGeneratorParameter`

Add an optional `FileNormalizerRegistry normalizerRegistry` field with `@Builder.Default` of `null` to `UiGeneratorParameter`. In `UiGenerator.mapUiParameters()`, pass it through:

```java
.normalizerRegistry(parameter.normalizerRegistry)
```

**Rationale:** When `null`, `GeneratorParameter.getEffectiveNormalizerRegistry()` already falls back to building from `GeneratorModel`'s `normalizeContent`/`fileNormalizers` fields. The auto-preset normalization will start working automatically.

### 2. Enhance TS/JS normalizer presets for Biome compatibility

The `ts` and `js` presets are part of the **auto** preset, which is the default in `GeneratorModel`. Once the pass-through in Decision #1 is in place, these presets are automatically active for all UI generation — no per-project configuration needed.

However, the current presets only handle imports and whitespace. Biome also changes quote style and trailing commas, which are character-level changes that the current normalizer doesn't catch. These enhancements modify the existing default presets in `NormalizerPresets.java` so that all consumers benefit automatically.

Add these patterns to the `ts` and `js` presets:

- **Quote normalization:** Replace all `"` with `'` (or vice versa) in non-template-literal contexts. Since Biome normalizes to single quotes, the normalizer should do the same so both sides compare equally.
- **Trailing comma stripping:** Remove trailing commas before `)`, `]`, `}` so that presence/absence of trailing commas doesn't affect comparison.

```
Current ts preset (already default via auto):
  ✓ Strip imports
  ✓ Remove double spaces
  ✓ Remove tabs
  ✓ Collapse multiple newlines

Enhanced ts preset (add to existing default):
  + Normalize quotes (" → ')
  + Strip trailing commas before ), ], }
```

**Rationale:** These are the two Biome changes that the current normalizer doesn't handle. Import reordering is already handled by stripping imports entirely. Whitespace is handled by `removeDoubleSpaces` and `removeTabs`. Since these are modifications to the default auto preset, every project using the generator benefits without any configuration changes.

**Alternative considered:** Running Biome as part of normalization. Rejected — too heavy, requires Node.js, and couples the generator to a specific tool.

### 3. Fault-tolerant Maven lifecycle ordering

The recommended lifecycle for consumer projects:

```
generate-sources:   generate            → files from templates
process-sources:    format (pnpm)       → Biome reformats
process-sources:    syncGitignore       → update .gitignore
process-sources:    checksum            → checksums on formatted files
compile:            build (pnpm)        → may fail, doesn't matter
```

Key changes from the current lifecycle:
- **Move `pnpm format` from `compile` to `process-sources`** — ensures formatting runs before checksums
- **Move `checksum` from `package` to `process-sources`** — ensures checksums are calculated regardless of build success/failure
- **Remove `resetChecksum`** — unnecessary when checksums are calculated after formatting. The normalizer handles the comparison between generated (unformatted) and existing (formatted) content.
- **Set `formatWithErrors: true` in `biome.json`** — ensures Biome never fails due to TS errors, making the format step itself fault-tolerant

**Rationale:** This ordering guarantees that:
1. Checksums always reflect the final file content (post-format)
2. Build failures don't corrupt checksum state
3. TS compile errors don't prevent formatting

This is a **consumer project change** (pom.xml of projects like kopogtato-manager) and a **template change** (the Handlebars templates that generate `biome.json` and the pom.xml profile). The judo-meta-ui plugin itself doesn't need changes for this.

### 4. Do NOT add Maven plugin parameters for normalization

The `GeneratorModel` already reads `normalizeContent` and `fileNormalizers` from the YAML descriptor. The YAML descriptor is the canonical configuration surface.

### 5. Document YAML template fields

Document these `GeneratorTemplate` fields in the UI plugin README:
- `conditionExpression`, `template`, `permission`, `templateBaseUri`

Document these `GeneratorModel` fields:
- `normalizeContent`, `fileNormalizers`, `permission`

Document `.generator-checksum-ignore` file alongside `.generator-ignore`.

Document recommended lifecycle ordering.

### 6. No mixin changes needed

`conditionExpression`, `template`, `permission`, and `templateBaseUri` use the same names in both Java and YAML.

## Risks / Trade-offs

- **[Quote normalization is lossy]** → Normalizing `"` to `'` means the comparator can't distinguish between intentional quote-style changes and Biome formatting. This is acceptable because quote style is never a meaningful code change — it's always a formatting preference.

- **[Trailing comma normalization is imprecise]** → A regex-based trailing comma stripper may not handle all edge cases (e.g. multi-line expressions). However, it only affects checksum comparison — the actual file content is unchanged. False negatives (missing a trailing comma) would cause a harmless regeneration.

- **[Lifecycle changes require consumer project updates]** → Existing consumer projects need to update their pom.xml. This is documented as a recommended practice, not enforced. The normalizer provides a safety net even without lifecycle changes.

- **[Normalization + lifecycle = belt and suspenders]** → Having both is intentional. The normalizer handles the comparison correctly regardless of lifecycle ordering. The lifecycle ensures checksums always reflect reality. Together they provide maximum fault tolerance.
