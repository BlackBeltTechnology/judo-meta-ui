# Action Validation

Validation rules for `Action` elements.

## Constraints

### ActionContainerSameWithActionDefinition

**Severity:** ERROR

**Description:** Ensures that an action's container matches its referenced actionDefinition's container. This maintains consistency between the action and its definition within the page hierarchy.

**Check:**
- If container is `NavigationController`: PASS (no restriction)
- If container is `PageDefinition`: The page container must match the actionDefinition's page container

**Message:** `Page Container of action ID: {id} Name: {fqName} have to match with the referenced actionDefinition's page container. ({pageContainerName} -- {actionDefPageContainerName})`

**Example - Invalid:**
```
PageContainer1
└── ActionDefinition1

PageContainer2
└── PageDefinition
    └── Action (actionDefinition: ActionDefinition1)  ← ERROR: containers don't match
```

**Example - Valid:**
```
PageContainer1
├── ActionDefinition1
└── PageDefinition
    └── Action (actionDefinition: ActionDefinition1)  ← OK: same container
```

**Example - Valid (NavigationController):**
```
NavigationController
└── Action (actionDefinition: any)  ← OK: NavigationController exempt
```

## Implementation

### EVL (action.evl)

```evl
context UI!ui::Action {

    constraint ActionContainerSameWithActionDefinition {
        check: self.eContainer.isKindOf(UI!ui::NavigationController) or
        (self.eContainer.isKindOf(UI!ui::PageDefinition) and
        (self.eContainer.container == self?.actionDefinition?.eContainer or 
         self.eContainer.container == self?.actionDefinition?.eContainer?.getPageContainer()))
        message: "Page Container of action ID: " + self.getId() + 
            " Name: " + self.getFQName() + 
            " have to match with the referenced actionDefinition's page container. (" + 
            self.eContainer.container?.name + " -- " + 
            self?.actionDefinition?.eContainer?.getPageContainer()?.name + ")"
    }
}
```

### Java (ActionValidations.java)

```java
@ValidationContext(Action.class)
public class ActionValidations {

    @Constraint(
        name = "ActionContainerSameWithActionDefinition",
        message = "Page Container of action must match with the referenced actionDefinition's page container"
    )
    public ValidationRule actionContainerSameWithActionDefinition() {
        return (element, ctx) -> {
            Action self = (Action) element;
            EObject container = self.eContainer();
            
            // NavigationController exempt
            if (container instanceof NavigationController) {
                return ValidationResult.pass();
            }
            
            if (container instanceof PageDefinition) {
                PageDefinition pageDefinition = (PageDefinition) container;
                ActionDefinition actionDefinition = self.getActionDefinition();
                
                if (actionDefinition == null) {
                    return ValidationResult.pass();
                }
                
                PageContainer pageContainer = pageDefinition.getContainer();
                PageContainer actionDefPageContainer = getPageContainer(actionDefinition.eContainer());
                
                if (pageContainer == actionDefPageContainer) {
                    return ValidationResult.pass();
                }
                
                return ValidationResult.fail(...);
            }
            
            return ValidationResult.pass();
        };
    }

    private PageContainer getPageContainer(EObject element) {
        if (element == null) return null;
        if (element instanceof PageContainer) return (PageContainer) element;
        return getPageContainer(element.eContainer());
    }
}
```

## Test Cases

| Test Case | Input | Expected |
|-----------|-------|----------|
| Action in NavigationController | Action in NavigationController | PASS |
| Matching containers | Action and ActionDef in same PageContainer | PASS |
| Mismatched containers | Action in PC1, ActionDef in PC2 | FAIL |
| No actionDefinition | Action with null actionDefinition | PASS |
| Nested page container | ActionDef in nested container | Check hierarchy |
