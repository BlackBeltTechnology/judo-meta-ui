## ADDED Requirements

### Requirement: Flex collapsible attribute
The `ui::Flex` EClass SHALL have a `collapsible` structural feature of type `Boolean` (XMLType) with default value `false`.

#### Scenario: Flex is not collapsible by default
- **WHEN** a new `ui::Flex` element is created
- **THEN** its `collapsible` attribute SHALL be `false`

#### Scenario: Flex can be marked as collapsible
- **WHEN** a `ui::Flex` has `collapsible` set to `true`
- **THEN** `isCollapsible()` SHALL return `true`

#### Scenario: Collapsible attribute serialized in XMI
- **WHEN** a `ui::Flex` with `collapsible="true"` is serialized to XMI
- **THEN** the output SHALL contain `collapsible="true"` on the Flex element

#### Scenario: PageContainer inherits collapsible
- **WHEN** a `ui::PageContainer` instance exists (which extends Flex)
- **THEN** it SHALL have a `collapsible` structural feature with default `false`
