# AGENTS.md — `model/src/main/java/hu/blackbelt/judo/meta/ui/validation/extensions`

Zeta `@ExtensionMethod` helpers for UI named elements, registered by the Java validator `UiJavaValidator`, not used as EVL extensions.

| File | Purpose |
| --- | --- |
| `NamedElementExtensions.java` | `@ExtensionMethod(NamedElement.class)`. `getFQName` builds the `::`-separated name through `buildFQName`. `getId` returns `eResource().getURIFragment(self)`, or null when the element has no resource. |
