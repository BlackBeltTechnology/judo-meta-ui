## MODIFIED Requirements

### Requirement: Flex Directional Layout

Flex SHALL provide directional layout (HORIZONTAL or VERTICAL) with configurable main/cross axis alignment, main axis sizing mode (MIN or MAX), and an optional `collapsible` boolean (default `false`) indicating whether the container's content can be collapsed at runtime.

#### Scenario: Create vertical flex
- **WHEN** a Flex is built with `direction = VERTICAL`, `mainAxisAlignment = START`, `crossAxisAlignment = STRETCH`
- **AND** children `[TextInput, NumericInput, DateInput]` are added
- **THEN** the Flex contains three children with vertical direction and stretch cross-axis alignment

#### Scenario: Shrink-to-fit with MIN main axis size
- **WHEN** a Flex is built with `mainAxisSize = MIN`
- **THEN** the container minimizes its size along the main axis to fit content

#### Scenario: Create collapsible flex
- **WHEN** a Flex is built with `collapsible = true`
- **THEN** the Flex's `isCollapsible()` returns `true`
- **AND** downstream generators can render collapse/expand behavior
