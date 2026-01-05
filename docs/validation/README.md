# UI Model Validation Rules

This documentation describes all validation rules for the judo-meta-ui model, organized by scope and validation cases.

## Overview

The UI model validation ensures model integrity through a set of constraints that check:
- Element naming and uniqueness
- Required properties (labels, icons)
- Structural relationships
- Type compatibility

## Validation Scopes

| Scope | Description | Rules |
|-------|-------------|-------|
| [NamedElement](named-element.md) | Base validation for all named elements | 2 |
| [Action](action.md) | Action container consistency | 1 |
| [Button](button.md) | Button display requirements | 1 |
| [ButtonGroup](button-group.md) | Button group with hidden actions | 1 |
| [Column](column.md) | Table column requirements | 1 |
| [IconImage](icon-image.md) | Icon image requirements | 1 |
| [Label](label.md) | Label display requirements | 1 |
| [NavigationItem](navigation-item.md) | Navigation display requirements | 1 |
| [Tab](tab.md) | Tab structure and display | 2 |

**Total: 11 active validation rules**

## Quick Reference

### Display Requirements (Label or Icon)

These elements require either a label or an icon to be properly displayed:

| Element | Constraint | Condition |
|---------|------------|-----------|
| Button | `ButtonHasLabelOrIcon` | Always |
| ButtonGroup | `ButtonGroupHasLabelOrIcon` | When has hidden actions |
| Label | `LabelHasLabelOrIcon` | Always |
| NavigationItem | `NavigationItemHasLabelOrIcon` | Always |
| Tab | `TabElementHasLabelOrIcon` | Always (on element) |

### Required Properties

| Element | Constraint | Required Property |
|---------|------------|-------------------|
| Column | `ColumnHasLabel` | label (when in Table) |
| IconImage | `IconImageHasIcon` | icon |

### Structural Constraints

| Element | Constraint | Check |
|---------|------------|-------|
| NamedElement | `NamedElementIsUniqueInItsContainer` | Unique name in container |
| NamedElement | `NamedElementHaveToBeInApplication` | Must have container |
| Action | `ActionContainerSameWithActionDefinition` | Container matches actionDefinition |
| Tab | `TabElementIsFlex` | Element must be Flex type |

## Implementation

Validation rules are implemented in two formats:
- **EVL** (Epsilon Validation Language) - `model/src/main/epsilon/validations/`
- **Java** (Zeta Framework) - `model/src/main/java/hu/blackbelt/judo/meta/ui/validation/rules/`

Both implementations produce identical validation results. See the [Judo Zeta documentation](https://github.com/BlackBeltTechnology/judo-zeta) for details on the Java validation framework.

## Running Validation

### EVL Validation

```java
UiValidationOnUi validator = new UiValidationOnUi();
validator.validate(resourceSet);
```

### Java Validation

```java
UiJavaValidator validator = new UiJavaValidator();
List<ValidationResult> results = validator.validate(modelElements);
```

## Severity Levels

All current validation rules produce **ERROR** severity, meaning validation fails if any rule is violated.

## Related Documentation

- [Judo Zeta Framework](https://github.com/BlackBeltTechnology/judo-zeta) - Java validation framework documentation
- [Zeta Validation Guide](https://github.com/BlackBeltTechnology/judo-zeta/blob/develop/docs/validation/index.md) - Validation framework user guide
- [EVL to Zeta Migration](https://github.com/BlackBeltTechnology/judo-zeta/blob/develop/docs/validation/evl-comparison/migration-guide.md) - Migrating from EVL to Java validation
