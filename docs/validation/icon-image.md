# IconImage Validation

Validation rules for `IconImage` elements.

## Constraints

### IconImageHasIcon

**Severity:** ERROR

**Description:** Ensures that an IconImage element has an icon defined, since its sole purpose is to display an icon.

**Check:** IconImage has an icon reference defined (not null)

**Message:** `Icon image {fqName} must have an icon defined.`

**Example - Invalid:**
```
IconImage (name: "logo", icon: null)  ← ERROR: no icon defined
```

**Example - Valid:**
```
IconImage (name: "logo", icon: companyLogo)  ← OK: has icon
```

## Implementation

### EVL (iconImage.evl)

```evl
context UI!ui::IconImage {

    constraint IconImageHasIcon {
        check: self.icon.isDefined()
        message: "Icon image " + self.getFQName() + " must have an icon defined."
    }
}
```

### Java (IconImageValidations.java)

```java
@ValidationContext(IconImage.class)
public class IconImageValidations {

    @Constraint(
        name = "IconImageHasIcon",
        message = "Icon image must have an icon defined"
    )
    public ValidationRule iconImageHasIcon() {
        return (element, ctx) -> {
            IconImage self = (IconImage) element;
            
            if (self.getIcon() != null) {
                return ValidationResult.pass();
            }
            
            String fqName = ctx.call(self, "getFQName");
            return ValidationResult.fail(
                "IconImageHasIcon",
                "Icon image " + fqName + " must have an icon defined.",
                Severity.ERROR,
                self
            );
        };
    }
}
```

## Test Cases

| Test Case | Icon | Expected |
|-----------|------|----------|
| Has icon | Icon reference | PASS |
| No icon | null | FAIL |

## Notes

- Unlike `Button`, `Label`, and `NavigationItem` which accept either label or icon, `IconImage` specifically requires an icon
- An `IconImage` without an icon serves no purpose and indicates a model error
