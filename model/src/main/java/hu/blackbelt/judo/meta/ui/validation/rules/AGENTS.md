# AGENTS.md — `model/src/main/java/hu/blackbelt/judo/meta/ui/validation/rules`

One class per EVL file; constraint names equal EVL names.

| File | Purpose |
|---|---|
| `ButtonGroupValidations.java` | actionGroup.evl: `ButtonGroupHasLabelOrIcon`, `FloatingOnlyOnContainerActionButtonGroups` (isFab only inside a Container), critique `AlignmentMustBeCornerForFab`. See change: jng-6266-zeta-port. |
| `NamedElementValidations.java` | namedElement.evl: unique-in-container, `NamedElementHaveToBeInApplication` (skipped when context attribute `ignoreRootElementValidation` is true). See change: jng-6266-zeta-port. |
