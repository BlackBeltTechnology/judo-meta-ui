# Label Validation

Validation rules for `Label` elements.

## Constraints

### LabelHasLabelOrIcon

**Severity:** ERROR

**Description:** Ensures that a Label element has either a text label or an icon defined for proper display.

**Check:** Label has a non-empty label text OR has an icon defined

**Message:** `Label {fqName} must have a label or an icon defined.`

**Example - Invalid:**
```
Label (name: "title", label: null, icon: null)     ← ERROR
Label (name: "title", label: "", icon: null)       ← ERROR
Label (name: "title", label: "   ", icon: null)    ← ERROR (whitespace only)
```

**Example - Valid:**
```
Label (name: "title", label: "Welcome", icon: null)   ← OK: has text
Label (name: "status", label: null, icon: checkIcon)  ← OK: has icon
Label (name: "info", label: "Info", icon: infoIcon)   ← OK: has both
```

## Implementation

### EVL (label.evl)

```evl
context UI!ui::Label {

    constraint LabelHasLabelOrIcon {
        check: (self.label.isDefined() and self.label.trim().length() > 0) or 
               self.icon.isDefined()
        message: "Label " + self.getFQName() + " must have a label or an icon defined."
    }
}
```

### Java (LabelValidations.java)

```java
@ValidationContext(Label.class)
public class LabelValidations {

    @Constraint(
        name = "LabelHasLabelOrIcon",
        message = "Label must have a label or an icon defined"
    )
    public ValidationRule labelHasLabelOrIcon() {
        return (element, ctx) -> {
            Label self = (Label) element;
            
            String label = self.getLabel();
            boolean hasLabel = label != null && !label.trim().isEmpty();
            boolean hasIcon = self.getIcon() != null;
            
            if (hasLabel || hasIcon) {
                return ValidationResult.pass();
            }
            
            String fqName = ctx.call(self, "getFQName");
            return ValidationResult.fail(
                "LabelHasLabelOrIcon",
                "Label " + fqName + " must have a label or an icon defined.",
                Severity.ERROR,
                self
            );
        };
    }
}
```

## Test Cases

| Test Case | Label Text | Icon | Expected |
|-----------|------------|------|----------|
| Has text only | "Title" | null | PASS |
| Has icon only | null | Icon | PASS |
| Has both | "Title" | Icon | PASS |
| Both null | null | null | FAIL |
| Empty text, no icon | "" | null | FAIL |
| Whitespace text, no icon | "   " | null | FAIL |
| Whitespace text, has icon | "   " | Icon | PASS |

## Related Validations

- [Button - ButtonHasLabelOrIcon](button.md) - Same pattern for Button elements
- [NavigationItem - NavigationItemHasLabelOrIcon](navigation-item.md) - Same pattern for navigation items
- [Tab - TabElementHasLabelOrIcon](tab.md) - Same pattern for tab elements
