<!-- BEGIN AI CONFIG: roa/ui -->
<!-- Managed by the AI CONFIG setup skill. Edits inside this block are overwritten. -->

# UI layer

What lives here: `AppUiService`, the project's only `UiServiceFluent`
subclass, registered in `Rings` as `RING_OF_UI`. Its subfolders: `elements/`
(element enums), `types/` (component type enums), `components/` (one
implementation per type and family), `model/` (insertion models, table rows),
`authentication/`, `interceptor/`, and `functions/` (the shared waits).

```java
public ButtonServiceFluent<AppUiService> button() { return getButtonField(); }
```

- `AppUiService` holds the constructor `(SmartWebDriver, SuperQuest)` and one
  shorthand per family the project uses; nothing else. Add a shorthand when a
  test first needs that family.
- Modelling a new screen: element constants first; a type and an
  implementation only for a widget technology the project does not have yet.
- The `roa-ui` skill has the patterns (EX-UI-01..09); the `roa-ui` rules apply
  to every file below this folder.

<!-- END AI CONFIG: roa/ui -->
