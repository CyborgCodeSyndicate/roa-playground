---
description: "Hard rules for ROA UI automation - element enums, component types and implementations, synchronisation, insertion, tables, UI login and interception."
paths:
  - "**/src/main/java/**/ui/**"
  - "**/src/test/java/**"
---

<!-- Managed by the AI CONFIG setup skill. Regenerated in full on every run. -->

# ROA UI

Hard rules. Why, and the options: the `roa-ui` skill.

1. The browser is driven only through `quest.use(RING_OF_UI)` and the component services (`button()`, `input()`, ...); no WebDriver, `findElement` or JavaScript call in a test or a ring. The project has exactly one `UiServiceFluent` subclass (`AppUiService`). (EX-UI-01)
2. Each concern in its layer: the locator, component type and readiness hooks in the element enum; the widget family's variants in the component type enum; how to drive and read a widget in the component implementation; the scenario in the test or a ring.
3. A locator is the simplest stable one that is unique on the page: `id`, then `name` or another stable attribute, then a short CSS path from a stable ancestor. Never a generated id or class, an index, `nth-of-type` without need, or a long or absolute XPath. (EX-UI-02)
4. The component type follows the widget's technology and behaviour (its UI kit), not its look; two elements share a type only when they behave the same way. Every type an element uses has an implementation: the framework ships none except the default table. (EX-UI-03)
5. A component implementation is `@ImplementationOfType(<Types>.Data.<NAME>)`, extends `BaseComponent`, implements every method of the family's interface, and reads state where the widget keeps it (a property, a class, an `aria-*` attribute), verified in the live DOM; never a state helper copied from another kit. (EX-UI-03)
6. Readiness lives on the element: `before`/`after` hooks that wait on an observable condition with `SmartWebDriver.getWait()`. A wait that times out fails; it never swallows the exception. No sleeps. (EX-UI-04)
7. A form with several fields is filled with an `@InsertionElement` model and `insertion().insertData(model)` (inputs, selects, checkboxes, radios, lists only; a radio field is a `Boolean`, `null` to skip it). A table is a `TableElement` enum constant bound to a row model with `@TableInfo`/`@TableCellLocator`, read and asserted through `table()`. (EX-UI-05, EX-UI-06)
8. UI outcomes are asserted with the component services' `validate...` methods, `table().validate(...)` with table assertion types, or `validate().validateTextInField(...)`; `Assertion.builder()` is for tables only. (EX-UI-07)
9. A login that is setup is `@AuthenticateViaUi(credentials = ..., type = ...)` with a `BaseLoginClient` whose `successfulLoginElementLocator()` is an element only a logged-in page shows; `cacheCredentials = true` when many tests share the user. Credentials come from the test-data properties. (EX-UI-08)
10. Network interception (`@InterceptRequests` with a `DataIntercept` enum, Chrome only) observes traffic to assert on or to build `Late` data; it never replaces asserting what the user sees. (EX-UI-09)
11. The application's address comes from `getUiConfig().baseUrl()`; never a URL literal.
12. Locators, widget technology, state and readiness signals come from the live application (the browser MCP server, or the `app-explorer` agent); a fact not seen there is reported as unverified, never guessed. The browser tools open only the application under test.
