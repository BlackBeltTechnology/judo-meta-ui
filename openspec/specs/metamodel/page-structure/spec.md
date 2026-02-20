# Page Structure, Theming & Authentication Specification

## Purpose
Defines the top-level application structure: Application root element, PageDefinition, PageContainer, NavigationController/NavigationItem hierarchy, Theme, and Authentication/Claim configuration. These elements form the skeletal structure of a generated UI application. Implemented in `model/model/ui.ecore`.

## Source Files

- Metamodel: `model/model/ui.ecore`
- Validation: `model/src/main/epsilon/validations/pageDefinition.evl` (placeholder), `model/src/main/epsilon/validations/navigationItem.evl`

## Requirements

### Requirement: Application as Root Element

Application SHALL be the root element of a UI model, containing pages, navigation, data elements, data types, enumeration types, MIME types, theme, authentication, and annotations. Application is the only NamedElement that does not require a parent container.

#### Scenario: Construct a complete application

**Given** an Application named `"MyApp"` with `actor` referencing ClassType `"User"` and `menuLayout` set to `VERTICAL`
**When** PageDefinitions, a NavigationController, DataTypes, EnumerationTypes, and a Theme are added
**Then** the Application's `pages`, `navigationController`, `dataTypes`, `enumerationTypes`, and `theme` references are populated
**And** the Application passes validation without a container error

#### Scenario: Application needs no container

**Given** an Application element at the root of the model with no parent container
**When** the model is validated via EVL
**Then** no "have to be presented in container" error is produced for the Application

---

### Requirement: PageDefinition Structure

A PageDefinition SHALL contain exactly one PageContainer (mandatory) and zero or more page-level Actions. It SHALL reference a DataElement and optionally reference selector pages.

#### Scenario: Construct a page definition with data binding

**Given** a PageDefinition named `"OrderPage"` with `dataElement` referencing a ClassType `"Order"`, `isDashboard` set to `false`, and a PageContainer of type `FORM`
**When** the PageDefinition is added to an Application's `pages`
**Then** the PageDefinition's `container` is the PageContainer
**And** `dataElement` resolves to the `"Order"` ClassType
**And** `isDashboard` is `false`

#### Scenario: Page as dialog

**Given** a PageDefinition with `isOpenInDialog` set to `true` and `dialogSize` set to `MD`
**When** the page display mode is queried
**Then** `isOpenInDialog` is `true`
**And** `dialogSize` is `MD`

#### Scenario: Page with selector references

**Given** a PageDefinition `"OrderPage"` with `itemSelector` referencing PageDefinition `"OrderSelectorPage"` and `relationSelector` referencing PageDefinition `"CustomerSelectorPage"`
**When** the page's selector pages are queried
**Then** `itemSelector` resolves to `"OrderSelectorPage"`
**And** `relationSelector` resolves to `"CustomerSelectorPage"`

---

### Requirement: PageContainer Configuration

PageContainer SHALL extend Flex and add page-specific configuration: `type` (TABLE, FORM, VIEW), `titleFrom` (LABEL, ATTRIBUTE), `onInit` action, `templateAction`, `titleAttribute`, and additional mask attributes/relations.

#### Scenario: Form page container with initialization action

**Given** a PageContainer with `type` set to `FORM`, `titleFrom` set to `ATTRIBUTE`, `titleAttribute` referencing an AttributeType `"orderNumber"`
**And** `onInit` set to a RefreshActionDefinition
**When** the page initializes
**Then** `type` is `FORM`, `titleFrom` is `ATTRIBUTE`
**And** `titleAttribute` resolves to `"orderNumber"` for dynamic page title
**And** `onInit` executes the RefreshActionDefinition on page load

#### Scenario: Table page container

**Given** a PageContainer with `type` set to `TABLE`
**When** the page container type is queried
**Then** `type` is `TABLE` indicating the page primarily displays a data table

---

### Requirement: Navigation Hierarchy

NavigationController SHALL contain NavigationItems in a hierarchical tree. Each NavigationItem SHALL reference a target PageDefinition or contain an actionDefinition, and SHALL support nested sub-items.

#### Scenario: Build navigation hierarchy

**Given** a NavigationController with two top-level NavigationItems: `"Orders"` targeting `"OrderListPage"` and `"Settings"` with a nested NavigationItem `"Users"` targeting `"UserListPage"`
**When** the navigation tree is traversed
**Then** the NavigationController's `items` contains `"Orders"` and `"Settings"`
**And** `"Settings"` has a child item `"Users"` with `target` resolving to `"UserListPage"`

#### Scenario: Navigation item must have label or icon

**Given** a NavigationItem with empty `label` and no `icon`
**When** the model is validated via EVL
**Then** validation produces an error: "Navigation item {FQName} must either have a label or an icon."

---

### Requirement: Theme Configuration

Application SHALL support an optional Theme with `textColor`, `primaryColor`, `secondaryColor`, and `backgroundColor` string attributes.

#### Scenario: Configure application theme

**Given** an Application with a Theme having `primaryColor` set to `"#1976d2"`, `secondaryColor` set to `"#dc004e"`, `textColor` set to `"#333333"`, and `backgroundColor` set to `"#ffffff"`
**When** the theme colors are queried
**Then** all four color values are returned as configured

---

### Requirement: Authentication Configuration

Application SHALL support an optional Authentication with a `realm` string and Claim children that map ClaimTypes (UNDEFINED, EMAIL, USERNAME) to AttributeTypes.

#### Scenario: Configure authentication with claims

**Given** an Application with Authentication having `realm` set to `"my-realm"` and two Claims: one with `claimType` `EMAIL` referencing AttributeType `"emailAddress"`, one with `claimType` `USERNAME` referencing AttributeType `"userName"`
**When** the authentication configuration is queried
**Then** `realm` is `"my-realm"`
**And** `claims` contains two Claim instances with the expected claimType-to-attribute mappings

---

### Requirement: FQN Resolution for Page Structure

Application SHALL use its simple name as FQN (no parent prefix). Theme SHALL be resolved as `appName::Theme`. All other NamedElements within Application SHALL use `::` separator.

#### Scenario: Resolve FQN for application and theme

**Given** an Application named `"MyApp"` with a Theme
**When** FQN resolution is performed
**Then** the Application's FQN is `"MyApp"`
**And** the Theme's FQN is `"MyApp::Theme"`

## Cross-References

- Layout system (Flex, which PageContainer extends): see [layout-system](../layout-system/spec.md)
- Actions and navigation: see [action-system-core](../action-system-core/spec.md)
- Data elements: see [data-model-structure](../data-model-structure/spec.md)
- Data types and enumerations: see [data-primitives](../data-primitives/spec.md)
- Validation rules: see [evl-rules](../../validation/evl-rules/spec.md)
- FQN resolver: see [osgi-and-cli](../../runtime/osgi-and-cli/spec.md)
