## 1. Implementation

- [x] 1.1 `PageContainerElements`: `ofContainer`, `ofApplication`, `allActionDefinitions` with once-computed FQName sort keys
- [x] 1.2 `ui.genmodel`: seven derived-operation bodies delegate to it

## 2. Verification

- [x] 2.1 `PageContainerElementsEquivalenceTest`: new vs former bodies (copied into the test) on every itest UI model — 1,276 lists equal
- [x] 2.2 `judo-meta-ui` full build green
- [x] 2.3 React itests generated with old and new model jar: identical output
- [x] 2.4 rackinspect pipeline timing recorded on JNG-6430
