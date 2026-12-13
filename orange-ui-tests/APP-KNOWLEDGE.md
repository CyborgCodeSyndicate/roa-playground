# OrangeHRM application knowledge

Application reference for the `orange-ui-tests` ROA module. Revised on 12 December 2026 from the team's guides and the module source. This file contains no passwords, tokens, private keys or authenticated session data.

## 1. Scope and evidence

This file belongs only to **orange-ui-tests**. Its scope is **UI automation, database checks, and API request/response verification through ROA UI interception**. The module declares UI and DB adapters. UI interception observes browser-generated API traffic; it does not itself require or install a standalone API Ring. Application-specific login clients, components, interceptor entries, fixtures and tests must be implemented where absent. Adapt this document before reusing it in an API-only or hybrid module.

Use this document alongside the task's original requirements, the module's `AGENTS.md`, folder guides and installed ROA skills. Reading it does not authorize connecting, changing application data, installing integrations, changing permissions, resetting environments or publishing code. Follow the current task and workflow's authority.

Evidence has different meanings:

- **Documented application facts:** supplied by `AI-TESTING-GUIDE.md` and `TEAM-GUIDE.md`. The AI testing guide dates its Leave behavior verification to **27 November 2026**.
- **Source-backed examples:** routes, selectors and authentication implementations read from the sibling `roa-e2e-check` module on **9 December 2026**. These are implementation references, not proof of the currently deployed DOM or of compatibility with another browser/Grid configuration.
- **Configuration evidence:** module POM, credential interface, resource placeholders, interceptor skeleton and root CI caller rechecked on **12 December 2026**. Read current files and actual tool availability for live settings; earlier application-source references retain their own evidence dates.

No live login, database query or application test was performed while preparing this document. A working source checkout is not proof of the deployed revision. Requirements and approved specifications establish expected behavior; record conflicts with observations and resolve them rather than changing assertions to match the application.

## 2. Start a new task

1. Identify the requested behavior, required account role, intended environment and allowed changes. Preserve any supplied scenarios and acceptance criteria.
2. Inspect the current module configuration and relevant existing framework code. Resolve environment conflicts before connecting.
3. Check that required credential inputs exist without printing their values. Report missing variable names, bindings or access steps; never ask someone to paste a password into the conversation.
4. Read only the contracts, schema references and application areas needed for the task. Main supplies relevant application facts and source references to any specialists it delegates to.
5. Establish the required preconditions and ownership/cleanup of test data before executing changes.
6. Follow the matching installed ROA workflow and its current governance. This document does not replace its checkpoints, execution evidence or review.

## 3. Application and environments

| Item | Documented value |
| --- | --- |
| Product | OrangeHRM Starter, open source, version 5.9.1 |
| Front end | Vue 3 single-page application with custom OXD components |
| Back end | PHP 8.5, Symfony components, Doctrine ORM, REST API v2 |
| Database | MariaDB 11.4 |
| Application source reference | https://github.com/orangehrm/orangehrm, tag `v5.9.1` |
| Seed organization | Bench Corp, country US |
| Application areas | Admin, PIM, Leave, Time, Attendance, Recruitment, Performance, Claim, Buzz, Directory, Dashboard and Maintenance |

The shared deployment is a team test environment. The documented clean baseline has four employees and four user accounts, a calendar-year leave period, a Monday-Friday work week, and no leave types, entitlements or requests. This describes the baseline after an owner-managed reset, **not the current contents of the shared environment**. Never assume empty tables, fixed row counts or pristine state at test start.

### Shared staging endpoints

| Purpose | Address |
| --- | --- |
| UI base (`ui.base.url`) | `https://78-18-4-18.sslip.io/web/index.php` |
| Login page | `https://78-18-4-18.sslip.io/web/index.php/auth/login` |
| Dashboard route | `https://78-18-4-18.sslip.io/web/index.php/dashboard/index` |
| API base, for reference | `https://78-18-4-18.sslip.io/web/index.php/api/v2` |
| Swagger UI | `https://78-18-4-18.sslip.io/docs/` |
| OpenAPI document | `https://78-18-4-18.sslip.io/docs/openapi.json` |
| DB reference | `https://78-18-4-18.sslip.io/docs/db/` |
| MariaDB client endpoint | `127.0.0.1:3307` on the machine running an authorized SSH tunnel |

The shared app, API and documentation require the site HTTP Basic login. Obtain secrets through the approved private mechanism; do not embed credentials in URLs or copy authenticated headers into reports.

An optional owner-provided local Docker deployment uses `http://localhost:8080/web/index.php`, with its API below `/api/v2`, and no site HTTP Basic login. Confirm that this local deployment actually exists and is running before selecting it. AI benchmarks and timing comparisons belong on an isolated local deployment. A local deployment and shared staging are different targets with different prerequisites.

## 4. Accounts and secret references

The following are documented seed accounts, for orientation and read-only use. Account visibility and actions depend on the selected user's actual role and relationships.

| Account | Role | Documented relationship |
| --- | --- | --- |
| `Admin` | Admin | Full application administration access |
| `sam.supervisor` | ESS employee with supervisor responsibilities | Supervisor of Eva and Ed |
| `eva.employee` | ESS employee | Reports to Sam |
| `ed.employee` | ESS employee | Reports to Sam |
| `team` | Reverse-proxy HTTP Basic account | Grants entry to the shared site, before OrangeHRM login |
| `qa_tests` | MariaDB test account | Data read/write within its grants; schema changes are prohibited |
| `tunnel` | Server SSH account | Opens the authorized database forwarding channel |

Supervisor access is derived from reporting relationships; it is not a third OrangeHRM account role. Seed users are for login and reading. If a test changes an employee or their business data, create the required employee/account fixtures and relationships rather than changing seed records. Never substitute Admin for an ESS/supervisor permission test merely to make an operation succeed.

### Canonical credential names and property mapping

Use **ORANGEHRM_** consistently. `DataProperties` consumes the site, Admin, supervisor and employee mappings below through OWNER. ROA's typed `DbConfig.username()` and `password()` consume the DB properties, with the early JUnit binding described below.

| Environment variable | Account / purpose | Property mapping |
| --- | --- | --- |
| `ORANGEHRM_SITE_USER` | Shared-site HTTP Basic username (`team`) | `site.username` |
| `ORANGEHRM_SITE_PASSWORD` | Shared-site HTTP Basic password | `site.password` |
| `ORANGEHRM_ADMIN_USER` | Admin username (`Admin`) | `username` for Admin login |
| `ORANGEHRM_ADMIN_PASSWORD` | Admin application password | `password` for Admin login |
| `ORANGEHRM_SUPERVISOR_USER` | Supervisor username (`sam.supervisor`) | `supervisor.username` |
| `ORANGEHRM_SUPERVISOR_PASSWORD` | Supervisor application password | `supervisor.password` |
| `ORANGEHRM_EMP1_USER` | First employee username (`eva.employee`) | `employee1.username` |
| `ORANGEHRM_EMP1_PASSWORD` | First employee application password | `employee1.password` |
| `ORANGEHRM_EMP2_USER` | Second employee username (`ed.employee`) | `employee2.username` |
| `ORANGEHRM_EMP2_PASSWORD` | Second employee application password | `employee2.password` |
| `ORANGEHRM_DB_USER` | MariaDB username (`qa_tests`) | `db.default.username` |
| `ORANGEHRM_DB_PASSWORD` | MariaDB password | `db.default.password` |

Employee 1 always means Eva; employee 2 means Ed. Use only the account role required by the scenario. Do not substitute Admin for an ESS or supervisor permission check. Access site and application inputs through `Data.testData()` and its typed `DataProperties` methods: `siteUsername()`/`sitePassword()`, `username()`/`password()`, `supervisorUsername()`/`supervisorPassword()`, `employee1Username()`/`employee1Password()` and `employee2Username()`/`employee2Password()`.

The module's OWNER test-data interface uses MERGE with `system:properties`, `system:env` and `classpath:${test.data.file}.properties`, in that priority order. A test-data entry such as `password=${ORANGEHRM_ADMIN_PASSWORD}` resolves from those inputs. Explicit property keys and same-named Java placeholder inputs take precedence over environment values. Avoid logging configuration objects or resolved credentials; OWNER configuration objects can expose their contents when converted to text.

ROA's internal DB configuration is separate and does not load `system:env`. The module's `DatabaseCredentialsListener` is automatically registered through `src/test/resources/META-INF/services/org.junit.platform.launcher.LauncherSessionListener`. At JUnit launcher-session opening, before test discovery and ROA configuration initialization, it loads the selected DB resource and binds its canonical placeholders to same-named Java system properties. It also supplies absent module defaults from `system.properties`, so direct JUnit execution does not require Maven's file-selector mappings.

Existing Java system properties always win. A direct `db.default.username`/`db.default.password` override or a selected resource without the canonical placeholder does not require that environment variable. Existing `ORANGEHRM_DB_USER`/`ORANGEHRM_DB_PASSWORD` Java properties override the environment. Missing or blank required DB inputs fail before discovery with variable/property names only; explicit blank overrides fail rather than silently falling back. Both inputs are validated before either binding is published. The binding is idempotent and remains in the JVM for the test process lifetime; it does not open a DB connection. It runs for every JUnit launcher session using this module's test classpath, including UI-only and configuration test selections. Non-JUnit entry points must establish bindings before loading ROA themselves.

Surefire's XML JVM-property dump is disabled in this module because these runtime properties contain credentials. Do not re-enable it, dump the process environment, enable Maven debug output with secrets present, or attach configuration objects, authentication traffic or credential-bearing screenshots. The module's local regression tests isolate their child JVMs with synthetic credential inputs and check their output for dummy-value leakage. This does not make arbitrary logging or future framework attachments safe.

Supply these names through Windows user environment variables for local work and through Actions secrets mapped to the actual test-running step for CI. Existing IntelliJ, terminal and Codex processes may require a full restart to inherit new user variables. Windows environment variables are not an encrypted vault. Keep actual passwords outside this file and tracked configuration; do not paste them into logs or reports.

For database exploration through an MCP tool, consult AI-SETUP.md and the current provider configuration. Tool availability does not grant permission to modify shared data. Automated test database operations use the ROA DB Ring.

The application base URL is nonsecret configuration in `ui.base.url`. SSH uses the `tunnel` account and the developer's registered key. Keep the private key outside Git, use its normal passphrase/unlocking mechanism, and supply a separately authorized CI key where required. Do not copy key contents into application credential variables. Cookies, CSRF tokens and temporary API session data are obtained during login and retained for the runtime scope. No static API bearer token is defined for this login flow.

## 5. Login flow

### Two separate authentication layers on shared staging

1. **Site HTTP Basic authentication:** the reverse proxy requires the `team` account before the application, API or docs can be reached. The team guide says the proxy removes this authentication before forwarding requests to OrangeHRM.
2. **OrangeHRM application authentication:** submit the normal login form using the selected application account. OrangeHRM maintains its own authenticated session.

A Basic-auth challenge is not the OrangeHRM login form. A successful site login does not authenticate an application user. A MariaDB login uses the DB account and is independent of both.

### UI automation sequence

1. Confirm the intended origin and that the test's credential inputs resolve correctly.
2. Configure the browser's supported HTTP Basic authentication handler for that origin before initial navigation. The local deployment does not require this site login.
3. Navigate to `ui.base.url + /auth/login`.
4. Fill the username and password fields using the selected role's private credential inputs.
5. Submit Login through the ROA UI framework.
6. Wait for a meaningful authenticated-page signal and the expected route. Check the resulting role/session before continuing; do not treat a successful button click as proof of login.

The sibling module's `OrangeUiLogin` uses `SiteAuthentication`, a `BaseLoginClient`, the UI Ring and a dashboard marker. `SiteAuthentication` supports Selenium `HasAuthentication` and an augmented DevTools authentication handler scoped to the configured origin. These are references to inspect and adapt, not a declaration that the new module already implements login.

The original guides mark browser HTTP Basic handling as needing runtime confirmation. Browser version, local versus remote execution and Grid capabilities can affect it. Confirm the selected approach through an authorized test run. Keep credentials out of navigated URLs, screenshots, logs and recorded network headers.

For MCP/browser exploration, follow the installed workflow's current restrictions. If an authenticated browser or human-performed login is required, use that approved handoff. This reference does not bypass tool permissions or enable otherwise prohibited agent-executed application changes.

## 6. UI navigation and component facts

After login, discover the relevant visible menu for the current role. The sibling module locates the sidebar with `aside ul.oxd-main-menu`. Missing Admin controls under an ESS user may be expected. Check session and requirements before treating a role-dependent menu as a locator defect.

These route suffixes are defined in the sibling `Screens` enum. Append them to the UI base, which already ends in `/web/index.php`. Verify the relevant deployed page before implementing or repairing its model.

| Screen | Route suffix |
| --- | --- |
| Login | `/auth/login` |
| Dashboard | `/dashboard/index` |
| Skills list | `/admin/viewSkills` |
| Add skill | `/admin/saveSkills` |
| Employee list | `/pim/viewEmployeeList` |
| Add employee | `/pim/addEmployee` |
| Leave types | `/leave/leaveTypeList` |
| Define leave type | `/leave/defineLeaveType` |
| Leave list | `/leave/viewLeaveList` |
| Buzz | `/buzz/viewBuzz` |
| Locations | `/admin/viewLocations` |
| Add location | `/admin/saveLocation` |
| Add work shift | `/admin/saveWorkShifts` |

Direct navigation is useful for setup when the scenario allows it. A scenario testing menu navigation must exercise the actual navigation rather than bypassing it with a URL.

Login locator candidates from the sibling code are `input[name=username]`, `input[name=password]`, `button[type=submit]` and the authenticated marker `.orangehrm-dashboard-grid`. Recheck their uniqueness and state in the intended browser. Store verified locators in the target module's element enums, not in test methods or this document as an alternative source of truth.

OrangeHRM uses custom OXD dropdowns, autocomplete inputs, date pickers, filtered tables, dialogs and loaders. A visually select-like widget is not necessarily a native HTML `<select>`. Inspect its actual markup and behavior. Use observable readiness and bounded waits for loading, filtering, saves and modal transitions. Identify rows by test-owned business identifiers, rather than row position or total counts in a shared table. Distinguish no records, loading and permission/error states.

## 7. API context and UI interception

This module supports API-level checks **within UI tests**, using ROA UI interception. Keep endpoint and request/response context here so a browser action can be verified at the page and network levels. This does not declare or install a standalone API adapter or API Ring.

### From UI action to API response

1. Establish the business requirement and the UI action being tested.
2. Confirm the relevant endpoint and contract using current OpenAPI documentation, approved source or bounded runtime evidence. Observed behavior is not itself the business oracle.
3. Add a narrowly matched URL substring to `ui/interceptor/RequestsInterceptor.java`, implementing `DataIntercept`, and configure `@InterceptRequests` using the installed ROA UI reference.
4. Start interception before the action, perform it through the UI Ring, wait for the relevant response and extract it through the framework's supported interception API. Do not confuse unrelated traffic matching a broad URL prefix with the target action.
5. Assert the required HTTP status and business fields together with the appropriate UI result. Add DB checks when persistence is part of the requirement. Avoid storing raw authenticated traffic in reports, knowledge files or attachments.

Example: an Admin submits a valid leave type in the UI. Capture its creation request using the endpoint verified for the deployment. Check the expected success status and the name/identity in the response, then the visible result. When persistence is in scope, use the returned identity for a bounded DB assertion and register cleanup. A duplicate-name case validates the documented validation response and visible error; do not adjust the expected result merely to match an unexpected response.

Interception reuses the authenticated browser session; it does not require another application password or a static API token. Check interception support for the actual browser, driver and remote Grid. The module's interceptor enum is currently an empty skeleton, so no application endpoint is implemented just by documenting this flow.

### Authentication and contract reference

The team guide describes session authentication as follows. This is useful contract/diagnostic context, not a requirement to create a separate HTTP client:

1. GET `{ui.base.url}/auth/login` and extract the form token from the HTML's encoded `:token` attribute.
2. POST `{ui.base.url}/auth/validate` as form data with `_token`, `username` and `password`.
3. The documented success response redirects to the dashboard and sets an `orangehrm` cookie with path `/web`.
4. Subsequent requests use that session. Shared staging also requires site HTTP Basic authentication. Keep tokens, cookies and authentication headers private.

The OAuth flow in the OpenAPI document is the mobile-app authorization flow; this guide describes the team's session-based automation flow.

The documented API response envelope is `data`, `meta`, `rels`. The guide records validation errors as HTTP 422 with `Invalid Parameter` and `invalidParamKeys`, business-rule errors as HTTP 400, and permission errors as HTTP 403. Verify the specific operation before asserting these outcomes.

The supplied OpenAPI snapshot reports 275 paths, 490 operations and 171 schemas. Sixteen routes lacked annotations, including some timesheet, report and attendance routes. Leave `duration` is documented as required in the spec while the observed application accepted omission for a full-day request. Preserve and report contract/behavior disagreement instead of silently choosing one side.

Swagger UI's **Try it out** can modify shared application data. Treat it as an application action, not passive documentation reading. A request for independent API calls, API fixtures or a dedicated API Ring requires a separate capability/scope decision; UI interception alone does not add them.

## 8. Database access and ROA configuration

The shared MariaDB service is private and reached through SSH. The documented SSH account is `tunnel` on `78.18.4.18`, port 22. The owner must register each developer's public key. A private key stays on its owner's machine; the key label identifies its owner and is not an SSH or DB username.

An existing authorized key can open a local tunnel, for example:

```powershell
ssh -i "$env:USERPROFILE\.ssh\orangehrm_db" -N -o ExitOnForwardFailure=yes -L 127.0.0.1:3307:127.0.0.1:3306 tunnel@78.18.4.18
```

This is an access reference, not an instruction to open the connection merely because this document was read. Verify the server's host key through the owner-approved mechanism. A passphrase-protected key needs its normal unlocking mechanism. Keep a manually opened tunnel alive for the DB work session.

| Purpose | Endpoint |
| --- | --- |
| ROA / local MCP / a client using the external tunnel | `127.0.0.1:3307` on the tunnel's machine |
| MariaDB on the remote server | `127.0.0.1:3306`, reached through SSH |
| DBeaver with its own built-in SSH tunnel | Configure the remote DB target as `127.0.0.1:3306`; do not assume it exposes a reusable local port 3307 |

The client using localhost must run in the tunnel's network environment. A remote runner, MCP service or container cannot automatically use a developer's localhost connection. A successful local listener is not proof of DB authentication or correct database selection.

The target ROA JDBC URL is:

```properties
db.default.type=MARIADB
db.full.connection.string=jdbc:mariadb://127.0.0.1:3307/orangehrm
db.default.username=${ORANGEHRM_DB_USER}
```

The staging resource also supplies `db.default.password=${ORANGEHRM_DB_PASSWORD}` and `db.default.name=orangehrm`; Section 4 describes its early runtime binding. An alternative is to omit `db.full.connection.string` and supply `db.default.host`, `db.default.port` and `db.default.name`. A nonempty full connection string takes precedence. Never put credentials in a JDBC URL.

The documented `qa_tests` account has SELECT/INSERT/UPDATE/DELETE privileges, with no CREATE/ALTER/DROP. Actual ability is not permission to modify arbitrary shared records. Tests use the ROA DB Ring for authorized operations on their own fixtures. Follow current repository policy for investigation; this file does not authorize manual SQL on the shared environment.

The DB reference describes 171 tables in 16 modules, 1,067 columns and 172 foreign keys in the supplied snapshot. Use the relevant current schema reference or approved metadata evidence before adding a query. Both `hs_hr_` and `ohrm_` table prefixes are used.

## 9. Database facts for relevant assertions

The following are facts reported by the team AI guide. Confirm applicability to the task's environment and deployed revision.

| Fact | Documented value |
| --- | --- |
| Daily leave status, `ohrm_leave.status` | -1 rejected; 0 cancelled; 1 pending approval; 2 scheduled; 3 taken; 4 weekend; 5 holiday |
| Request status | `ohrm_leave_request` has no request-status column; inspect its daily `ohrm_leave` rows |
| Account roles, `ohrm_user.user_role_id` | 1 Admin; 2 ESS |
| Supervisor relationship | A relationship in `hs_hr_emp_reportto`; not a separate user-role ID |
| Reporting method | 1 Direct; 2 Indirect |
| Work-week day codes | 0 full day; 4 half day; 8 non-working |
| Soft deletion | Leave types, entitlements and user accounts retain rows with `deleted = 1` |
| Employee deletion | Employees are removed from `hs_hr_employee` |

Queries for active business records must account for applicable soft-delete filters. Cleanup expectations differ by entity. Do not infer that a row still existing always means cleanup failed, or that absence of a parent alone proves all dependent data was reconciled.

## 10. Shared test data and cleanup

- Create unique, test-owned fixtures. Include a run/thread identifier within the contract's field-length limits and track created IDs.
- Preserve seed accounts and other people's data. Do not depend on another test's order, records, fixed totals or leftovers.
- Prefer existing approved setup paths that keep the UI action under test focused. The source guide generally prefers API setup, but this module's UI + DB scope still applies.
- Register cleanup through the project's normal ROA data-creator/precondition/cleaner mechanisms. Clean up after failure as well as success and respect entity dependencies.
- Leave requests are cancelled, not deleted. Leave types, entitlements and accounts can be soft-deleted. Verify the expected cleanup state for the entities this run owns.
- Report cleanup failures and residual identities. Do not repair them by resetting the shared environment or deleting broad ranges of records.
- Keep total team concurrency around ten test threads across developers and CI combined. Per-runner and matrix fan-out both contribute to this total. Avoid performance conclusions from shared-server timing.
- Server resets, deployment changes, migrations, SSH-account administration and infrastructure changes remain owner-managed activities outside application test automation.

## 11. Leave behavior recorded by the team

These are the team's documented observations from **27 November 2026**, to be reconciled with the task's authoritative requirements. They do not establish unverified rules for other modules.

1. Admin creates leave types. Duplicate leave-type names are refused with HTTP 422 and a `name` validation error.
2. Adding a second entitlement for the same type and period adds to the existing entitlement; the documented example is 10 + 2 = 12 days.
3. An employee sees only eligible leave types for which they have entitlement.
4. Full-day leave counts working days; the documented default-calendar Friday-to-Monday example is two days.
5. A morning or afternoon half day counts 0.5 days.
6. A weekend-only request is refused with HTTP 400, `Failed to Submit: No Working Days Selected`.
7. Overlap with the same employee's existing leave is refused with HTTP 400, `Overlapping Leave Request Found`.
8. Requests exceeding the remaining balance are refused with HTTP 400, `Leave Balance Exceeded`; the guide records the same error for an employee without entitlement.
9. Pending leave reduces available balance: entitlement minus pending, scheduled and taken leave.
10. A supervisor sees and approves/rejects requests for employees they supervise.
11. Employees cannot approve their own requests: the guide records HTTP 400, `Performed action not allowed`. An unauthorized non-supervisor acting on someone else's request receives HTTP 403.
12. Approval changes days to scheduled; rejection restores balance. A rejected request cannot subsequently be approved.
13. Employees can cancel their own pending or scheduled requests, restoring the affected balance.
14. Leave lists support date/status filters; the documented daily status values are -1 through 3 for the relevant business statuses.
15. Past dates are accepted and the request becomes pending in the documented case.
16. An end date before the start date is refused with HTTP 422; the guide identifies `fromDate` and `duration` among the invalid parameters.
17. Leave requests support cancellation, not deletion. A leave type in use can be soft-deleted in the documented behavior.

Use the application's intended calendar, holidays, timezone and leave period when selecting dates. Derive fixture dates from an explicit or captured run reference and keep the scenario deterministic. Do not hardcode a date that will become historical or assume every weekday is a working day in every configuration.

## 12. Module setup and integration references

This file deliberately does not pin marketplace/framework releases or list enabled and disabled integrations. For current versions, settings, integrations, credential readers and per-developer prerequisites, read the module's actual POM, `ai-config.yaml`, provider configuration and `AI-SETUP.md`. A configured server is not proof of authentication, connection or tools available in the current assistant session.

- Module: `orange-ui-tests`; Maven group/artifact: `io.cyborgcode.roa.usage:orange-ui-tests`; Java package: `io.cyborgcode.roa.usage`.
- UI and DB adapters and the MariaDB JDBC driver are declared. `Rings` registers UI and DB. API traffic generated by UI actions can be verified through UI interception; a standalone API adapter is not declared.
- The `staging` profile selects application and test-data resources. Consult the current POM and `system.properties` for file names, Java requirements and execution settings.
- Configuration implementation on **12 December 2026** supplies the documented staging UI URL, database name and full JDBC URL, canonical credential placeholders, typed test-data accessors and automatic early JUnit DB binding. Local dummy-value checks verify resolution; they do not verify live authentication or connectivity.
- Input, button and select type enums and the interceptor enum remain empty skeletons. Their archetype component defaults were removed from staging configuration because no implemented OXD type can be named yet. Implement and verify the needed components before configuring these defaults or running UI behavior tests. A key, dependency or folder guide is not an implemented application capability.
- Keep the application-knowledge reference in project instructions. Resolve current integration prerequisites through `AI-SETUP.md` and live configuration instead of duplicating changing enablement states, versions, machine-specific launcher paths or credentials here.

From this module:

```powershell
mvn -q -B test-compile
mvn -B test -Pe2e,staging "-Dtest=<Class>#<method>"
```

Use actual implemented tests. Compilation is not execution: verify nonzero test counts and real results. `CredentialConfigurationTest` exercises local configuration contracts without contacting OrangeHRM or MariaDB. Direct IntelliJ JUnit execution bypasses Surefire; retain test resources and JUnit launcher service auto-registration on its classpath and ensure IntelliJ inherits the required inputs. Reload Maven after dependency changes and fully restart IntelliJ if environment variables were added or changed while it was running.

## 13. CI and connectivity readiness

The root caller `.github/workflows/roa-validation.yml`, rechecked on 12 December 2026, targets `roa-e2e-check` and defaults to the `shared` tag. It does not currently target this module. Existing DB methods in that sibling use `Regression`, so default shared-only selection does not prove DB execution.

The caller uses `roa-github-workflows/.github/workflows/roa-tests.yml` at `orangehrm-test-secrets`. The inspected reusable workflow runs Maven on each matrix runner and has no SSH tunnel bootstrap. Its selected `ROA_TEST_PROPERTIES` JSON secret is converted into Maven properties, with individual values masked. Preserve the other property entries when supplying DB credentials.

Expose the Section 4 canonical credential names from Actions secrets in the job/step that actually starts Maven. Windows user variables on a developer laptop are not present on GitHub runners. Reusable workflows must receive the required secrets and forward them to execution. Existing JSON-property delivery and environment-variable delivery are different mechanisms: inspect the current workflow, preserve unrelated entries and configure the intended binding explicitly.

Remote DB execution requires a separately authorized CI SSH key, verified host identity, noninteractive authentication, an active tunnel on every DB test worker, and the correct DB credentials. The tunnel must share the test JVM's network environment. A tunnel started on a developer laptop or a different Actions job is not available to the runner's localhost. Selenium Grid browser containers do not own the test JVM's DB connection.

Before DB-dependent execution, verify connection/authentication to the intended database through the approved ROA path with a bounded readiness check. An open port alone is insufficient. Run the intended nonzero test selection, preserve meaningful failures, and close run-owned tunnels/temporary credential files during cleanup. Adding knowledge documentation alone does not implement this CI bootstrap.

## 14. Troubleshooting orientation

| Symptom | First distinction to investigate |
| --- | --- |
| Browser never reaches OrangeHRM login | Site HTTP Basic handling, selected origin and browser capabilities |
| Login form is visible but login fails | Selected application role/account and actual credential binding |
| Expected menu/control missing | Current role, session, loaded page and readiness before changing locators |
| `Permission denied (publickey)` | Owner registration of the matching public key and chosen private-key path |
| Local port 3307 connection refused | Tunnel lifecycle and the client's actual network environment |
| Port 3307 already occupied | Existing tunnel/process; reconcile ownership or deliberately choose another local port |
| MariaDB access denied | DB identity, runtime password resolution and grants; not the application's Admin password |
| JDBC URL failure | Active full connection string, template placeholders and driver/type configuration |
| Expected DB row absent | Actual action result, owned identifiers, commit/readiness and applicable soft-delete filters |
| Build succeeds but no test evidence | Module/profile/tag/method selection and actual report counts |

Report the source and environment of a finding. Do not expose passwords, headers, cookies, personal records or full sensitive payloads while diagnosing it.

## 15. Source references and maintenance

Primary team references used for this document:

- `AI-TESTING-GUIDE.md`: supplied application architecture, endpoints, authentication, schema notes and Leave observations; its Leave verification date is 27 November 2026.
- `TEAM-GUIDE.md`: supplied shared-environment access, seed roles, SSH tunnel and collaboration constraints. The credential-bearing original stays private; only redacted/nonsecret facts were used here.

Repository references inspected on 9 December 2026:

- This module's `pom.xml`, `AGENTS.md`, `ai-config.yaml`, `src/main/resources/system.properties` and `config-staging.properties`; configuration interfaces and the interceptor skeleton were rechecked on 12 December 2026.
- In sibling `roa-e2e-check`, under `src/main/java/io/cyborgcode/playground/`: `ui/elements/Screens.java`, `NavigationList.java`, `InputFields.java`, `ButtonFields.java`, `ui/authentication/OrangeUiLogin.java`, `SiteAuthentication.java`, and `data/test_data/DataProperties.java`; also its staging test-data properties.
- The root ROA validation caller and referenced shared workflow's test execution job.
- Installed/source ROA investigation guidance for provenance, application-source hints and bounded exploration.

Update this document when the application version, environment, role model, login flow or test-ownership rules change. Keep implementation details in the framework source and authoritative contracts. Record verification date, environment and source for corrected facts. Preserve unresolved disagreements rather than presenting an assumption as verified knowledge.
