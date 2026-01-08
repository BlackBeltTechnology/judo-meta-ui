# NamedElement Validation

Validation rules for `NamedElement` - the base type for all named UI elements.

## Constraints

### NamedElementIsUniqueInItsContainer

**Severity:** ERROR

**Description:** Ensures that named elements have unique names within their container (case-insensitive comparison).

**Guard:** Element has a container (`eContainer != null`)

**Check:** No other `NamedElement` in the same container has the same name (case-insensitive)

**Message:** `Named element {fqName} is not unique in its container {containerFqName}`

**Example - Invalid:**
```
Application
├── Page1         (name: "dashboard")
└── Page2         (name: "Dashboard")  ← ERROR: duplicate name
```

**Example - Valid:**
```
Application
├── Page1         (name: "dashboard")
└── Page2         (name: "settings")   ← OK: unique names
```

---

### NamedElementHaveToBeInApplication

**Severity:** ERROR

**Description:** Ensures that all named elements are contained within the application hierarchy.

**Check:** Element has a container OR element is an `Application` instance

**Message:** `Named element {name} have to be presented in container`

**Example - Invalid:**
```
// Orphan element not in any container
PageDefinition (name: "orphanPage", container: null)  ← ERROR
```

**Example - Valid:**
```
Application
└── PageContainer
    └── PageDefinition (name: "myPage")  ← OK: has container
```

## Implementation

### EVL (namedElement.evl)

```evl
context UI!ui::NamedElement {

    constraint NamedElementIsUniqueInItsContainer {
        guard: self.eContainer.isDefined()
        check: not self.eContainer.eContents.excluding(self)
            .select(c | c.isKindOf(UI!ui::NamedElement))
            .exists(ne | ne.name.toLowerCase() == self.name.toLowerCase())
        message: "Named element " + self.getFQName() + 
                 " is not unique in its container " + self.eContainer.getFQName()
    }

    constraint NamedElementHaveToBeInApplication {
        check: self.eContainer.isDefined() or self.isTypeOf(UI!ui::Application)
        message: "Named element " + self.getName() + 
                 " have to be presented in container"
    }
}
```

### Java (NamedElementValidations.java)

```java
@ValidationContext(NamedElement.class)
public class NamedElementValidations {

    @Constraint(
        name = "NamedElementIsUniqueInItsContainer",
        message = "Named element is not unique in its container"
    )
    public ValidationRule namedElementIsUniqueInItsContainer() {
        return (element, ctx) -> {
            NamedElement self = (NamedElement) element;
            
            if (self.eContainer() == null) {
                return ValidationResult.pass();
            }
            
            String selfNameLower = self.getName().toLowerCase();
            
            for (EObject sibling : self.eContainer().eContents()) {
                if (sibling == self) continue;
                if (sibling instanceof NamedElement) {
                    NamedElement other = (NamedElement) sibling;
                    if (other.getName() != null && 
                        other.getName().toLowerCase().equals(selfNameLower)) {
                        return ValidationResult.fail(...);
                    }
                }
            }
            return ValidationResult.pass();
        };
    }

    @Constraint(
        name = "NamedElementHaveToBeInApplication",
        message = "Named element have to be presented in container"
    )
    public ValidationRule namedElementHaveToBeInApplication() {
        return (element, ctx) -> {
            NamedElement self = (NamedElement) element;
            
            if (self.eContainer() != null || self instanceof Application) {
                return ValidationResult.pass();
            }
            
            return ValidationResult.fail(...);
        };
    }
}
```

## Test Cases

| Test Case | Input | Expected |
|-----------|-------|----------|
| Unique names | Elements with different names | PASS |
| Duplicate names (same case) | Two elements named "Page" | FAIL |
| Duplicate names (different case) | "page" and "PAGE" | FAIL |
| Root Application | Application without container | PASS |
| Orphan element | Element without container (not Application) | FAIL |
| Nested element | Element with valid container | PASS |
