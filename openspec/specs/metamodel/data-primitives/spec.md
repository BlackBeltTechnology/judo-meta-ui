# Data Primitives & Types Specification

## Purpose
Defines primitive data types (StringType, NumericType, BooleanType, DateType, TimeType, TimestampType, PasswordType, BinaryType), EnumerationType with EnumerationMember, and supporting types (ApplicationType, MimeType, Annotation) that AttributeType references via its `dataType` field. Implemented in `model/model/ui.ecore` (data subpackage).

## Source Files

- Metamodel: `model/model/ui.ecore` (data subpackage)
- Generated interfaces: `model/src-gen/hu/blackbelt/judo/meta/ui/data/`

## Requirements

### Requirement: DataType Base with Operator Reference

DataType (abstract) SHALL extend DataElement and optionally reference an EnumerationType as `operator` for defining comparison/filter operators applicable to this type.

#### Scenario: Data type with filter operator enum

**Given** a StringType with `operator` referencing an EnumerationType `"StringOperators"` containing members `EQUAL`, `LIKE`, `IS_EMPTY`
**When** the DataType's `operator` is queried
**Then** `operator` resolves to the `"StringOperators"` EnumerationType

---

### Requirement: StringType Constraints

StringType SHALL define `maxLength` (maximum string length) and `regExp` (regular expression validation pattern).

#### Scenario: Construct a constrained string type

**Given** a StringType named `"Email"` with `maxLength` set to `255` and `regExp` set to `"^[\\w.-]+@[\\w.-]+\\.\\w+$"`
**When** the type constraints are queried
**Then** `maxLength` is `255`
**And** `regExp` is `"^[\\w.-]+@[\\w.-]+\\.\\w+$"`

---

### Requirement: NumericType Precision

NumericType SHALL define `precision` (total significant digits) and `scale` (decimal places).

#### Scenario: Construct a decimal numeric type

**Given** a NumericType named `"Price"` with `precision` set to `10` and `scale` set to `2`
**When** the type precision is queried
**Then** `precision` is `10` and `scale` is `2`

#### Scenario: Construct an integer numeric type

**Given** a NumericType named `"Quantity"` with `precision` set to `10` and `scale` set to `0`
**When** the type precision is queried
**Then** `scale` is `0` indicating integer values only

---

### Requirement: BinaryType with File Constraints

BinaryType SHALL define `maxFileSize` (maximum file size in bytes) and reference zero or more MimeType instances for accepted file types.

#### Scenario: Configure binary type for image upload

**Given** a BinaryType named `"ProfileImage"` with `maxFileSize` set to `5242880` (5MB) and `mimeTypes` referencing MimeType `"image/png"` and MimeType `"image/jpeg"`
**When** the binary constraints are queried
**Then** `maxFileSize` is `5242880`
**And** `mimeTypes` contains two MimeType instances

---

### Requirement: Simple Primitive Types

BooleanType, DateType, TimeType, TimestampType, and PasswordType SHALL extend DataType with no additional attributes beyond the base.

#### Scenario: Construct each simple primitive type

**Given** instances of BooleanType, DateType, TimeType, TimestampType, and PasswordType
**When** each type's class is queried
**Then** each is a distinct DataType subclass with no additional attributes

---

### Requirement: EnumerationType with Members

EnumerationType SHALL extend DataType and contain zero or more EnumerationMember children, each with a `name` (inherited from NamedElement) and an `ordinal` (integer position).

#### Scenario: Construct an enumeration type

**Given** an EnumerationType named `"OrderStatus"` with three EnumerationMembers: `"PENDING"` (ordinal 0), `"SHIPPED"` (ordinal 1), `"DELIVERED"` (ordinal 2)
**When** the enumeration's `members` are queried
**Then** the members list contains three EnumerationMember instances in order
**And** each member has the correct `name` and `ordinal`

---

### Requirement: MimeType with FQN Resolution

MimeType SHALL define `type` and `subType` strings and SHALL be resolved as `type/subType` for FQN (not the standard `::` separator).

#### Scenario: Resolve MIME type FQN

**Given** a MimeType with `type` set to `"image"` and `subType` set to `"png"`
**When** FQN resolution is performed
**Then** the FQN is `"image/png"` (using `/` separator instead of `::`)

---

### Requirement: ApplicationType as Entry Point

ApplicationType SHALL extend DataElement and reference a target ClassType, serving as the entry-point class for an application.

#### Scenario: Application type wrapping a class

**Given** an ApplicationType with `target` referencing ClassType `"OrderService"`
**When** the ApplicationType's `target` is queried
**Then** it resolves to the `"OrderService"` ClassType

---

### Requirement: Annotation as Metadata Tag

Annotation SHALL extend NamedElement with no additional attributes, providing metadata tagging for model elements.

#### Scenario: Attach annotations to an application

**Given** an Application with `availableAnnotations` containing Annotation `"deprecated"` and Annotation `"experimental"`
**When** the available annotations are queried
**Then** the list contains two Annotation instances with names `"deprecated"` and `"experimental"`

## Cross-References

- How types are used by attributes: see [data-model-structure](../data-model-structure/spec.md)
- Input components that bind to typed attributes: see [input-components](../input-components/spec.md)
- Page structure (Application root holds types): see [page-structure](../page-structure/spec.md)
