# Button Validation

Validation rules for `Button` elements.

## Constraints

### ButtonHasLabelOrIcon

**Severity:** ERROR

**Description:** Ensures that every button has either a label or an icon defined for proper display in the UI.

**Check:** Button has a non-empty label OR has an icon defined

**Message:** `Button {fqName} must either have a label or an icon defined.`

**Example - Invalid:**
```
Button (name: "submitBtn", label: null, icon: null)     ← ERROR
Button (name: "submitBtn", label: "", icon: null)       ← ERROR
Button (name: "submitBtn", label: "   ", icon: null)    ← ERROR (whitespace only)
```

**Example - Valid:**
```
Button (name: "submitBtn", label: "Submit", icon: null)  ← OK: has label
Button (name: "iconBtn", label: null, icon: saveIcon)    ← OK: has icon
Button (name: "fullBtn", label: "Save", icon: saveIcon)  ← OK: has both
```

## Implementation

### EVL (button.evl)

```evl
context UI!ui::Button {
    
    constraint ButtonHasLabelOrIcon {
        check: (self.label.isDefined() and self.label.trim().length() > 0) or 
               self.icon.isDefined()
        message: "Button " + self.getFQName() + 
                 " must either have a label or an icon defined."
    }
}
```

### Java (ButtonValidations.java)

```java
@ValidationContext(Button.class)
public class ButtonValidations {

    @Constraint(
        name = "ButtonHasLabelOrIcon",
        message = "Button must either have a label or an icon defined"
    )
    public ValidationRule buttonHasLabelOrIcon() {
        return (element, ctx) -> {
            Button self = (Button) element;
            
            String label = self.getLabel();
            boolean hasLabel = label != null && !label.trim().isEmpty();
            boolean hasIcon = self.getIcon() != null;
            
            if (hasLabel || hasIcon) {
                return ValidationResult.pass();
            }
            
            String fqName = ctx.call(self, "getFQName");
            return ValidationResult.fail(
                "ButtonHasLabelOrIcon",
                "Button " + fqName + " must either have a label or an icon defined.",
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
| Has label only | "Submit" | null | PASS |
| Has icon only | null | Icon | PASS |
| Has both | "Submit" | Icon | PASS |
| Both null | null | null | FAIL |
| Empty label, no icon | "" | null | FAIL |
| Whitespace label, no icon | "   " | null | FAIL |
| Whitespace label, has icon | "   " | Icon | PASS |

## Related Validations

- [ButtonGroup - ButtonGroupHasLabelOrIcon](button-group.md) - Similar rule for button groups with hidden actions
- [Label - LabelHasLabelOrIcon](label.md) - Same pattern for Label elements
- [NavigationItem - NavigationItemHasLabelOrIcon](navigation-item.md) - Same pattern for navigation items
