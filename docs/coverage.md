# ROA feature coverage

The audit used the `main` branches of the [three example modules](https://github.com/CyborgCodeSyndicate/roa-example-projects/tree/721eafa8730b66b2fbef914350fd6d2df85552a7) and [ROA libraries](https://github.com/CyborgCodeSyndicate/roa-libraries/tree/ea9ba1f4afe0022c28009e18573b21439bc8ca05), central AI marketplace revision `fa1b011`, and OrangeHRM `v5.9.1`. Execution uses ROA snapshot `0.0.0-SNAPSHOT-628414fa-49624491635`, utilities snapshot `0.0.0-SNAPSHOT-4310192-49552954704`, and the shared workflow's `rc/december-2026` branch. ROA plugins remain at `1.0.0-rc-3`. The matrix maps public behavior to real application scenarios; library unit tests cover internal branches and error paths.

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
| Custom assertion type registration and response validation | Assertions library README | `SkillAssertionTypes.MATCHES_CREATED_NAME` is registered in `ApiAssertions` and validates the real update response in `SkillsApiTest`. |
| Positive and negative API contracts, before/after API hooks and hook storage | API | Invalid skill validation and `ApiHooksTest` |
| API retry helpers with and without a request body, and a custom condition with repeated polls | API | Read-after-update, password validation with a non-secret sample, and an edit between observation attempts in `SkillsApiTest` |
| Independent Quest and sequential class-service lifecycle | Core library | `SequentialApiTest` |
| UI login with and without caching, cached session restoration, navigation, app-specific components and readiness hooks | UI simple and complex | `SkillsUiTest`, `OrangeControlsTest`, `SkillPersistenceTest` |
| Wrapped Selenium operations | Both UI example configurations | Enabled in both profiles. UI actions use Smart elements; optional dropdown, loader and dialog collections use ROA's empty-safe lookup. Required messages use a scoped visibility wait. |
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
| Request interception status/body, intercepted data consumed by a deferred creator | UI complex | `RequestInterceptionTest` reads a skill created by its journey, compares the intercepted name with the editor and API, and consumes it through a deferred creator. Records belong to the active Quest; CDP metadata and completion events are correlated by request ID. |
| Database engine, SQL parameters, result storage, typed projection, row count, row fields, column names, retry, DB journey, typed pre-arguments and soft assertions | UI complex and DB library | `SkillsDatabaseTest`, `SkillPersistenceTest` |
| Before/after DB hooks, arguments, hook storage, DML row count | UI complex and DB library | `SkillDbHooks`, `SkillsDatabaseTest` |
| UI-to-API-to-DB comparison in a single Quest | UI complex pattern | `SkillPersistenceTest` matches the ID, name and description |
| Distributed JUnit method discovery, independent runners, Selenium remote | Shared workflows | `roa-validation.yml` delegates discovery and execution using method-level `shared` tags recognized by the splitter. |
| Chrome and Edge provider selection | UI library factory and providers | Full suite uses Chrome. `SkillsUiTest` also passes locally with `-Dbrowser.type=EDGE`. The workflow exposes the provider and corresponding Grid image. |
| Protected test data and SSH access | Shared workflow and deployed environment | Individual GitHub Secrets become Maven properties. Each worker uses a pinned SSH host key and temporary agent; database credentials stay outside committed properties. |
| Configurable sensitive reporting | UI/API login and framework reports | `reporting.sensitive.keys=username` extends built-in credential masking from the target configuration. Password insertion also uses `SensitiveData`; ordinary skill names remain visible. Hard/soft sensitive input comparison failures are covered by library tests. |

## Environment and framework boundaries

| Boundary | Effect |
| --- | --- |
| The shared database requires an authorized tunnel | Both workstation and CI keys are enrolled. Full local and GitHub suites use the deployed database through SSH. Hooks and cleaners modify only test-owned rows. |
| Interception requires local `ChromeDriver` and CDP 158 | Chrome full runs include it. Grid and Edge subsets explicitly exclude it; the current framework guard does not support those sessions. |
| Current adapters resolve `StaticTestData` and `Ripper` on test methods and feed a flat list to row-element assertions | The suite uses method-level annotations and the whole-table target for enabled and clickable cell checks. |
| Changes are isolated to snapshot branches | Shared execution uses `rc/december-2026`, Compose v2, dynamic secret mapping, exact parent overrides and a maximum of four active test threads. No main branch is merged. |
| Automatic post-Deploy events load the default branch | The replacement libraries job can be dispatched and tested on the RC branch. Its automatic `workflow_run` activation requires the workflow change on `main`, as documented by [GitHub](https://docs.github.com/en/actions/reference/workflows-and-actions/events-that-trigger-workflows#workflow_run). |
| The test account has data access. | DB hooks seed and clean application rows. Schema migration requires an account with schema privileges. |
| OrangeHRM uses one relational backend | Multi-engine connectors and external test-management integrations require separate targets. |
| These OrangeHRM surfaces expose regular DOM, Vue dialogs and read-only table cells | Shadow DOM, embedded frames, native browser prompts and table-cell text entry have no target in these scenarios. Table action insertion is covered through `CellInsertion` and `CustomCellInsertion`. Password entry stays outside generic form insertion. |
| ROA registers Chrome and Edge providers by default | Custom driver registration is not exercised because this project uses the existing providers as requested. Specific forced Selenium recovery failure paths remain library-unit-test coverage. |
| The PIM sort menu offers ascending and descending and the employee-ID filter accepts one value | The suite validates those operations. A no-sort menu action and multiple selected filter values have no counterpart in this widget. |
| The skill table's exact dataset assertions read the shared skill list | Unrelated external skill mutations during that scenario can change its expected dataset. Test cleanup never removes records owned by another actor. |

Failures encountered during validation produced screenshots and filtered log attachments; the corrected scenarios pass. Framework failure-path tests are not counted as additional OrangeHRM scenarios.

## Verification

The module compiles with Java 17 language and API compatibility and executes on JDK 27.

| Target | Java | Result |
| --- | --- | --- |
| Team deployment, local `dev`, wrapped Chrome operations | Temurin 27.0.1.1 | 22 passed, zero failures, errors or skips. Includes the deployed database and interception. |
| Team deployment, local Edge provider | Temurin 27.0.1.1 | Both `SkillsUiTest` scenarios passed. |
| Team deployment, GitHub full suite with SSH and final additions | Temurin 27.0.1.1 | [22 passed with no tag exclusions](https://github.com/CyborgCodeSyndicate/roa-playground/actions/runs/49598097489). Includes operation wrapping, custom assertion dispatch, database hooks, combined persistence and interception. |
| Team deployment, GitHub Chrome Grid | Temurin 27.0.1.1 | [9 passed across two workers](https://github.com/CyborgCodeSyndicate/roa-playground/actions/runs/49595942947). |
| Team deployment, GitHub Edge Grid | Temurin 27.0.1.1 | [9 passed across two workers](https://github.com/CyborgCodeSyndicate/roa-playground/actions/runs/49593381462). |
| Libraries' replacement E2E job | GitHub Actions | [Single-job validation passed](https://github.com/CyborgCodeSyndicate/roa-libraries/actions/runs/49598069825). Reads the successful Deploy artifact, dispatches Playground with that version, and propagates its result. |
| Libraries reactor and quality gates | JDK 21 | 2,442 unit tests passed; one pre-existing disabled test. All 11 reactor projects and Checkstyle, JaCoCo and SpotBugs checks passed. |

Final local and remote report audits scanned 3,693 report/log files with zero matches for the supplied passwords, encoded HTTP Basic credentials or CI private-key content. Snapshot publication used **Deploy** with `version_bump=none`, `use_rc=false` and all modules; ROA snapshots resolve from GitHub Packages. SSH and optional snapshot-parent selection live in Playground's project action. The public workflow provides an opt-in setup hook and never edits a consumer POM itself.
