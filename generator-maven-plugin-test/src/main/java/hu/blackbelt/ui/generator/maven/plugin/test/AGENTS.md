# AGENTS.md — `generator-maven-plugin-test/src/main/java/hu/blackbelt/ui/generator/maven/plugin/test`

Test-support code for the UI generator Maven plugin: template helpers usable from generator templates.

| File | Purpose |
| --- | --- |
| `TestHelper.java` | `@TemplateHelper` extending `StaticMethodValueResolver`. Static name helpers: `plainName`, `cleanup`, `pathName`, `path`, `packageName`, `modelName`, `fqClassWithoutModel`. `fqClass` is `@Deprecated`. |
