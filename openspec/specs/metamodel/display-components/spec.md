# display-components Specification

## Purpose
Defines read-only visual elements: Text (attribute value display), Label (static text/icon), Formatted (pattern-based display), and IconImage (icon display). Implemented in `model/model/ui.ecore`.

## Requirements

### Requirement: Text Attribute Display

Text SHALL display a data attribute's value as read-only text by referencing an AttributeType.

#### Scenario: Display attribute value

**Given** a Text element with `attributeType` referencing AttributeType `"orderStatus"`
**When** the model is constructed
**Then** the `attributeType` reference is available for rendering

---

### Requirement: Label with Validation

Label SHALL display static text or an icon. Validation SHALL require at least one to be present.

#### Scenario: Accept label with text

**Given** a Label built with `label = "Customer Information"`
**When** the model is validated
**Then** no error is produced

#### Scenario: Accept label with icon only

**Given** a Label with no label text but with an `icon` reference
**When** the model is validated
**Then** no error is produced

#### Scenario: Reject label without text or icon

**Given** a Label with no label text and no icon
**When** the model is validated
**Then** validation produces an error: "Label {FQName} must have a label or an icon defined."

---

### Requirement: Formatted Display

Formatted SHALL display an attribute value using a `format` pattern string with optional `isMultiline` rendering.

#### Scenario: Display with format pattern

**Given** a Formatted with `attributeType` referencing a numeric attribute and `format = "$%,.2f"`
**When** the model is constructed
**Then** `format` returns `"$%,.2f"`

#### Scenario: Enable multiline

**Given** a Formatted built with `isMultiline = true`
**When** queried
**Then** `isMultiline` returns `true`

---

### Requirement: Icon Image with Validation

IconImage SHALL display an icon. Validation SHALL require the `icon` reference to be present.

#### Scenario: Accept icon image with icon

**Given** an IconImage with `icon` referencing icon named `"shopping_cart"`
**When** the model is validated
**Then** no error is produced

#### Scenario: Reject icon image without icon

**Given** an IconImage with no `icon` reference
**When** the model is validated
**Then** validation produces an error: "Icon image {FQName} must have an icon defined."
