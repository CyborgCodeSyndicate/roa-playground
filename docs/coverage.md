# ROA feature coverage

The audit used the `main` branches of the [three example modules](https://github.com/CyborgCodeSyndicate/roa-example-projects/tree/721eafa8730b66b2fbef914350fd6d2df85552a7) and [ROA libraries](https://github.com/CyborgCodeSyndicate/roa-libraries/tree/ea9ba1f4afe0022c28009e18573b21439bc8ca05), central AI marketplace revision `fa1b011`, shared workflows revision `30b7eba`, and OrangeHRM `v5.9.1`. The suite uses the published ROA `0.0.0-SNAPSHOT-5ce18674-49634246736` artifacts, which contain fixes made after `1.0.0-rc-3`. The matrix maps public behavior to scenarios. ROA library unit tests also cover internal branches and error paths.

| Capability | Reference | OrangeHRM evidence |
| --- | --- | --- |
| Quest lifecycle, adapters, chained rings, `drop`, `complete`, project ring | All three modules | `EmployeeApiTests`, `HrWorkflowE2ETests`, and the project rings in `service/`, such as `EmployeeService` |
| Smoke and regression tags, Allure descriptions, artifacts and failure screenshots | All three modules | `Regression` on all 73 tests, `shared` on 24, `Smoke` on 10 and `interception` on 2; ROA reporting, CI artifacts |
| Eager `Craft`, deferred `Craft`, static data, test and substorage | All three modules | `EmployeeApiTests`, `EmployeeApiDbTests` (deferred), `AdminTests` (static data) |
| Repeatable ordered journeys with typed data, journey without parameters, `JourneyData(late = true)` | API and UI complex, core library | `HrWorkflowE2ETests`, `SkillApiTests` (late data), and the journey without data in `UiDatabaseTests` |
| Ripper cleanup after the test, API and database cleaners, hard cleanup verification | API and UI complex | `DataCleanerFunctions`: API cleaners in most tests, database cleaners in `SkillDbTests` and `HrWorkflowE2ETests` |
| API login annotation, cache, explicit login, UI cookie replay | API and UI complex | `SkillApiTests` (cache), `SystemUserApiTests` (explicit login), `AdminTests` and `HrWorkflowE2ETests` (UI session reused by the API) |
| Endpoint declarations and defaults, path/query/header modifiers, request/response DTOs | API and UI complex | `AppEndpoints`; query parameters in `EmployeeSearchApiTests`, path parameters in `SkillApiTests`, headers in `HrWorkflowE2ETests` |
| Request plus validation, separate requests with or without a body, stored response validation, repeat response history | API | `JobTitleApiTests`, `EmployeeSearchApiTests` (page offset), `SkillApiTests` (stored response and indexed extractors) |
| Status, header and body targets, hard and soft assertion callbacks | API | `EmployeeApiTests`; assertion callbacks in `JobTitleApiTests` and `SystemUserApiTests` |
| Every built-in assertion type, including EMPTY, ALL_NULL, and IS_NULL | API examples and core library | `EmployeeSearchApiTests`, `JobTitleSequentialApiTests`, `JobTitleApiTests` and `EmployeeApiTests`. Scalar null uses the registered predicate because the REST adapter rejects a null JSON path result before validation. |
| Positive and negative API contracts, before/after API hooks and hook storage | API | `EmployeeApiTests`: rejected employees and class-level hooks |
| API retry helpers with and without a request body, and a custom condition with repeated polls | API | `SkillApiTests` (with a body), `EmployeeSearchApiTests` (without a body), `JobTitleApiTests` (custom condition) |
| Independent Quest and sequential class-service lifecycle | Core library | `JobTitleSequentialApiTests` |
| UI login with and without caching, cached session restoration, navigation, app-specific components and readiness hooks | UI simple and complex | `LoginTests`, `EmployeeTests`, and `AdminTests` (cached login) |
| Input, button, link, list, alert, select, radio and checkbox | UI examples | `LoginTests`, `EmployeeTests`, `EmployeeListTests`, `JobDetailsTests` |
| Modal, toggle, accordion, loader, and tab | UI library | `EmployeeListTests` (modal, accordion, loader), `AddEmployeeFormTests` (toggle), `JobDetailsTests` (tab) |
| Generic DOM text assertion, hard and soft forms | UI simple | `AdminTests` checks the new job title as page text, in the hard form. The soft form is not covered. |
| Select option-count assertion | UI complex | Not covered. `JobDetailsTests` checks that a given option is offered, not how many there are. |
| Input enablement, value and error storage, clear, validation message | UI adapter | `AddEmployeeFormTests`; validation messages also in `LoginTests` |
| Back, forward, refresh, tabs and window switching | UI adapter | `JobDetailsTests` verifies history, a second browser tab and the reload on an employee's Job tab. |
| Explicit multi-option selection | UI complex | `AdminTests` assigns two test-owned employees to a new work shift and checks both. |
| Insertion model and ordered fields | Both UI modules | `Employee`, `JobTitle` and `LoginUser` fill their forms |
| Table model, complete and ranged reads with optional projected columns, single-row reads by index or criteria with optional projection | UI simple | `EmployeeListTableTests` (projected columns, row by criteria), `AdminTests` (complete table). Ranged reads and row reads by index are not covered. |
| Table and row extractors by index and criteria, exact dataset, element and value assertions, action cell lookup by index or criteria using a field or model | UI simple and table adapter | `EmployeeListTableTests` (exact dataset, element states, edit action), `AdminTests` (row values, unique rows). Row lookups use criteria; lookups by index are not covered. |
| Target-specific table sort and filter function | UI library | `EmployeeListTableTests` sorts two owned employees both ways and filters the PIM table by a single exact ID. |
| Request interception status/body, intercepted data consumed by a deferred creator | UI complex | `EmployeeTests` passes the intercepted employee number to an API call and reads the intercepted search total. A deferred creator does not use intercepted data. |
| Database engine, SQL parameters, result storage, typed projection, row count, row fields, column names, retry, DB journey, typed pre-arguments and soft assertions | UI complex and DB library | `SeedDataDbTests`, `SkillDbTests`, `AdminApiDbTests`, `UiDatabaseTests` |
| Before/after DB hooks, arguments, hook storage, DML row count | UI complex and DB library | `DbHookFlows`, `SeedDataDbTests`, `SkillDbTests` (hook arguments and changed rows) |
| UI-to-API-to-DB comparison in a single Quest | UI complex pattern | `HrWorkflowE2ETests` matches the employee's ID and names |
| Distributed JUnit method discovery, independent runners, Selenium remote | Shared workflows | `roa-validation.yml` delegates discovery and execution using method-level `shared` tags recognized by the splitter. |

## Environment and framework boundaries

| Boundary | Effect |
| --- | --- |
| The shared database requires an owner-authorized tunnel | Database tests need the tunnel and the database password. They are skipped when the password is missing or the database is unreachable, so they do not run in the GitHub workflow. |
| ROA interception requires a local `ChromeDriver` and uses CDP 158 | The Grid run excludes the `interception` tag. Both tests pass with local Chrome 159. |
| ROA resolves `StaticTestData` and `Ripper` on test methods and feeds a flat list to row-element assertions | The suite uses method-level annotations and the whole-table target for enabled and clickable cell checks. |
| The published shared workflow calls the legacy `docker-compose` executable and only accepts Maven credentials. | The playground calls the shared workflow's `orangehrm-test-secrets` branch, which uses Compose v2 and expands selected GitHub Secrets into Maven arguments on the protected test runner. |
| The test account has data access. | DB hooks only read. The skill tests, a journey and the database cleaners change rows that the test owns. Schema migration requires an account with schema privileges. |
| OrangeHRM uses one relational backend | Multi-engine connectors and external test-management integrations require separate targets. |
| The chosen OrangeHRM surfaces are regular DOM and Chrome runs are the selected browser boundary | Shadow-root search, automatic Selenium recovery policies, and other browser drivers remain unverified. The login form uses form insertion, and ROA reports typed values and request bodies in Allure. |
| The PIM sort menu offers ascending and descending and the employee-ID filter accepts one value | The suite validates those operations. A no-sort menu action and multiple selected filter values have no counterpart in this widget. |

Other public operations without end-to-end evidence include ranged table reads, row lookups by index, the row-elements table target, custom assertion registration, native browser prompt handling, and switching into embedded frames.

## Verification

| Target | Java | Result |
| --- | --- | --- |
| Team deployment and its database from the workstation | Corretto 17.0.12 | 73 passed, with interception |
| Team deployment from GitHub Actions | Temurin 27 | Not run yet with these tests |
