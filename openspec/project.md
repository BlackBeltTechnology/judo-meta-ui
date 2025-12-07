# Project Context: Judo UI (User Interface) Meta

## Project Overview

**Repository:** BlackBeltTechnology/judo-meta-ui  
**License:** Eclipse Public License 2.0 (EPL-2.0)  
**Java Version:** 21  
**Build System:** Maven 3.9.4+ with Tycho (Eclipse build tooling)

This is an Eclipse/Tycho-based metamodel project that defines the User Interface Model (UI) for the JUDO framework. The UI metamodel describes application user interfaces including pages, containers, inputs, buttons, tables, navigation, and actions.

## Technology Stack

- **Eclipse Modeling Framework (EMF)** 2.38.0+ - Metamodel foundation
- **Ecore** - Model definition language
- **MWE2** (Model Workflow Engine) 2.13.0 - Code generation workflows
- **Epsilon** 2.8.0 - Model validation and transformation (EVL for validation)
- **Tycho** 4.0.13 - Eclipse plugin build
- **Maven** 3.9.4+ with wrapper
- **JUnit** 5 - Testing framework
- **Lombok** 1.18.34 - Annotation processing

## Validation Approach

**Current State:**
- EVL (Epsilon Validation Language) is the primary validation mechanism
- 15 EVL validation files with ~10 active constraints
- Tests use `UiValidator` to execute EVL validations

**In Progress:**
- Adding Java validation framework (Zeta) as dual alternative to EVL
- Following ESM module's proven implementation pattern
- Parameterized tests to run both EVL and Java validation
- Goal: Identical results from both validation approaches

## Directory Structure

```
judo-meta-ui/
├── model/                          # Core UI metamodel (Ecore)
│   ├── model/ui.ecore             # Metamodel definition
│   ├── src/main/epsilon/validations/  # EVL validation rules
│   └── src/main/java/             # Java code (including future Java validations)
├── model-test/                     # Unit tests for metamodel
├── osgi/                           # OSGi bundle repackaging
├── osgi-itest/                     # OSGi integration tests
├── generator-engine/               # Code generation engine
├── generator-maven-plugin/         # Maven plugin for generation
├── generator-maven-plugin-test/    # Plugin tests
├── feature/                        # Eclipse feature definition
├── site/                           # Eclipse P2 update site
└── openspec/                       # OpenSpec change management
```

## UI Metamodel Structure

The core metamodel (`model/model/ui.ecore`) defines these key elements:

| Element | Purpose |
|---------|---------|
| `Application` | Root application container |
| `PageDefinition` | Page specification with containers and actions |
| `Container`, `Flex` | Layout containers with flex properties |
| `Button`, `ButtonGroup` | Interactive buttons and button groups |
| `Table`, `Column` | Data tables with columns |
| `Tab`, `TabController` | Tabbed interfaces |
| `Input`, `TextInput`, `NumericInput` | Input components |
| `Label`, `IconImage`, `Link` | Display components |
| `NavigationItem`, `NavigationController` | Navigation elements |
| `Action`, `ActionDefinition` | User actions and their definitions |

## EVL Validation Files

| File | Active Constraints | Description |
|------|-------------------|-------------|
| `namedElement.evl` | 2 | Name uniqueness, container requirement |
| `action.evl` | 1 | Action container matching |
| `actionGroup.evl` | 1 | ButtonGroup label/icon requirement |
| `button.evl` | 1 | Button label/icon requirement |
| `column.evl` | 1 | Column label requirement |
| `iconImage.evl` | 1 | Icon definition requirement |
| `label.evl` | 1 | Label text/icon requirement |
| `navigationItem.evl` | 1 | Navigation label/icon requirement |
| `tab.evl` | 2 | Tab element type and label requirements |
| `actionDefinition.evl` | 0 | (constraints commented out) |
| `link.evl` | 0 | (constraints commented out) |
| `table.evl` | 0 | (constraints commented out) |
| `pageDefinition.evl` | 0 | (empty context) |
| `ui.evl` | - | Main import file with utility operations |
| `ui-plugin-validation.evl` | - | Plugin setup with UiUtils |

## Coding Conventions

### Java Code Style
- Use Lombok annotations for boilerplate reduction (`@Getter`, `@Builder`, etc.)
- Package structure follows metamodel organization
- Prefer immutable value objects for validation framework
- Use functional interfaces and lambdas where appropriate

### Validation Rules
- **EVL Files**: Under `model/src/main/epsilon/validations/`
- **Java Validations**: Mirror EVL structure under `hu.blackbelt.judo.meta.ui.validation.rules/`
- One validation class per EVL file (for files with active constraints)
- Annotation-based declarative style

### Testing
- JUnit 5 for all tests
- Parameterized tests for dual validation (EVL + Java)
- Test naming: `test<ConstraintName>` for validation tests
- Use builders for test model construction

## Build Commands

```bash
# Standard build
mvn clean install

# Or with wrapper
./mvnw clean install

# Skip tests
mvn clean install -DskipTests

# Run specific test
mvn test -Dtest=UiValidationTest
```

## Architectural Patterns

### Validation Framework (New)
- **Annotation-driven**: `@Constraint`, `@Critique`, `@Guard`, `@Satisfies`
- **Functional style**: `ValidationRule` as functional interface
- **Registry pattern**: `ValidationRegistry` and `ExtensionMethodRegistry`
- **Parallel execution**: Automatic for large models (>5000 elements)
- **Caching**: `satisfies()` results and `@Cached` extension methods

### Model Building
- Use generated builder classes (EMF + custom builders)
- Fluent API style
- Build complete model structures in tests

## Dependencies and Relationships

- **Related Projects:**
  - `judo-meta-esm` - Enterprise Service Model (business logic)
  - `judo-meta-psm` - Platform-Specific Model (persistence)
  - `judo-zeta` - Validation framework runtime
  
- **Validation Framework:**
  - UI Java validation framework mirrors ESM implementation
  - Uses judo-zeta from `judo-ng/runtime/judo-zeta/`
  - Shared design patterns across Judo metamodels

## Important Notes

1. **Dual Validation**: Both EVL and Java validation must produce identical results
2. **EVL Preservation**: Existing EVL validations remain unchanged
3. **Test Coverage**: All validation rules must have parameterized tests
4. **Framework Consistency**: Follow ESM patterns exactly for cross-project consistency
5. **Performance**: Java validation should be faster via parallelization
6. **Type Safety**: Java validation provides compile-time checking

## OpenSpec Workflow

- Use OpenSpec for significant changes (features, breaking changes, architecture)
- Simple bug fixes and typos don't require proposals
- Validation changes go through proposal -> implementation -> archiving
- See `openspec/AGENTS.md` for detailed workflow

## Contact and Resources

- Main branch: `develop`
- CI/CD: Wercker with Maven Central and P2 deployment
- Issue tracking: GitHub Issues
- Documentation: See `README.adoc` and `openspec/` directory
