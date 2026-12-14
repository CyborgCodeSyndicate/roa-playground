# ROA feature coverage

The audit used the `main` branches of the [three example modules](https://github.com/CyborgCodeSyndicate/roa-example-projects/tree/721eafa8730b66b2fbef914350fd6d2df85552a7) and [ROA libraries](https://github.com/CyborgCodeSyndicate/roa-libraries/tree/ea9ba1f4afe0022c28009e18573b21439bc8ca05), central AI marketplace revision `fa1b011`, shared workflows revision `30b7eba`, and OrangeHRM `v5.9.1`. The module now uses reporting-mask build `0.0.0-SNAPSHOT-0a04d20b-46752109753`. The matrix maps public behavior to scenarios. ROA library unit tests also cover internal branches and error paths. Current credential transport validation is recorded in [secret migration validation](secrets-validation.md).

| Capability | Reference | OrangeHRM evidence |
| --- | --- | --- |
| Quest lifecycle, adapters, chained rings, `drop`, `complete`, project ring | All three modules | `SkillsApiTest`, `SkillPersistenceTest`, `SkillRing` |
| Smoke and regression tags, Allure descriptions, artifacts and failure screenshots | All three modules | Tagged scenarios, ROA reporting, CI artifacts |
| Eager `Craft`, deferred `Craft`, static data, test and substorage | All three modules | `SkillsApiTest` |
| Repeatable ordered journeys with typed data, journey without parameters, `JourneyData(late = true)` | API and UI complex, core library | `SkillsApiTest`, `SkillsTableTest`, and the DB fixture journey in `SkillsDatabaseTest` |
| Ripper cleanup after the test, API and database cleaners, hard cleanup verification | API and UI complex | `SkillRing.cleanOwnedSkills`, `cleanOwnedDbSkills` |
| API login annotation, cache, explicit login, UI cookie replay | API and UI complex | `SkillsApiTest`, `ApiHooksTest`, `SkillsUiTest` |
| Endpoint declarations and defaults, path/query/header modifiers, request/response DTOs | API and UI complex | Skill CRUD, field and pagination assertions |
| Request plus validation, separate requests with or without a body, stored response validation, repeat response history | API | Skill creation/update, filtered list, page offset, indexed response extractors |
| Status, header and body targets, hard and soft assertion callbacks | API | `SkillsApiTest` |
| Every built-in assertion type, including EMPTY, ALL_NULL, and IS_NULL | API examples and core library | `SkillsApiTest` exercises scalar null via the registered predicate because the REST adapter rejects a null JSON path result before validation. |
| Positive and negative API contracts, before/after API hooks and hook storage | API | Invalid skill validation and `ApiHooksTest` |
| API retry helpers with and without a request body, and a custom condition with repeated polls | API | Read-after-update, password validation with a non-secret sample, and an edit between observation attempts in `SkillsApiTest` |
| Independent Quest and sequential class-service lifecycle | Core library | `SequentialApiTest` |
| UI login with and without caching, cached session restoration, navigation, app-specific components and readiness hooks | UI simple and complex | `SkillsUiTest`, `OrangeControlsTest`, `SkillPersistenceTest` |
| Input, button, link, list, alert, select, radio and checkbox | UI examples | `SkillsUiTest`, `SkillsTableTest`, `OrangeControlsTest`, skill submission toast |
| Modal, toggle, accordion, loader, and tab | UI library | Skill delete confirmation, employee create-login toggle, Leave filter and mobile Buzz |
| Generic DOM text assertion, hard and soft forms | UI simple | `SkillPersistenceTest` checks the visible persisted name and description. |
| Select option-count assertion | UI complex | `OrangeControlsTest` compares the dropdown count with country rows in MariaDB and the form's placeholder. |
| Input enablement, value and error storage, clear, validation message | UI adapter | `SkillsUiTest` checks the required field on the unsaved skill form. |
| Back, forward, refresh, tabs and window switching | UI adapter | `OrangeControlsTest` verifies history and tab navigation on the Locations and Dashboard pages. |
| Explicit multi-option selection | UI complex | `WorkShiftSelectTest` selects two test-owned employees and checks both chips. |
| Insertion model and ordered fields | Both UI modules | `SkillDraft` fills the skill form |
| Table model, complete and ranged reads with optional projected columns, single-row reads by index or criteria with optional projection | UI simple | `SkillsTableTest` |
| Table and row extractors by index and criteria, exact dataset, element and value assertions, action cell lookup by index or criteria using a field or model | UI simple and table adapter | `SkillsTableTest` dispatches the editor action through the link component and uses a custom cell function to open the delete confirmation. |
| Target-specific table sort and filter function | UI library | `EmployeeTableTest` sorts two owned employees both ways and filters the PIM table by a single exact ID. |
| Request interception status/body, intercepted data consumed by a deferred creator | UI complex | `RequestInterceptionTest` exercises the same annotations and fluent API. See the verification notes below. |
| Database engine, SQL parameters, result storage, typed projection, row count, row fields, column names, retry, DB journey, typed pre-arguments and soft assertions | UI complex and DB library | `SkillsDatabaseTest`, `SkillPersistenceTest` |
| Before/after DB hooks, arguments, hook storage, DML row count | UI complex and DB library | `SkillDbHooks`, `SkillsDatabaseTest` |
| UI-to-API-to-DB comparison in a single Quest | UI complex pattern | `SkillPersistenceTest` matches the ID, name and description |
| Distributed JUnit method discovery, independent runners, Selenium remote | Shared workflows | `roa-validation.yml` delegates discovery and execution using method-level `shared` tags recognized by the splitter. |

## Environment and framework boundaries

| Boundary | Effect |
| --- | --- |
| The shared database requires an owner-authorized tunnel | Database scenarios use the isolated OrangeHRM 5.9.1 database. |
| ROA rc-3 interception requires a local `ChromeDriver` and uses CDP 148 | The Grid run excludes this scenario. With compatible local Chrome, the normal OrangeHRM browser flow reproduced a `NullPointerException` while accessing the interception history. The scenario remains unverified. |
| ROA rc-3 resolves `StaticTestData` and `Ripper` on test methods and feeds a flat list to row-element assertions | The suite uses method-level annotations and the whole-table target for enabled and clickable cell checks. |
| The published shared workflow calls the legacy `docker-compose` executable and only accepts Maven credentials. | The playground calls the shared workflow's `orangehrm-test-secrets` branch, which uses Compose v2 and expands selected GitHub Secrets into Maven arguments on the protected test runner. |
| The test account has data access. | DB hooks seed and clean application rows. Schema migration requires an account with schema privileges. |
| OrangeHRM uses one relational backend | Multi-engine connectors and external test-management integrations require separate targets. |
| The chosen OrangeHRM surfaces are regular DOM and Chrome runs are the selected browser boundary | Shadow-root search, automatic Selenium recovery policies, and other browser drivers remain unverified. Password entry stays outside generic form insertion because the released insertion service reports its input values. |
| The PIM sort menu offers ascending and descending and the employee-ID filter accepts one value | The suite validates those operations. A no-sort menu action and multiple selected filter values have no counterpart in this widget. |

Other public operations without end-to-end evidence include table cell value insertion, custom assertion registration, native browser prompt handling, and switching into embedded frames.

## Verification

| Target | Java | Result |
| --- | --- | --- |
| Existing isolated OrangeHRM 5.9.1 and MariaDB | Temurin 27.0.1.1 | 21 passed, with interception excluded |
| Team deployment from the workstation | Temurin 27.0.1.1 | 9 UI and API tests passed |
| Team deployment from GitHub Actions | Temurin 27.0.1.1 | [9 distinct tests passed across 3 runner jobs](https://github.com/CyborgCodeSyndicate/roa-playground/actions/runs/46699587524). The shared workflow generated the merged Allure report. |
