## Why

JNG-6430. The derived `PageContainer.tables` / `links` / `buttons` / `allActionDefinitions` lists were computed by scanning every page container of the application (`Application.getTables()` etc.), sorting by a recursively recomputed `getFQName()`, then filtering down to one container — on every call. Generator helpers call them per page and per container, so React UI generation was quadratic in model size: on rackinspect `ui-react` took ~23 s of a ~48 s pipeline run.

## What Changes

- New hand-written `runtime/PageContainerElements` (`ofContainer`, `ofApplication`, `allActionDefinitions`); the `ui.genmodel` bodies of `Application.getTables/getLinks/getButtons` and `PageContainer.getTables/getLinks/getButtons/getAllActionDefinitions` delegate to it.
- A container's list walks only the container's own contents (an element's `getPageContainer()` is always an ancestor, so the result is unchanged).
- Sorting by fully qualified name computes each name once; the sort is stable (ties in document order — formerly random through a `HashSet`).
- `allActionDefinitions` collects buttons once instead of twice.

## Capabilities

### Modified Capabilities
- `model`: derived page container element lists — same content and name order, cost proportional to the container.

## Impact

- No API change; same elements, same order by fully qualified name.
- rackinspect pipeline (sequential): `ui-react` 23.0 s → 2.3–2.8 s, total 47.6 s → 26–28 s.
- React itest generation (9 projects, 5,800 files): byte-identical old vs new (one pre-existing flicker in alternative-application order, reproduced by the old version too).
- The React template helpers need no change.
