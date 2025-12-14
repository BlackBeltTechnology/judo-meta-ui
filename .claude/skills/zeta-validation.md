# Zeta Validation Skill

This skill helps create Zeta validation rules and tests for judo-meta-ui EMF models.

**IMPORTANT: Always use constants for constraint names, critique names, guard method names, and satisfies constraint references. Never use string literals directly in annotations or ValidationResult calls.**

## When to Use

Use this skill when the user asks to:
- Create a new validation rule/constraint
- Add validation for a UI element type
- Write validation tests
- Migrate EVL validation to Java
- Document validation rules

## Constants Naming Convention

Always define constants for all names used in annotations and validation results:

| Type | Constant Prefix | Example EVL Name | Constant Name |
|------|-----------------|------------------|---------------|
| Constraint | `CONSTRAINT_` | `ButtonHasLabelOrIcon` | `CONSTRAINT_BUTTON_HAS_LABEL_OR_ICON` |
| Critique | `CRITIQUE_` | `ElementShouldHaveDescription` | `CRITIQUE_ELEMENT_SHOULD_HAVE_DESCRIPTION` |
| Guard | `GUARD_` | `isInTable` | `GUARD_IS_IN_TABLE` |
| Satisfies | Use referenced `CONSTRAINT_` | `HasName` | `CONSTRAINT_HAS_NAME` |

**Conversion rule:** PascalCase → UPPER_SNAKE_CASE

## Project Structure

```
model/src/main/java/hu/blackbelt/judo/meta/ui/validation/
├── UiJavaValidator.java           # Main validator (register new classes here)
├── UiModelProvider.java           # Model provider interface
├── extensions/
│   └── NamedElementExtensions.java # Extension methods
└── rules/
    ├── ActionValidations.java
    ├── ButtonValidations.java
    ├── ButtonGroupValidations.java
    ├── ColumnValidations.java
    ├── IconImageValidations.java
    ├── LabelValidations.java
    ├── NamedElementValidations.java
    ├── NavigationItemValidations.java
    └── TabValidations.java

model/src/main/epsilon/validations/
├── ui.evl                         # Main EVL file (imports all others)
├── action.evl
├── button.evl
├── actionGroup.evl
├── column.evl
├── iconImage.evl
├── label.evl
├── namedElement.evl
├── navigationItem.evl
└── tab.evl

model-test/src/test/java/hu/blackbelt/judo/meta/ui/runtime/
└── UiValidationTest.java          # Parameterized tests for EVL and Java

docs/validation/
├── README.md                      # Overview and index
├── action.md
├── button.md
├── button-group.md
├── column.md
├── icon-image.md
├── label.md
├── named-element.md
├── navigation-item.md
└── tab.md
```

## Creating a New Validation Rule

### Step 1: Java Validation Class

Create or update in `model/src/main/java/hu/blackbelt/judo/meta/ui/validation/rules/`:

```java
package hu.blackbelt.judo.meta.ui.validation.rules;

import hu.blackbelt.judo.meta.ui.YourType;
import hu.blackbelt.judo.zeta.annotation.Constraint;
import hu.blackbelt.judo.zeta.annotation.ValidationContext;
import hu.blackbelt.judo.zeta.validation.core.Severity;
import hu.blackbelt.judo.zeta.validation.core.ValidationResult;
import hu.blackbelt.judo.zeta.validation.core.ValidationRule;

@ValidationContext(YourType.class)
public class YourTypeValidations {

    // Constraint names
    public static final String CONSTRAINT_YOUR_CONSTRAINT_NAME = "YourConstraintName";

    @Constraint(
        name = CONSTRAINT_YOUR_CONSTRAINT_NAME,
        message = "Error message"
    )
    public ValidationRule yourConstraintName() {
        return (element, ctx) -> {
            YourType self = (YourType) element;
            
            if (/* valid condition */) {
                return ValidationResult.pass();
            }
            
            String fqName = ctx.call(self, "getFQName");
            return ValidationResult.fail(
                CONSTRAINT_YOUR_CONSTRAINT_NAME,
                "Message for " + fqName,
                Severity.ERROR,
                self
            );
        };
    }
}
```

### Step 2: Register in UiJavaValidator

Add to `UiJavaValidator.java`:

```java
registry.register(YourTypeValidations.class);
```

### Step 3: EVL Validation (Must Match Java)

Create `model/src/main/epsilon/validations/yourType.evl`:

```evl
context UI!ui::YourType {

    constraint YourConstraintName {
        check: /* condition */
        message: "Message for " + self.getFQName()
    }
}
```

Import in `ui.evl`:

```evl
import "yourType.evl";
```

### Step 4: Parameterized Test

Add to `UiValidationTest.java`:

```java
@ParameterizedTest(name = "testYourConstraintName [{0}]")
@EnumSource(ValidatorType.class)
void testYourConstraintName(ValidatorType type) throws Exception {
    this.validatorType = type;

    YourType invalid = newYourTypeBuilder()
            .withName("Invalid")
            .build();

    PageContainer container = newPageContainerBuilder()
            .withName("Container")
            .withChildren(invalid)
            .build();

    Application app = newApplicationBuilder()
            .withName("APP")
            .withPageContainers(container)
            .build();

    uiModel.addContent(app);

    runValidation(
            ImmutableList.of(YourTypeValidations.CONSTRAINT_YOUR_CONSTRAINT_NAME),
            ImmutableList.of()
    );
}
```

### Step 5: Documentation

Create/update `docs/validation/your-type.md`.

## Key Annotations

| Annotation | Purpose | Example |
|------------|---------|---------|
| `@ValidationContext` | Element type for validator | `@ValidationContext(Button.class)` |
| `@Constraint` | Error-level rule | `@Constraint(name = CONSTRAINT_NAME, message = "...")` |
| `@Critique` | Warning-level rule | `@Critique(name = CRITIQUE_NAME, message = "...")` |
| `@Guard` | Conditional execution | `@Guard(method = GUARD_METHOD_NAME)` |
| `@Satisfies` | Rule dependency | `@Satisfies(constraints = {CONSTRAINT_OTHER_RULE})` |

## Common Patterns

### Label or Icon Required
```java
public static final String CONSTRAINT_ELEMENT_HAS_LABEL_OR_ICON = "ElementHasLabelOrIcon";

@Constraint(
    name = CONSTRAINT_ELEMENT_HAS_LABEL_OR_ICON,
    message = "Element must have label or icon"
)
public ValidationRule elementHasLabelOrIcon() {
    return (element, ctx) -> {
        MyElement self = (MyElement) element;
        
        String label = self.getLabel();
        boolean hasLabel = label != null && !label.trim().isEmpty();
        boolean hasIcon = self.getIcon() != null;
        
        if (hasLabel || hasIcon) {
            return ValidationResult.pass();
        }
        
        String fqName = ctx.call(self, "getFQName");
        return ValidationResult.fail(
            CONSTRAINT_ELEMENT_HAS_LABEL_OR_ICON,
            "Element " + fqName + " must have label or icon.",
            Severity.ERROR,
            self
        );
    };
}
```

### Required Property
```java
public static final String CONSTRAINT_ELEMENT_HAS_PROPERTY = "ElementHasProperty";

@Constraint(
    name = CONSTRAINT_ELEMENT_HAS_PROPERTY,
    message = "Element must have property defined"
)
public ValidationRule elementHasProperty() {
    return (element, ctx) -> {
        MyElement self = (MyElement) element;
        
        if (self.getProperty() != null) {
            return ValidationResult.pass();
        }
        
        String fqName = ctx.call(self, "getFQName");
        return ValidationResult.fail(
            CONSTRAINT_ELEMENT_HAS_PROPERTY,
            "Element " + fqName + " must have property defined.",
            Severity.ERROR,
            self
        );
    };
}
```

### Guarded (Conditional)
```java
public static final String CONSTRAINT_COLUMN_HAS_LABEL = "ColumnHasLabel";
public static final String GUARD_IS_IN_TABLE = "isInTable";

@Constraint(
    name = CONSTRAINT_COLUMN_HAS_LABEL,
    message = "Column must have label"
)
@Guard(method = GUARD_IS_IN_TABLE)
public ValidationRule columnHasLabel() {
    return (element, ctx) -> {
        // Only runs when guard returns true
        Column self = (Column) element;
        // ... validation logic
    };
}

public boolean isInTable(EObject element, hu.blackbelt.judo.zeta.validation.core.ValidationContext ctx) {
    return element.eContainer() instanceof Table;
}
```

### With Dependencies (@Satisfies)
```java
public static final String CONSTRAINT_HAS_NAME = "HasName";
public static final String CONSTRAINT_NAME_IS_UNIQUE = "NameIsUnique";

@Constraint(
    name = CONSTRAINT_HAS_NAME,
    message = "Element must have name"
)
public ValidationRule hasName() {
    return (element, ctx) -> {
        // ... check name exists
    };
}

@Constraint(
    name = CONSTRAINT_NAME_IS_UNIQUE,
    message = "Name must be unique"
)
@Satisfies(constraints = {CONSTRAINT_HAS_NAME})
public ValidationRule nameIsUnique() {
    return (element, ctx) -> {
        // Safe - hasName already passed
        // ... check uniqueness
    };
}
```

### Uniqueness Check
```java
public static final String CONSTRAINT_NAMED_ELEMENT_IS_UNIQUE = "NamedElementIsUnique";

@Constraint(
    name = CONSTRAINT_NAMED_ELEMENT_IS_UNIQUE,
    message = "Named element must be unique in container"
)
public ValidationRule namedElementIsUnique() {
    return (element, ctx) -> {
        NamedElement self = (NamedElement) element;
        
        if (self.eContainer() == null || self.getName() == null) {
            return ValidationResult.pass();
        }
        
        String selfNameLower = self.getName().toLowerCase();
        
        for (EObject sibling : self.eContainer().eContents()) {
            if (sibling == self) continue;
            if (sibling instanceof NamedElement) {
                NamedElement other = (NamedElement) sibling;
                if (other.getName() != null && 
                    other.getName().toLowerCase().equals(selfNameLower)) {
                    return ValidationResult.fail(
                        CONSTRAINT_NAMED_ELEMENT_IS_UNIQUE,
                        "Duplicate name: " + self.getName(),
                        Severity.ERROR,
                        self
                    );
                }
            }
        }
        return ValidationResult.pass();
    };
}
```

### Warning (Critique)
```java
public static final String CRITIQUE_ELEMENT_SHOULD_HAVE_DESCRIPTION = "ElementShouldHaveDescription";

@Critique(
    name = CRITIQUE_ELEMENT_SHOULD_HAVE_DESCRIPTION,
    message = "Element should have description"
)
public ValidationRule elementShouldHaveDescription() {
    return (element, ctx) -> {
        MyElement self = (MyElement) element;
        
        if (self.getDescription() != null && !self.getDescription().isEmpty()) {
            return ValidationResult.pass();
        }
        
        String fqName = ctx.call(self, "getFQName");
        return ValidationResult.warn(
            CRITIQUE_ELEMENT_SHOULD_HAVE_DESCRIPTION,
            "Element " + fqName + " should have description.",
            self
        );
    };
}
```

## Test Assertions

```java
// Expect specific errors (use constants)
runValidation(
    ImmutableList.of(ButtonValidations.CONSTRAINT_BUTTON_HAS_LABEL_OR_ICON),
    ImmutableList.of()
);

// Expect no errors (valid model)
runValidation(ImmutableList.of(), ImmutableList.of());

// Expect warnings (use constants)
runValidation(
    ImmutableList.of(),
    ImmutableList.of(MyValidations.CRITIQUE_ELEMENT_SHOULD_HAVE_DESCRIPTION)
);
```

## Best Practices

1. **Always use constants** - Define `public static final String` constants for all constraint names, critique names, guard method names
2. **Use UPPER_SNAKE_CASE** - Convert PascalCase names to UPPER_SNAKE_CASE constants
3. **Prefix appropriately** - Use `CONSTRAINT_`, `CRITIQUE_`, `GUARD_` prefixes
4. **Reference constants in tests** - Import validation classes and use their constants
5. **Match EVL names exactly** - The constant value must match the EVL constraint name

## EVL Migration Quick Reference

| EVL | Java with Constants |
|-----|---------------------|
| `constraint ButtonHasLabel { }` | `public static final String CONSTRAINT_BUTTON_HAS_LABEL = "ButtonHasLabel";`<br>`@Constraint(name = CONSTRAINT_BUTTON_HAS_LABEL, ...)` |
| `critique ShouldHaveDesc { }` | `public static final String CRITIQUE_SHOULD_HAVE_DESC = "ShouldHaveDesc";`<br>`@Critique(name = CRITIQUE_SHOULD_HAVE_DESC, ...)` |
| `guard: self.satisfies("HasName")` | `public static final String CONSTRAINT_HAS_NAME = "HasName";`<br>`@Satisfies(constraints = {CONSTRAINT_HAS_NAME})` |
| `guard: self.isInTable()` | `public static final String GUARD_IS_IN_TABLE = "isInTable";`<br>`@Guard(method = GUARD_IS_IN_TABLE)` |

## References

- [Judo Zeta GitHub](https://github.com/BlackBeltTechnology/judo-zeta)
- [Validation Guide](https://github.com/BlackBeltTechnology/judo-zeta/blob/develop/docs/validation/index.md)
- [Project Validation Docs](docs/validation/README.md)
