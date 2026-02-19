## 1. Generator Engine - Normalizer Pass-through (judo-meta-ui)

- [x] 1.1 Add `FileNormalizerRegistry normalizerRegistry` field with `@Builder.Default` of `null` to `UiGeneratorParameter.java`
- [x] 1.2 Add `import hu.blackbelt.judo.generator.commons.FileNormalizerRegistry;` to `UiGeneratorParameter.java`
- [x] 1.3 In `UiGenerator.mapUiParameters()`, add `.normalizerRegistry(parameter.normalizerRegistry)` to the `GeneratorParameter` builder chain

## 2. Enhanced TS/JS Normalizer Presets (judo-generator-commons)

- [x] 2.1 Add quote normalization pattern to `ts` preset in `NormalizerPresets.java`: normalize `"` to `'` in non-template-literal contexts
- [x] 2.2 Add trailing comma stripping pattern to `ts` preset: remove trailing commas before `)`, `]`, `}`
- [x] 2.3 Add the same quote normalization and trailing comma patterns to `js` preset
- [x] 2.4 Add unit tests: Biome-formatted `.ts` content vs generator-produced content compare as identical after normalization
- [x] 2.5 Add unit tests: real code changes in `.ts` files are still detected after normalization

## 3. Tests (judo-meta-ui)

- [x] 3.1 Verify existing `UiGeneratorTest` and `UiApplicationTest` still pass with the new field defaulting to null
- [x] 3.2 Add test case: whitespace-only changes (extra blank lines) do not trigger regeneration
- [x] 3.3 Add test case: import order changes do not trigger regeneration
- [x] 3.4 Add test case: quote style changes (`"` vs `'`) do not trigger regeneration
- [x] 3.5 Add test case: trailing comma changes do not trigger regeneration
- [x] 3.6 Add test case: meaningful content changes beyond formatting do trigger regeneration
- [x] 3.7 Run full `./mvnw clean install` to confirm no regressions

## 4. Documentation - Generator Maven Plugin README

- [x] 4.1 Document `conditionExpression` field in the YAML template entry section of `generator-maven-plugin/README.md`
- [x] 4.2 Document inline `template` field as alternative to `templateName`
- [x] 4.3 Document per-template `permission` field for POSIX file permissions
- [x] 4.4 Document `templateBaseUri` field for template resolution
- [x] 4.5 Document model-level `normalizeContent` and `fileNormalizers` YAML fields
- [x] 4.6 Document model-level `permission` YAML field for global default permissions
- [x] 4.7 Document `.generator-checksum-ignore` file alongside existing `.generator-ignore` documentation
- [x] 4.8 Document recommended fault-tolerant Maven lifecycle ordering (generate → format → syncGitignore → checksum → build)

## 5. Documentation - AGENTS.md

- [x] 5.1 Update generator engine section in AGENTS.md to mention content normalization support
- [x] 5.2 Update generator engine section to mention file permissions and conditional generation support
- [x] 5.3 Add section about recommended build lifecycle ordering

## 6. Template Changes (judo-ui-react-template)

- [x] 6.1 Update `biome.json.hbs` template to set `formatWithErrors: true`
- [x] 6.2 Update pom.xml template: move `pnpm install` and `pnpm format` to `process-sources` phase (in `judo-esm-fullstack-project-template`)
- [x] 6.3 Update pom.xml template: move `checksum` goal to `process-sources` phase (after format)
- [x] 6.4 Update pom.xml template: remove `resetChecksum` executions (both react and services profiles)
- [x] 6.5 Verify template changes: lifecycle now generate-sources→generate, process-sources→install→format→syncGitignore→checksum, compile→build
