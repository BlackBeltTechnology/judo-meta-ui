# Tab Validation

Validation rules for `Tab` elements.

## Constraints

### TabElementIsFlex

**Severity:** ERROR

**Description:** Ensures that the visual element contained within a tab is of type `Flex`. This enforces the structural requirement that tabs contain flex layouts.

**Check:** Tab's element is an instance of `Flex`

**Message:** `Element of tab {name} must be of type Flex.`

**Example - Invalid:**
```
Tab (name: "details")
└── element: Table    ← ERROR: must be Flex, not Table
```

**Example - Valid:**
```
Tab (name: "details")
└── element: Flex     ← OK: element is Flex
    └── children: [...]
```

---

### TabElementHasLabelOrIcon

**Severity:** ERROR

**Description:** Ensures that the tab's element has a label or icon for displaying in the tab header.

**Check:** Tab's element has a non-empty label OR has an icon defined

**Message:** `Tab group {fqName} must either have a label or an icon.`

**Note:** This constraint validates the element's label/icon, not the Tab's own properties.

**Example - Invalid:**
```
Tab (name: "info")
└── element: Flex (label: null, icon: null)    ← ERROR
```

**Example - Valid:**
```
Tab (name: "info")
└── element: Flex (label: "Information", icon: null)  ← OK: has label

Tab (name: "settings")
└── element: Flex (label: null, icon: settingsIcon)   ← OK: has icon
```

## Implementation

### EVL (tab.evl)

```evl
context UI!ui::Tab {
    
    constraint TabElementIsFlex {
        check: self.element.isKindOf(UI!ui::Flex)
        message: "Element of tab " + self.name + " must be of type Flex."
    }
    
    constraint TabElementHasLabelOrIcon {
        check: (self.element.label.isDefined() and self.element.label.trim().length() > 0) or 
               self.element.icon.isDefined()
        message: "Tab group " + self.getFQName() + " must either have a label or an icon."
    }
}
```

### Java (TabValidations.java)

```java
@ValidationContext(Tab.class)
public class TabValidations {

    @Constraint(
        name = "TabElementIsFlex",
        message = "Element of tab must be of type Flex"
    )
    public ValidationRule tabElementIsFlex() {
        return (element, ctx) -> {
            Tab self = (Tab) element;
            
            VisualElement tabElement = self.getElement();
            
            if (tabElement instanceof Flex) {
                return ValidationResult.pass();
            }
            
            return ValidationResult.fail(
                "TabElementIsFlex",
                "Element of tab " + self.getName() + " must be of type Flex.",
                Severity.ERROR,
                self
            );
        };
    }

    @Constraint(
        name = "TabElementHasLabelOrIcon",
        message = "Tab group must either have a label or an icon"
    )
    public ValidationRule tabElementHasLabelOrIcon() {
        return (element, ctx) -> {
            Tab self = (Tab) element;
            
            VisualElement tabElement = self.getElement();
            if (tabElement == null) {
                return ValidationResult.pass();
            }
            
            String label = tabElement.getLabel();
            boolean hasLabel = label != null && !label.trim().isEmpty();
            boolean hasIcon = tabElement.getIcon() != null;
            
            if (hasLabel || hasIcon) {
                return ValidationResult.pass();
            }
            
            String fqName = ctx.call(self, "getFQName");
            return ValidationResult.fail(
                "TabElementHasLabelOrIcon",
                "Tab group " + fqName + " must either have a label or an icon.",
                Severity.ERROR,
                self
            );
        };
    }
}
```

## Test Cases

### TabElementIsFlex

| Test Case | Element Type | Expected |
|-----------|--------------|----------|
| Element is Flex | Flex | PASS |
| Element is Table | Table | FAIL |
| Element is Button | Button | FAIL |
| Element is null | null | FAIL |

### TabElementHasLabelOrIcon

| Test Case | Element | Label | Icon | Expected |
|-----------|---------|-------|------|----------|
| Has label | Flex | "Tab1" | null | PASS |
| Has icon | Flex | null | Icon | PASS |
| Has both | Flex | "Tab1" | Icon | PASS |
| Neither | Flex | null | null | FAIL |
| Empty label | Flex | "" | null | FAIL |
| Null element | null | - | - | PASS |

## Notes

- The label/icon validation checks the `element`'s properties, not the `Tab`'s own label/icon
- A tab's element determines both the content of the tab and its header display
- Tabs are typically grouped within a `TabController` or similar container
