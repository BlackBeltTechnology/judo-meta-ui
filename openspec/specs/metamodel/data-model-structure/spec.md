# Data Model Structure Specification

## Purpose
Defines the data package (`http://blackbelt.hu/judo/meta/ui/data`) that models the business data layer: ClassType, AttributeType, RelationType, OperationType, and their behaviour metadata controlling which CRUD operations are available. This package bridges the UI presentation layer and the backend data layer. Implemented in `model/model/ui.ecore` (data subpackage).

## Source Files

- Metamodel: `model/model/ui.ecore` (data subpackage)
- Generated interfaces: `model/src-gen/hu/blackbelt/judo/meta/ui/data/`

## Requirements

### Requirement: ClassType with Behaviour-Driven Capabilities

ClassType SHALL represent a data class with attributes, relations, and operations. Its `behaviours` list (ClassBehaviourType enum: REFRESH, UPDATE, VALIDATE_UPDATE, DELETE, TEMPLATE) SHALL control which lifecycle operations are available, exposed via boolean convenience operations.

#### Scenario: Query class capabilities from behaviours

**Given** a ClassType `"Order"` with `behaviours` containing `REFRESH`, `UPDATE`, and `DELETE`
**When** the class capability operations are called
**Then** `getIsRefreshable()` returns `true`
**And** `getIsUpdatable()` returns `true`
**And** `getIsDeletable()` returns `true`
**And** `getIsTemplateable()` returns `false`
**And** `getIsUpdateValidatable()` returns `false`

#### Scenario: ClassType metadata attributes

**Given** a ClassType with `isMapped` set to `true`, `isPrincipal` set to `false`, `isActor` set to `false`, `simpleName` set to `"Order"`, and `transferObjectTypeName` set to `"OrderDTO"`
**When** the class metadata is queried
**Then** all attributes return their configured values
**And** `packageNameTokens` provides the package name segments

---

### Requirement: AttributeType with MemberType and Data Binding

AttributeType SHALL reference a DataType and carry metadata including `memberType` (STORED, DERIVED, MAPPED, TRANSIENT, ACCESS), `isReadOnly`, `isFilterable`, `isRequired`, and `isProfilePicture`. Boolean convenience operations SHALL check the member type.

#### Scenario: Query attribute member type

**Given** an AttributeType `"totalAmount"` with `memberType` set to `DERIVED`, `dataType` referencing a NumericType, `isReadOnly` set to `true`, and `isFilterable` set to `true`
**When** the member type operations are called
**Then** `getIsMemberTypeDerived()` returns `true`
**And** `getIsMemberTypeStored()` returns `false`
**And** `isReadOnly` is `true`
**And** `isFilterable` is `true`

#### Scenario: Attribute owner information

**Given** an AttributeType `"name"` contained in a ClassType with `simpleName` `"Customer"` and `packageNameTokens` `["com", "example"]`
**When** `getOwnerSimpleName()` and `getOwnerPackageNameTokens()` are called
**Then** `getOwnerSimpleName()` returns `"Customer"`
**And** `getOwnerPackageNameTokens()` returns `["com", "example"]`

---

### Requirement: RelationType with Behaviour and Kind Metadata

RelationType SHALL reference a target ClassType and carry `relationKind` (ASSOCIATION, COMPOSITION, AGGREGATION, STATIC), `memberType`, collection/optional/orderable flags, and `behaviours` (RelationBehaviourType: LIST, CREATE, SET, UNSET, ADD, REMOVE, RANGE, VALIDATE_CREATE, UPDATE, VALIDATE_UPDATE, DELETE, REFRESH, TEMPLATE, EXPORT). Boolean convenience operations SHALL check both behaviours and relation kind.

#### Scenario: Query relation behaviours

**Given** a RelationType `"items"` with `target` referencing ClassType `"OrderItem"`, `relationKind` set to `COMPOSITION`, `isCollection` set to `true`, and `behaviours` containing `LIST`, `CREATE`, `DELETE`, and `REFRESH`
**When** the behaviour operations are called
**Then** `getIsListable()` returns `true`
**And** `getIsCreatable()` returns `true`
**And** `getIsDeletable()` returns `true`
**And** `getIsSetable()` returns `false`
**And** `getIsRelationKindComposition()` returns `true`
**And** `getIsRelationEmbedded()` returns `true` (composition is embedded)

#### Scenario: Association relation is not embedded

**Given** a RelationType with `relationKind` set to `ASSOCIATION`
**When** `getIsRelationKindAssociation()` and `getIsRelationEmbedded()` are called
**Then** `getIsRelationKindAssociation()` returns `true`
**And** `getIsRelationEmbedded()` returns `false`

---

### Requirement: OperationType with Input/Output Parameters

OperationType SHALL model callable operations with optional `input`, `output`, and `faults` (OperationParameterType children). It SHALL carry `operationType` (MAPPED, STATIC) and `isStateful` flag.

#### Scenario: Construct a stateful mapped operation

**Given** an OperationType `"placeOrder"` with `operationType` set to `MAPPED`, `isStateful` set to `true`, an `input` OperationParameterType targeting ClassType `"OrderInput"`, and an `output` OperationParameterType targeting ClassType `"OrderResult"`
**When** the operation metadata is queried
**Then** `getIsMapped()` returns `true`
**And** `getIsStatic()` returns `false`
**And** `isStateful` is `true`
**And** `input.target` resolves to `"OrderInput"`
**And** `output.target` resolves to `"OrderResult"`

#### Scenario: Static operation with no input

**Given** an OperationType with `operationType` set to `STATIC` and no `input`
**When** `getIsStatic()` is called
**Then** the result is `true`
**And** `input` is `null`

---

### Requirement: OperationParameterType with Behaviours

OperationParameterType SHALL extend ReferenceType and carry `behaviours` (OperationTargetBehaviourType: REFRESH, UPDATE, DELETE, VALIDATE_INPUT).

#### Scenario: Query operation parameter behaviours

**Given** an OperationParameterType with `target` referencing ClassType `"EmailInput"` and `behaviours` containing `REFRESH` and `VALIDATE_INPUT`
**When** the behaviour operations are called
**Then** `getIsRefreshable()` returns `true`
**And** `getIsUpdatable()` returns `false`

---

### Requirement: The "Original" Pattern

AttributeType, RelationType, OperationType, and OperationParameterType SHALL support an `original*` reference for tracking variant/specialization relationships. The `getOriginal()` operation SHALL return the original if set, otherwise `this`.

#### Scenario: Resolve original attribute

**Given** an AttributeType `"localName"` with `originalAttributeType` referencing AttributeType `"baseName"`
**When** `getOriginal()` is called
**Then** the result is `"baseName"`

#### Scenario: No original returns self

**Given** an AttributeType `"name"` with `originalAttributeType` not set
**When** `getOriginal()` is called
**Then** the result is the attribute itself

---

### Requirement: AccessBasedNavigation for Post-Operation Navigation

AccessBasedNavigation SHALL enable access-controlled page navigation after an operation completes, requiring an `accessRelation` (for security context) and a `pageDefinition` (target page).

#### Scenario: Navigate after operation via access relation

**Given** an OperationType `"claimOrder"` with `postCallAccessNavigation` set to an AccessBasedNavigation having `accessRelation` referencing RelationType `"orderAccess"` and `pageDefinition` referencing `"OrderDetailPage"`
**When** the operation completes
**Then** the system queries `accessRelation` for a valid signed identifier and navigates to `"OrderDetailPage"`

## Cross-References

- Primitive data types: see [data-primitives](../data-primitives/spec.md)
- How UI components bind to data: see [table-component](../table-component/spec.md), [link-component](../link-component/spec.md), [input-components](../input-components/spec.md)
- Actions that operate on data: see [action-system-core](../action-system-core/spec.md)
- Page structure (where data elements are used): see [page-structure](../page-structure/spec.md)
