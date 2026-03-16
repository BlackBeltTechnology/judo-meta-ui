## 1. Ecore Metamodel

- [x] 1.1 Add `collapsible` EAttribute (XMLType Boolean, default `false`) to `ui::Flex` in `model/model/ui.ecore`, after the `frame` reference

## 2. GenModel

- [x] 2.1 Add `<genFeatures createChild="false" ecoreFeature="ecore:EAttribute ui.ecore#//Flex/collapsible"/>` to the Flex genClass in `model/model/ui.genmodel`, before the genOperations block

## 3. Code Generation

- [x] 3.1 Run MWE2 workflow to regenerate EMF Java code from the updated ecore/genmodel

## 4. Verification

- [x] 4.1 Build with `mvn clean install` to verify compilation and existing tests pass
