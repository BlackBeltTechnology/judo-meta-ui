## ADDED Requirements

### Requirement: Derived page container element lists

`PageContainer.getTables()`, `getLinks()` and `getButtons()` SHALL return the elements of exactly that type whose `getPageContainer()` is the container, sorted by fully qualified name (ties in document order), computed from the container's own contents rather than an application-wide scan.

#### Scenario: Same result as the former application-wide implementation
- **WHEN** the derived lists are computed for every page container of the React itest UI models
- **THEN** each list has the same elements in the same fully-qualified-name order as the former application-wide scan

#### Scenario: Cost proportional to the container
- **WHEN** a generator calls `getTables()`, `getLinks()`, `getButtons()` or `getAllActionDefinitions()` once per page container
- **THEN** the total work is proportional to the model size, not to page containers × model size

### Requirement: Derived action definitions of a page container

`PageContainer.getAllActionDefinitions()` SHALL return the autocomplete range actions of the container's links and the actions and pre-fetch actions of its buttons, sorted by fully qualified name.

#### Scenario: Actions of links and buttons
- **WHEN** a container has a link with an autocomplete range action and a button with an action and a pre-fetch action
- **THEN** all three action definitions are returned, ordered by fully qualified name
