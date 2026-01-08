# NavigationItem Validation

Validation rules for `NavigationItem` elements.

## Constraints

### NavigationItemHasLabelOrIcon

**Severity:** ERROR

**Description:** Ensures that navigation items have either a label or an icon for proper display in navigation menus/bars.

**Check:** NavigationItem has a non-empty label OR has an icon defined

**Message:** `Navigation item {fqName} must either have a label or an icon.`

**Example - Invalid:**
```
NavigationItem (name: "home", label: null, icon: null)     ← ERROR
NavigationItem (name: "home", label: "", icon: null)       ← ERROR
NavigationItem (name: "home", label: "   ", icon: null)    ← ERROR
```

**Example - Valid:**
```
NavigationItem (name: "home", label: "Home", icon: null)      ← OK: has label
NavigationItem (name: "settings", label: null, icon: cogIcon) ← OK: has icon
NavigationItem (name: "profile", label: "Profile", icon: userIcon) ← OK: has both
```

## Implementation

### EVL (navigationItem.evl)

```evl
context UI!ui::NavigationItem {

    constraint NavigationItemHasLabelOrIcon {
        check: (self.label.isDefined() and self.label.trim().length() > 0) or 
               self.icon.isDefined()
        message: "Navigation item " + self.getFQName() + 
                 " must either have a label or an icon."
    }
}
```

### Java (NavigationItemValidations.java)

```java
@ValidationContext(NavigationItem.class)
public class NavigationItemValidations {

    @Constraint(
        name = "NavigationItemHasLabelOrIcon",
        message = "Navigation item must either have a label or an icon"
    )
    public ValidationRule navigationItemHasLabelOrIcon() {
        return (element, ctx) -> {
            NavigationItem self = (NavigationItem) element;
            
            String label = self.getLabel();
            boolean hasLabel = label != null && !label.trim().isEmpty();
            boolean hasIcon = self.getIcon() != null;
            
            if (hasLabel || hasIcon) {
                return ValidationResult.pass();
            }
            
            String fqName = ctx.call(self, "getFQName");
            return ValidationResult.fail(
                "NavigationItemHasLabelOrIcon",
                "Navigation item " + fqName + " must either have a label or an icon.",
                Severity.ERROR,
                self
            );
        };
    }
}
```

## Test Cases

| Test Case | Label | Icon | Expected |
|-----------|-------|------|----------|
| Has label only | "Home" | null | PASS |
| Has icon only | null | Icon | PASS |
| Has both | "Home" | Icon | PASS |
| Both null | null | null | FAIL |
| Empty label, no icon | "" | null | FAIL |
| Whitespace label, no icon | "   " | null | FAIL |
| Whitespace label, has icon | "   " | Icon | PASS |

## Related Validations

- [Button - ButtonHasLabelOrIcon](button.md) - Same pattern for Button elements
- [Label - LabelHasLabelOrIcon](label.md) - Same pattern for Label elements
