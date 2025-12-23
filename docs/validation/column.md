# Column Validation

Validation rules for `Column` elements.

## Constraints

### ColumnHasLabel

**Severity:** ERROR

**Description:** Ensures that columns within a table have a label defined for the column header.

**Guard:** Container is a `Table` instance

**Check:** Column has a non-empty label

**Message:** `Column {fqName} must have a label defined.`

**Example - Invalid:**
```
Table
└── Column (name: "nameCol", label: null)    ← ERROR
└── Column (name: "nameCol", label: "")      ← ERROR
└── Column (name: "nameCol", label: "   ")   ← ERROR (whitespace only)
```

**Example - Valid:**
```
Table
└── Column (name: "nameCol", label: "Name")   ← OK
└── Column (name: "ageCol", label: "Age")     ← OK
```

**Example - Not Applicable:**
```
// Column not in Table (e.g., in some other container)
OtherContainer
└── Column (name: "col", label: null)   ← PASS (guard skips)
```

## Implementation

### EVL (column.evl)

```evl
context UI!ui::Column {

    constraint ColumnHasLabel {
        guard: self.eContainer().isKindOf(UI!ui::Table)
        check: self.label.isDefined() and self.label.trim().length() > 0
        message: "Column " + self.getFQName() + " must have a label defined."
    }
}
```

### Java (ColumnValidations.java)

```java
@ValidationContext(Column.class)
public class ColumnValidations {

    @Constraint(
        name = "ColumnHasLabel",
        message = "Column must have a label defined"
    )
    public ValidationRule columnHasLabel() {
        return (element, ctx) -> {
            Column self = (Column) element;
            
            // Guard: only check if container is Table
            if (!(self.eContainer() instanceof Table)) {
                return ValidationResult.pass();
            }
            
            String label = self.getLabel();
            boolean hasLabel = label != null && !label.trim().isEmpty();
            
            if (hasLabel) {
                return ValidationResult.pass();
            }
            
            String fqName = ctx.call(self, "getFQName");
            return ValidationResult.fail(
                "ColumnHasLabel",
                "Column " + fqName + " must have a label defined.",
                Severity.ERROR,
                self
            );
        };
    }
}
```

## Test Cases

| Test Case | Container | Label | Expected |
|-----------|-----------|-------|----------|
| In Table, has label | Table | "Name" | PASS |
| In Table, null label | Table | null | FAIL |
| In Table, empty label | Table | "" | FAIL |
| In Table, whitespace label | Table | "   " | FAIL |
| Not in Table, no label | Other | null | PASS (guard) |
| Not in Table, has label | Other | "Name" | PASS (guard) |

## Notes

- This validation only applies to columns within a `Table`
- Columns in other contexts (if any) are not validated by this rule
- The label is used as the column header in the rendered table
