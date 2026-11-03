# ButtonGroup Validation

Validation rules for `ButtonGroup` elements.

## Constraints

### ButtonGroupHasLabelOrIcon

**Severity:** ERROR

**Description:** Ensures that button groups with hidden actions have a label or icon to display the dropdown/overflow menu trigger.

**Guard:** `featuredActions < buttons.size()` (group has hidden actions)

**Check:** Button group has a non-empty label OR has an icon defined

**Message:** `Button Group {fqName} has hidden actions, so it must either have a label or an icon defined.`

**Explanation:**
When a button group has more buttons than `featuredActions`, the extra buttons are hidden behind a menu. This menu needs a visual trigger (label or icon) for users to access the hidden actions.

**Example - Invalid:**
```
ButtonGroup (
    name: "actions",
    featuredActions: 2,
    buttons: [btn1, btn2, btn3, btn4],  // 4 buttons, 2 hidden
    label: null,
    icon: null
)  ← ERROR: has hidden actions but no label/icon for menu
```

**Example - Valid (has hidden actions with label):**
```
ButtonGroup (
    name: "actions",
    featuredActions: 2,
    buttons: [btn1, btn2, btn3],  // 3 buttons, 1 hidden
    label: "More",
    icon: null
)  ← OK: has label for menu
```

**Example - Valid (no hidden actions):**
```
ButtonGroup (
    name: "actions",
    featuredActions: 3,
    buttons: [btn1, btn2, btn3],  // 3 buttons, 0 hidden
    label: null,
    icon: null
)  ← OK: no hidden actions, rule skipped
```

## Implementation

### EVL (actionGroup.evl)

```evl
context UI!ui::ButtonGroup {
    
    constraint ButtonGroupHasLabelOrIcon {
        guard: self.featuredActions < self.buttons.size()
        check: (self.label.isDefined() and self.label.trim().length() > 0) or 
               self.icon.isDefined()
        message: "Button Group " + self.getFQName() + 
                 " has hidden actions, so it must either have a label or an icon defined."
    }
}
```

### Java (ButtonGroupValidations.java)

```java
@ValidationContext(ButtonGroup.class)
public class ButtonGroupValidations {

    @Constraint(
        name = "ButtonGroupHasLabelOrIcon",
        message = "Button Group has hidden actions, so it must either have a label or an icon defined"
    )
    public ValidationRule buttonGroupHasLabelOrIcon() {
        return (element, ctx) -> {
            ButtonGroup self = (ButtonGroup) element;
            
            // Guard: only check if there are hidden actions
            int featuredActions = self.getFeaturedActions();
            int totalButtons = self.getButtons().size();
            
            if (featuredActions >= totalButtons) {
                // No hidden actions, skip check
                return ValidationResult.pass();
            }
            
            // Check for label or icon
            String label = self.getLabel();
            boolean hasLabel = label != null && !label.trim().isEmpty();
            boolean hasIcon = self.getIcon() != null;
            
            if (hasLabel || hasIcon) {
                return ValidationResult.pass();
            }
            
            String fqName = ctx.call(self, "getFQName");
            return ValidationResult.fail(
                "ButtonGroupHasLabelOrIcon",
                "Button Group " + fqName + 
                " has hidden actions, so it must either have a label or an icon defined.",
                Severity.ERROR,
                self
            );
        };
    }
}
```

## Test Cases

| Test Case | Featured | Buttons | Label | Icon | Expected |
|-----------|----------|---------|-------|------|----------|
| No hidden, no label/icon | 3 | 3 | null | null | PASS (guard) |
| No hidden, has label | 3 | 2 | "More" | null | PASS (guard) |
| Hidden, has label | 2 | 4 | "More" | null | PASS |
| Hidden, has icon | 2 | 4 | null | Icon | PASS |
| Hidden, has both | 2 | 4 | "More" | Icon | PASS |
| Hidden, no label/icon | 2 | 4 | null | null | FAIL |
| Hidden, empty label | 2 | 4 | "" | null | FAIL |
| Featured = 0, buttons > 0 | 0 | 3 | null | null | FAIL |

## Related Validations

- [Button - ButtonHasLabelOrIcon](button.md) - Similar rule for individual buttons (always required)
