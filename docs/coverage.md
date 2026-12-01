# ROA feature coverage

Reference revisions are the example projects at `721eafa`, ROA source at `ea9ba1f`, central AI marketplace at `fa1b011`, shared workflows at `30b7eba`, and OrangeHRM at its `v5.9.1` tag. The implementation uses the published ROA `1.0.0-rc-3` artifacts.

| Capability | Reference | OrangeHRM evidence |
| --- | --- | --- |
| Quest lifecycle, adapters, chained rings, `drop`, `complete`, project ring | All three modules | `SkillsApiTest`, `SkillPersistenceTest`, `SkillRing` |
| Smoke and regression tags, Allure descriptions, artifacts and failure screenshots | All three modules | Tagged scenarios, ROA reporting, CI artifacts |
| Eager `Craft`, deferred `Craft`, static data, test and substorage | All three modules | `SkillsApiTest` and `NativeInterceptionTest` |
| Repeatable ordered journeys with typed data, journey without parameters | API and UI complex | `SkillsApiTest` and `SkillsTableTest` |
| Ripper cleanup after the test, API and database cleaners, hard cleanup verification | API and UI complex | `SkillRing.cleanOwnedSkills`, `cleanOwnedDbSkills` |
| API login annotation, cache, explicit login, UI cookie replay | API and UI complex | `SkillsApiTest`, `ApiHooksTest`, `SkillsUiTest` |
| Endpoint declarations and defaults, path/query/header modifiers, request/response DTOs | API and UI complex | Skill CRUD, field and pagination assertions |
| Request plus validation, separate request plus extraction, repeat response history | API | Skill creation, filtered list, page offset, indexed response extractors |
| Status, header and body targets, hard and soft assertion callbacks | API | `SkillsApiTest` |
| Every built-in assertion type, including EMPTY, ALL_NULL, and IS_NULL | API examples and core library | `SkillsApiTest` exercises scalar null via the registered predicate because the REST adapter rejects a null JSON path result before validation. |
| Positive and negative API contracts, before/after API hooks and hook storage | API | Invalid skill validation and `ApiHooksTest` |
| API retry helpers and a custom retry condition with repeated polls | API | Read-after-update and an edit between observation attempts in `SkillsApiTest` |
| Independent Quest and sequential class-service lifecycle | Core library | `SequentialApiTest` |
| UI login with and without caching, cached session restoration, navigation, app-specific components and readiness hooks | UI simple and complex | `SkillsUiTest`, `OrangeControlsTest`, `SkillPersistenceTest` |
| Input, button, link, list, alert, select, radio and checkbox | UI examples | `SkillsUiTest`, `SkillsTableTest`, `OrangeControlsTest`, skill submission toast |
| Modal, toggle, accordion, loader, and tab | UI library | Skill delete confirmation, employee create-login toggle, Leave filter and mobile Buzz |
| Generic DOM text assertion | UI simple | `SkillPersistenceTest` finds the unique persisted name in visible UI text. |
| Explicit multi-option selection | UI complex | `WorkShiftSelectTest` selects two test-owned employees and checks both chips. |
| Insertion model and ordered fields | Both UI modules | `SkillDraft` fills the skill form |
| Table model, complete and ranged reads with optional projected columns, single-row reads by index or criteria with optional projection | UI simple | `SkillsTableTest` |
| Table and row extractors, exact dataset, element and value assertions, action cell lookup by index or criteria using a field or model | UI simple | `SkillsTableTest` dispatches the navigational editor action through the link component and the delete action through a custom cell function. |
| Target-specific table sort and filter function | UI library | `EmployeeTableTest` sorts two owned employees both ways and filters the PIM table by a single exact ID. |
| Request interception status/body, intercepted data consumed by a deferred creator | UI complex | `NativeInterceptionTest` |
| Database engine, SQL parameters, result storage, typed projection, row count, row fields, column names, retry, DB journey and typed pre-arguments | UI complex and DB library | `SkillsDatabaseTest`, `SkillPersistenceTest` |
| Before/after DB hooks, arguments, hook storage, DML row count | UI complex and DB library | `SkillDbHooks`, `SkillsDatabaseTest` |
| UI-to-API-to-DB comparison in a single Quest | UI complex pattern | `SkillPersistenceTest` matches the ID, name and description |
| Distributed JUnit method discovery, independent runners, Selenium remote | Shared workflows | `roa-validation.yml` |

## Environment and framework boundaries

| Boundary | Effect |
| --- | --- |
| The shared database requires an owner-authorized tunnel | Database scenarios use the isolated OrangeHRM 5.9.1 database. |
| ROA interception checks for native `ChromeDriver`, uses CDP 148, and writes concurrent responses to an unsynchronized history | The native test navigates Chrome directly to one authenticated OrangeHRM JSON endpoint. If ROA tries to retrieve the body before Chrome finishes, it uses the completed document from that same navigation with ROA's captured status and URL. Parallel response capture remains an upstream limitation. |
| ROA rc-3 reads `StaticTestData` on test methods and feeds a flat list to row-element assertions | The suite uses the method-level provider and checks enabled/clickable elements through the whole-table target. |
| The shared reusable workflow has no application-secret injection or target setup step | The repository workflow uses the upstream splitter and workflow structure with its own setup and protected credentials. |
| Production-style schema privileges are unavailable to the test account | The DB hooks seed and clean real application rows. Schema migration belongs to the isolated application installer. |
| OrangeHRM uses one relational backend | Multi-engine connectors and external test-management integrations require separate targets. |
| The chosen OrangeHRM surfaces are regular DOM and Chrome runs are the selected browser boundary | Shadow-root search, automatic Selenium recovery policies, and other browser drivers remain unverified. Password entry stays outside generic form insertion because the released insertion service reports its input values. |
| The PIM sort menu offers ascending and descending and the employee-ID filter accepts one value | The suite validates those operations. A no-sort menu action and multiple selected filter values have no counterpart in this widget. |
