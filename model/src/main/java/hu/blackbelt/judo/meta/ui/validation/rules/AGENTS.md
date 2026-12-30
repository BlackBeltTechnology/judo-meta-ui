# AGENTS.md — `model/src/main/java/hu/blackbelt/judo/meta/ui/validation/rules`

One class per EVL file; constraint names equal EVL names.

| File | Purpose |
|---|---|
| `ActionValidations.java` | action.evl: `ActionContainerSameWithActionDefinition` (page `Action` must use an `ActionDefinition` from the page's own `PageContainer`). Passes for actions in a `NavigationController` and when `actionDefinition` is null. |
| `ButtonGroupValidations.java` | actionGroup.evl: `ButtonGroupHasLabelOrIcon`, `FloatingOnlyOnContainerActionButtonGroups` (isFab only inside a Container), critique `AlignmentMustBeCornerForFab`. See change: jng-6266-zeta-port. |
| `ButtonValidations.java` | button.evl: `ButtonHasLabelOrIcon` (blank label counts as missing). |
| `ColumnValidations.java` | column.evl: `ColumnHasLabel`, checked only for columns directly inside a `Table`; blank label counts as missing. |
| `IconImageValidations.java` | iconImage.evl: `IconImageHasIcon` (error when `icon` is null). |
| `LabelValidations.java` | label.evl: `LabelHasLabelOrIcon` (blank label counts as missing). |
| `NamedElementValidations.java` | namedElement.evl: unique-in-container, `NamedElementHaveToBeInApplication` (skipped when context attribute `ignoreRootElementValidation` is true). See change: jng-6266-zeta-port. |
| `NavigationItemValidations.java` | navigationItem.evl: `NavigationItemHasLabelOrIcon` (blank label counts as missing; applies to group items without target too). |
| `TabValidations.java` | tab.evl: `TabElementIsFlex`, `TabElementHasLabelOrIcon`. Label and icon are read from the tab's `element`, not from the `Tab`; a tab without element fails only `TabElementIsFlex`. |
