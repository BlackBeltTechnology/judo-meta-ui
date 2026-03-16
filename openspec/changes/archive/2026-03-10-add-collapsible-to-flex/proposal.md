## Why

The ESM metamodel has a `collapsible` boolean attribute on `ui::Group` (JNG-6371). ESM Groups map to `ui:Flex` elements in the UI metamodel. The UI metamodel needs a corresponding `collapsible` attribute on `Flex` so that downstream code generators (React templates) can access this property and render collapsible group behavior.

## What Changes

- Add `collapsible` boolean attribute (default `false`) to `ui::Flex` in `model/model/ui.ecore`
- Update `model/model/ui.genmodel` with the new genFeature for Flex
- Regenerate EMF code via MWE2 workflow to produce updated Java interfaces and implementations

## Capabilities

### New Capabilities
- `collapsible-flex`: Adds an opt-in `collapsible` boolean attribute to the `Flex` EClass, enabling downstream generators to render collapsible group containers

### Modified Capabilities
- `metamodel/layout-system`: The `Flex` EClass gains a new `collapsible` EBoolean structural feature with default `false`

## Impact

- `model/model/ui.ecore` — new attribute on `Flex`
- `model/model/ui.genmodel` — new genFeature entry for `Flex/collapsible`
- Generated Java: `Flex.java`, `FlexImpl.java`, `UiPackage.java`, `UiPackageImpl.java`, `UiFactory` etc. updated by MWE2
- `PageContainer` extends `Flex` and inherits the attribute, but it won't be set unless explicitly done by the ESM→UI transformation
- Test model files (`.model`) may need updating if tests validate Flex structural features
