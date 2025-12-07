# Zeta Validation Skill

This skill helps create and describe proper Zeta validation rules and tests for the judo-meta-ui module.

## Overview

Judo Zeta is an annotation-based Java validation framework for EMF models. It provides compile-time type safety, IDE support, and parallel execution capabilities.

## Creating a Validation Rule

### Step 1: Create the Validation Class

Location: `model/src/main/java/hu/blackbelt/judo/meta/ui/validation/rules/`

```java
package hu.blackbelt.judo.meta.ui.validation.rules;

import hu.blackbelt.judo.meta.ui.YourElementType;
import hu.blackbelt.judo.zeta.annotation.Constraint;
import hu.blackbelt.judo.zeta.annotation.Critique;
import hu.blackbelt.judo.zeta.annotation.Guard;
import hu.blackbelt.judo.zeta.annotation.Satisfies;
import hu.blackbelt.judo.zeta.annotation.ValidationContext;
import hu.blackbelt.judo.zeta.validation.core.Severity;
import hu.blackbelt.judo.zeta.validation.core.ValidationResult;
import hu.blackbelt.judo.zeta.validation.core.ValidationRule;
import org.eclipse.emf.ecore.EObject;

/**
 * Validation rules for YourElementType.
 */
@ValidationContext(YourElementType.class)
public class YourElementTypeValidations {

    /**
     * Constraint: YourConstraintName
     * 
     * <p>Description of what this constraint validates</p>
     */
    @Constraint(
        name = "YourConstraintName",
        message = "Default error message"
    )
    public ValidationRule yourConstraintName() {
        return (element, ctx) -> {
            YourElementType self = (YourElementType) element;
            
            // Your validation logic here
            if (/* condition is valid */) {
                return ValidationResult.pass();
            }
            
            String fqName = ctx.call(self, "getFQName");
            return ValidationResult.fail(
                "YourConstraintName",
                "Error message for " + fqName,
                Severity.ERROR,
                self
            );
        };
    }
}
```

### Step 2: Register in UiJavaValidator

Add your validation class to `model/src/main/java/hu/blackbelt/judo/meta/ui/validation/UiJavaValidator.java`:

```java
registry.register(YourElementTypeValidations.class);
```

### Step 3: Create Corresponding EVL Rule

Location: `model/src/main/epsilon/validations/yourElementType.evl`

```evl
context UI!ui::YourElementType {

    constraint YourConstraintName {
        check: /* your check expression */
        message: "Error message for " + self.getFQName()
    }
}
```

Import in `model/src/main/epsilon/validations/ui.evl`:

```evl
import "yourElementType.evl";
```

### Step 4: Create Test

Location: `model-test/src/test/java/hu/blackbelt/judo/meta/ui/runtime/UiValidationTest.java`

```java
@ParameterizedTest(name = "testYourConstraintName [{0}]")
@EnumSource(ValidatorType.class)
void testYourConstraintName(ValidatorType type) throws Exception {
    this.validatorType = type;

    // Create invalid model element
    YourElementType invalidElement = newYourElementTypeBuilder()
            .withName("InvalidElement")
            // missing required property
            .build();

    PageContainer container = newPageContainerBuilder()
            .withName("Container")
            .withChildren(invalidElement)
            .build();

    Application app = newApplicationBuilder()
            .withName("APP")
            .withPageContainers(container)
            .build();

    uiModel.addContent(app);

    runValidation(
            ImmutableList.of("YourConstraintName"),  // Expected errors
            ImmutableList.of()                        // Expected warnings
    );
}

@ParameterizedTest(name = "testYourConstraintNameValid [{0}]")
@EnumSource(ValidatorType.class)
void testYourConstraintNameValid(ValidatorType type) throws Exception {
    this.validatorType = type;

    // Create valid model element
    YourElementType validElement = newYourElementTypeBuilder()
            .withName("ValidElement")
            .withRequiredProperty("value")  // has required property
            .build();

    PageContainer container = newPageContainerBuilder()
            .withName("Container")
            .withChildren(validElement)
            .build();

    Application app = newApplicationBuilder()
            .withName("APP")
            .withPageContainers(container)
            .build();

    uiModel.addContent(app);

    runValidation(
            ImmutableList.of(),  // No expected errors
            ImmutableList.of()   // No expected warnings
    );
}
```

## Annotation Reference

### @ValidationContext

Marks a class as validator for a specific element type:

```java
@ValidationContext(Button.class)
public class ButtonValidations { }
```

### @Constraint

Defines an error-level rule (must be fixed):

```java
@Constraint(
    name = "ConstraintName",
    message = "Error message"
)
public ValidationRule constraintName() {
    return (element, ctx) -> { ... };
}
```

### @Critique

Defines a warning-level rule (recommendation):

```java
@Critique(
    name = "CritiqueName",
    message = "Warning message"
)
public ValidationRule critiqueName() {
    return (element, ctx) -> {
        // Return ValidationResult.warn() for warnings
    };
}
```

### @Guard

Conditional execution - only run rule when guard returns true:

```java
@Constraint(name = "RuleName", message = "...")
@Guard(method = "guardMethodName")
public ValidationRule ruleName() { ... }

public boolean guardMethodName(EObject element, hu.blackbelt.judo.zeta.validation.core.ValidationContext ctx) {
    return /* condition */;
}
```

### @Satisfies

Dependency - only run rule if dependent rule passed:

```java
@Constraint(name = "DependentRule", message = "...")
@Satisfies(constraints = {"PrerequisiteRule"})
public ValidationRule dependentRule() { ... }
```

## Common Validation Patterns

### Label or Icon Required

```java
@Constraint(
    name = "ElementHasLabelOrIcon",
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
            "ElementHasLabelOrIcon",
            "Element " + fqName + " must have label or icon.",
            Severity.ERROR,
            self
        );
    };
}
```

### Required Property

```java
@Constraint(
    name = "ElementHasProperty",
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
            "ElementHasProperty",
            "Element " + fqName + " must have property defined.",
            Severity.ERROR,
            self
        );
    };
}
```

### Uniqueness Check

```java
@Constraint(
    name = "ElementIsUnique",
    message = "Element name must be unique"
)
public ValidationRule elementIsUnique() {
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
                        "ElementIsUnique",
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

### Guarded Validation (Conditional)

```java
@Constraint(
    name = "ConditionalRule",
    message = "..."
)
@Guard(method = "shouldValidate")
public ValidationRule conditionalRule() {
    return (element, ctx) -> {
        // Only runs when shouldValidate returns true
    };
}

public boolean shouldValidate(EObject element, hu.blackbelt.judo.zeta.validation.core.ValidationContext ctx) {
    MyElement self = (MyElement) element;
    return self.eContainer() instanceof Table;  // Only validate when in Table
}
```

### Type Check

```java
@Constraint(
    name = "ElementTypeMustBeFlex",
    message = "Element must be of type Flex"
)
public ValidationRule elementTypeMustBeFlex() {
    return (element, ctx) -> {
        Container self = (Container) element;
        
        if (self.getChild() instanceof Flex) {
            return ValidationResult.pass();
        }
        
        return ValidationResult.fail(
            "ElementTypeMustBeFlex",
            "Element " + self.getName() + " must be of type Flex.",
            Severity.ERROR,
            self
        );
    };
}
```

## Test Patterns

### Test Invalid Case (Expects Error)

```java
@ParameterizedTest(name = "testConstraintFails [{0}]")
@EnumSource(ValidatorType.class)
void testConstraintFails(ValidatorType type) throws Exception {
    this.validatorType = type;

    // Create model that violates constraint
    Element invalid = newElementBuilder()
            .withName("Invalid")
            // Missing required property
            .build();

    // Add to container hierarchy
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
            ImmutableList.of("ConstraintName"),  // Expected error
            ImmutableList.of()
    );
}
```

### Test Valid Case (No Error)

```java
@ParameterizedTest(name = "testConstraintPasses [{0}]")
@EnumSource(ValidatorType.class)
void testConstraintPasses(ValidatorType type) throws Exception {
    this.validatorType = type;

    // Create model that satisfies constraint
    Element valid = newElementBuilder()
            .withName("Valid")
            .withRequiredProperty("value")
            .build();

    PageContainer container = newPageContainerBuilder()
            .withName("Container")
            .withChildren(valid)
            .build();

    Application app = newApplicationBuilder()
            .withName("APP")
            .withPageContainers(container)
            .build();

    uiModel.addContent(app);

    runValidation(
            ImmutableList.of(),  // No errors expected
            ImmutableList.of()
    );
}
```

## Documentation

After creating a validation rule, document it in `docs/validation/`:

1. Create or update the element-specific file (e.g., `button.md`)
2. Include:
   - Constraint name and severity
   - Description
   - Guard conditions (if any)
   - Check logic
   - Error message format
   - Valid/invalid examples
   - EVL and Java implementation
   - Test cases table

## References

- [Judo Zeta Framework](https://github.com/BlackBeltTechnology/judo-zeta)
- [Validation Documentation](https://github.com/BlackBeltTechnology/judo-zeta/blob/develop/docs/validation/index.md)
- [EVL Migration Guide](https://github.com/BlackBeltTechnology/judo-zeta/blob/develop/docs/validation/evl-comparison/migration-guide.md)
