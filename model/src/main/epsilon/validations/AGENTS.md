# AGENTS.md — `model/src/main/epsilon/validations`

EVL constraints for the UI metamodel (`UI!ui::` types). `ui.evl` imports the constraint files; `ui-plugin-validation.evl` imports `ui.evl` and sets up `uiUtils` in a `pre` block.

| File | Purpose |
| --- | --- |
| `action.evl` | `Action` constraint `ActionContainerSameWithActionDefinition`: the container is a `NavigationController`, or a `PageDefinition` whose container matches the action definition's container or that container's page container. |
| `actionDefinition.evl` | `ActionDefinition` constraint `ActionHasLabelOrIcon`: a non-blank label or an icon is required; the whole constraint is inside a `/* */` block and is disabled. |
| `actionGroup.evl` | `ButtonGroup` constraints: `ButtonGroupHasLabelOrIcon` (guarded by hidden actions) and `FloatingOnlyOnContainerActionButtonGroups` (guarded by `isFab`). |
| `button.evl` | `Button` constraint `ButtonHasLabelOrIcon`. The `ActionIsValid` constraint is inside a `/* */` block and is disabled. |
| `column.evl` | `Column` constraint `ColumnHasLabel`, guarded to columns inside a `Table`. |
| `iconImage.evl` | `IconImage` constraint `IconImageHasIcon`: an icon is required. |
| `label.evl` | `Label` constraint `LabelHasLabelOrIcon`. |
| `link.evl` | `Link` constraint `ActionsAreValid`: each action must belong to the page container. Guarded by `getPageContainer().isDefined()`; the whole constraint is inside a `/* */` block and is disabled. |
| `namedElement.evl` | `NamedElement` constraints `NamedElementIsUniqueInItsContainer` and `NamedElementHaveToBeInApplication`. `ignoreRootElementValidation` skips the second one. |
| `navigationItem.evl` | `NavigationItem` constraint `NavigationItemHasLabelOrIcon`. |
| `pageDefinition.evl` | Empty `PageDefinition` context; no constraints. |
| `tab.evl` | `Tab` constraints `TabElementIsFlex` (element must be `Flex`) and `TabElementHasLabelOrIcon`. |
| `table.evl` | `Table` constraints `ActionsAreValid` and `RowActionsAreValid`: actions must belong to the page container; both are inside a `/* */` block and are disabled. |
| `ui-plugin-validation.evl` | Entry module of the Eclipse plug-in validator registered in the plug-in descriptor; the Java runtime validator runs `ui.evl` instead. `pre` block creates `uiUtils` from native `hu.blackbelt.judo.meta.ui.runtime.UiUtils`. |
| `ui.evl` | Imports the constraint EVL files, not the entry module `ui-plugin-validation.evl` (which imports this one). Defines cached `getId()` as `eResource.getId(self)`. |
