# Zeta Validation Skill

This skill helps create Zeta validation rules and tests for judo-meta-ui EMF models.

## When to Use

Use this skill when the user asks to:
- Create a new validation rule/constraint
- Add validation for a UI element type
- Write validation tests
- Migrate EVL validation to Java
- Document validation rules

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

    @Constraint(
        name = "YourConstraintName",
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
                "YourConstraintName",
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
            ImmutableList.of("YourConstraintName"),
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
| `@Constraint` | Error-level rule | `@Constraint(name = "...", message = "...")` |
| `@Critique` | Warning-level rule | `@Critique(name = "...", message = "...")` |
| `@Guard` | Conditional execution | `@Guard(method = "guardMethodName")` |
| `@Satisfies` | Rule dependency | `@Satisfies(constraints = {"OtherRule"})` |

## Common Patterns

### Label or Icon Required
```java
String label = self.getLabel();
boolean hasLabel = label != null && !label.trim().isEmpty();
boolean hasIcon = self.getIcon() != null;
return (hasLabel || hasIcon) ? ValidationResult.pass() : ValidationResult.fail(...);
```

### Required Property
```java
return self.getProperty() != null ? ValidationResult.pass() : ValidationResult.fail(...);
```

### Guarded (Conditional)
```java
@Guard(method = "isInTable")
public ValidationRule rule() { ... }

public boolean isInTable(EObject element, ValidationContext ctx) {
    return element.eContainer() instanceof Table;
}
```

### Uniqueness Check
```java
for (EObject sibling : self.eContainer().eContents()) {
    if (sibling != self && sibling instanceof NamedElement) {
        if (((NamedElement) sibling).getName().equalsIgnoreCase(self.getName())) {
            return ValidationResult.fail(...);
        }
    }
}
return ValidationResult.pass();
```

## Test Assertions

```java
// Expect specific errors
runValidation(ImmutableList.of("ConstraintName"), ImmutableList.of());

// Expect no errors (valid model)
runValidation(ImmutableList.of(), ImmutableList.of());

// Expect warnings
runValidation(ImmutableList.of(), ImmutableList.of("CritiqueName"));
```

## References

- [Judo Zeta GitHub](https://github.com/BlackBeltTechnology/judo-zeta)
- [Validation Guide](https://github.com/BlackBeltTechnology/judo-zeta/blob/develop/docs/validation/index.md)
- [Project Validation Docs](docs/validation/README.md)
