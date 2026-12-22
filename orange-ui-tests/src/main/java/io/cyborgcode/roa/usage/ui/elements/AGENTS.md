<!-- BEGIN AI CONFIG: roa/ui-elements -->
<!-- Managed by the AI CONFIG setup skill. Edits inside this block are overwritten. -->

# Elements

One enum per family (`ButtonFields implements ButtonUiElement`,
`InputFields`, `SelectFields`, ...) and `Tables implements TableElement<Tables>`.

```java
SAVE_BUTTON(By.cssSelector("form#customer button[type='submit']"), ButtonFieldTypes.APP_BUTTON_TYPE,
      SharedUi.WAIT_TO_BE_CLICKABLE, SharedUi.WAIT_TO_BE_REMOVED),
```

- Find the locator in the live page (the browser MCP server or the
  `app-explorer` agent), not from memory: `id`, then a stable attribute
  (`name`, `data-*`, `aria-*`), then a short CSS path from a stable ancestor.
  It must match exactly one element.
- Never a generated id or class, an index, or a long or absolute XPath.
- The type is the widget's UI kit, not its look. Add `before`/`after` hooks
  when the control is not ready on load, or the action opens or closes
  something (EX-UI-04).
- Name constants `<SUBJECT>_<FAMILY>`, with a page prefix when two pages share
  a name; check the enum for a constant with the same locator first.
- Add a nested `Data` class only for constants an annotation names
  (`@InsertionElement`); each string equals its constant's name.

<!-- END AI CONFIG: roa/ui-elements -->

## Selector declarations

Declare each selector in its enum constant definition, pass it through the constructor and store it in a final `By`
field. The overridden `locator()` method returns that field directly.
