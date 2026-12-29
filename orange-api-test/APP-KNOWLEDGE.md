# OrangeHRM application knowledge

OrangeHRM Starter 5.9.1 is the application under test. This reference is for test design, implementation, and investigation across UI, API, database, and hybrid scenarios. Read [Start here](#start-here) and only the sections that apply to the task.

## Start here

1. Read the ticket or supplied scenarios for the expected business outcome, actor, and scope. Use the feature sections below as evidence and leads. Confirm material gaps or disagreements with the requirement owner.
2. Open the relevant [OpenAPI operation](https://78-18-4-18.sslip.io/docs/), [database table](https://78-18-4-18.sslip.io/docs/db/), or actual screen before choosing assertions. Check the [upstream 5.9.1 source](https://github.com/orangehrm/orangehrm/tree/v5.9.1) when the contract omits details or behavior differs. A matching source tag alone does not establish the deployed Git revision.
3. Use the layer named by the task. Assert visible behavior in a UI test, the public contract and business effect in an API test, and persistence in a DB check. In a hybrid test, use complementary assertions on the same test-owned records.
4. Establish the authorized environment, actor credentials, fixture ownership, and cleanup before execution. Pass the relevant section and exact source links to any delegated specialist.
5. Keep **expected**, **documented**, and **observed** behavior distinct. Report disagreements with the smallest useful evidence. Get a requirement decision before changing an exact expectation.

## Application and environments

OrangeHRM covers personnel records (PIM), account and organization administration, Leave, Time, Attendance, Recruitment, Performance, Claim, Buzz, Directory, Dashboard, and Maintenance. The frontend uses Vue custom controls. The backend exposes REST API v2, with persistence in MariaDB 11.4.

| Surface | Shared test environment |
| --- | --- |
| Browser entry | [OrangeHRM login](https://78-18-4-18.sslip.io/web/index.php/auth/login) |
| UI base | `https://78-18-4-18.sslip.io/web/index.php` |
| API base | `https://78-18-4-18.sslip.io/web/index.php/api/v2` |
| API contract | [Swagger UI](https://78-18-4-18.sslip.io/docs/) and [OpenAPI JSON](https://78-18-4-18.sslip.io/docs/openapi.json) |
| DB contract | [Browsable schema](https://78-18-4-18.sslip.io/docs/db/) and [schema JSON](https://78-18-4-18.sslip.io/docs/db/schema.json) |
| Test JDBC endpoint | `jdbc:mariadb://127.0.0.1:3307/orangehrm` with the local SSH tunnel open |

Use the module’s effective `config-<env>.properties` and launch settings to select the runtime. An archetype placeholder is an unmet prerequisite. The hosted URLs above identify the shared instance. The separately provisioned Docker copy described by the team uses `http://localhost:8080/web/index.php` without the site login. Use that copy for timing comparisons when it has been provisioned. Shared load affects timings.

The documented reset baseline is Bench Corp (US), four seed accounts, a January-start leave period, a Monday–Friday working week, and no leave types, entitlements, or requests. Treat these as baseline facts. Query or inspect current state when it affects a scenario.

## Actors and authentication

| Actor | Role in the application | Test use |
| --- | --- | --- |
| `Admin` | Administrator | Create approved fixtures and perform lifecycle cleanup. |
| `sam.supervisor` | Employee self-service (ESS) account with direct reports Eva and Ed | Read-only seed account for discovery and sign-in. Use an owned supervisor and reporting relationship for state-changing tests. |
| `eva.employee`, `ed.employee` | ESS employees reporting to Sam | Read-only seed accounts for discovery and sign-in. Create an owned employee and account for scenarios that change employee state. |

The shared environment has two independent authentication layers: site HTTP Basic Auth and the OrangeHRM application session. Use locally supplied values such as `OHRM_SITE_USER` and `OHRM_SITE_PASSWORD` for the site and the corresponding app account secret for the role. The team convention includes `OHRM_ADMIN_PASSWORD`, `OHRM_SUPERVISOR_PASSWORD`, `OHRM_EMP1_PASSWORD`, and `OHRM_EMP2_PASSWORD`. Check which inputs the current project actually reads. Keep values, authorization headers, cookies, and login forms out of source, prompts, command output, and test attachments.

- **API login**: send site Basic Auth on every hosted request, including login. GET `/auth/login` under the UI base to obtain the CSRF token and cookie context. POST form data with `_token`, `username`, and `password` to `/auth/validate` in the same cookie context. Verify a successful dashboard redirect and authenticated access. API calls use the `orangehrm` session cookie, which is scoped under `/web`. Keep one independent cookie context per actor. The OAuth2 flow in Swagger is a browser consent flow for mobile clients. Use the verified session flow for these tests.
- **Browser login**: establish site authentication using the browser or driver’s credential mechanism, then submit the normal OrangeHRM login form. Verify how the selected driver handles the site challenge before implementing the test. Automated browser authentication was not verified by the SCRUM-1 API run.
- **Database login**: the SSH account opens the transport. MariaDB authenticates separately using `MYSQL_USER` and `MYSQL_PASSWORD`. The shared test account is `qa_tests`.

## Business behavior by area

| Area | What to establish before asserting |
| --- | --- |
| **PIM and Admin** | An employee record and its application account have separate identities. Keep `empNumber`, employee ID, and account ID distinct. Account permissions and a supervisor’s reporting relationships are separate. Discover the current fields, actor permissions, and allowed operations for the screen or API before constructing fixtures. Useful starting points are `/api/v2/pim/employees`, `/api/v2/pim/employees/{empNumber}/supervisors`, and `/api/v2/admin/users`. |
| **Leave** | Tie the actor, leave type, entitlement, calendar, request and per-day records together. See [Leave rules and test oracles](#leave-rules-and-test-oracles). |
| **Time and Attendance** | Establish which employee and time period the record belongs to, the effective date/time settings, and the authorized actor. Start with Time and Attendance operations in OpenAPI. Some routes are omitted from the generated spec, so check 5.9.1 source for a missing operation. |
| **Recruitment** | Confirm the vacancy, candidate identity, and permitted transitions for the selected actor. Start with the vacancy and candidate operations and consult the schema or source for the exact relationship and allowed actions. |
| **Other modules** | The application inventory is a discovery index. For a new story, derive its expected outcomes from the requirement and verify the specific UI, API, or DB contract. |

### Leave rules and test oracles

The team guide documents the following observed behavior. The earlier SCRUM-1 API run exercised working-day reservation, overlap rejection, and insufficient balance. These are useful starting points for tests, with current setup and expectations verified per story.

| Scenario | Expected effect and what to check |
| --- | --- |
| Entitlement and eligibility | An employee can use entitled leave types. An additional entitlement for the same type and leave period adds to the available days. A duplicate leave-type name returns a validation error for `name`. |
| Full-day request | Choose a future Friday-to-Monday range within one leave period. If it cannot fit in the current period, read the next one from `GET /api/v2/leave/leave-periods` and check its holidays. Use that period for the entitlement and listing, and query the balance as of the selected start date. The range is inclusive. A working Friday through a working Monday charges two days if the weekend is non-working and neither weekday is a holiday. A pending request already reduces available balance. Verify the created request, charged days, status, and balance. |
| Partial and non-working days | A morning or afternoon half day counts as 0.5 days. A range with no working days returns HTTP 400 with `Failed to Submit: No Working Days Selected`. A reversed date range is a validation failure. For partial-day stories, confirm the requested duration type: `half_day_morning`, `half_day_afternoon`, or `specify_time`. |
| Overlap | A conflicting request for the same employee returns HTTP 400 with `Overlapping Leave Request Found`. Give the second submission enough remaining entitlement to isolate overlap. Verify the original remains and the second request was not created. Check that the rejected attempt left the balance unchanged. |
| Insufficient balance | A request above available balance, including a request without entitlement, returns HTTP 400 with `Leave Balance Exceeded`. Use valid non-overlapping workdays and verify no request was created and the balance remained unchanged. |
| Supervisor and cancellation | A supervisor can handle requests for their reports. An unrelated actor is unauthorized. Approval schedules eligible future leave days. Rejection returns the allocation to available balance, and a rejected request cannot be approved afterward. Verify the displayed or stored status for past dates separately. Eligible pending or scheduled requests can be cancelled and their days restored. Assert transitions and balance under the correct role. |
| Filtering | Leave lists support date range and status filters. Seed qualifying and non-qualifying owned records when testing filter semantics. Assert the identities returned and excluded. |

Read the effective leave period, workweek, and holidays before selecting dates. Use `GET /api/v2/leave/leave-period`, `GET /api/v2/leave/workweek`, and `GET /api/v2/leave/holidays`. Use ISO `YYYY-MM-DD` date inputs. Calculate availability against the effective calendar and evidence, including pending, scheduled, and taken days. Do not assume a fixed date or seed balance.

For full-day submissions, send `duration.type=full_day` with `leaveTypeId`, `fromDate`, and `toDate`. The employee comes from the authenticated session. The team guide reports that omitting `duration` defaulted to full day, while the specification marks it required. Test that difference only when omission is in scope.

## API contracts and assertions

Read the exact operation before coding. Paths below include `/api/v2` for lookup in Swagger. With an `api.base.url` that already ends in `/api/v2`, endpoint definitions are relative to that base.

| Task | Operation |
| --- | --- |
| Create or clean up a leave type | `POST` or `DELETE /api/v2/leave/leave-types` |
| Add or clean up an entitlement | `POST` or `DELETE /api/v2/leave/leave-entitlements` |
| Check eligible leave types and the employee’s balance | `GET /api/v2/leave/leave-types/eligible` and `GET /api/v2/leave/leave-balance/leave-type/{leaveTypeId}` |
| Apply for leave or find the employee’s requests | `POST` or `GET /api/v2/leave/leave-requests` |
| Cancel an owned request | `PUT /api/v2/leave/leave-requests/{leaveRequestId}` with `{"action":"CANCEL"}` |
| List or act on team requests | `GET /api/v2/leave/employees/leave-requests` or `PUT /api/v2/leave/employees/leave-requests/{leaveRequestId}` |

Common conventions in the guide are a `data` envelope with optional metadata and relationships, HTTP 422 for invalid parameters with `invalidParamKeys`, HTTP 400 for business rule rejections, and HTTP 403 for application permission failures. Confirm each operation and layer. If login fails, locate the failing step before changing test expectations: the site challenge and OrangeHRM session are separate.

Use endpoint enums, request/response models, and JSON paths through the ROA API ring. Assert meaningful response fields and persisted or visible effects as appropriate. Use owned IDs for follow-up reads. The earlier Leave investigation found differences between generated schemas and the 5.9.1 implementation for the balance data and leave breakdown shapes. Inspect a minimal sanitized sample before relying on those schemas. SCRUM-1 confirmed both rejection messages shown above without trailing periods. Keep exact-message assertions tied to the approved requirement.

## UI journeys

Use the right role and navigate through the relevant module. Keep API fixture setup separate from the UI step under test. Assert the user-visible outcome in the right view, such as the owned request and status in My Leave or the supervisor’s Leave List.

OrangeHRM uses custom Vue dropdowns, autocomplete fields, date pickers, and filtered or paginated tables. Inspect the rendered control. Prefer stable labels, roles, and container-scoped locators, and verify uniqueness in the intended state. Target owned records by their visible identity, avoid position-based row selection, and wait for observable readiness using ROA UI components. Recheck locators in the running environment when the source or screen changes.

## Database and hybrid checks

For DBeaver with a built-in tunnel, connect to remote loopback `127.0.0.1:3306` via `tunnel@78.18.4.18:22`. For the MCP and Maven tests, use the local SSH forward described below. The shared test account has `SELECT`, `INSERT`, `UPDATE`, and `DELETE` on the application schema. It cannot change the schema.

| Table | Important identity and semantics |
| --- | --- |
| `ohrm_leave_request` | Request header keyed by `id`. `emp_number` identifies the employee taking leave, and `leave_type_id` identifies the type. In an admin or supervisor flow, track the acting user separately. The header has no status column. |
| `ohrm_leave` | Rows for individual days. Use `leave_request_id` to match the owned request. Assert relevant `date`, `length_days`, and `status`. Status codes are `-1` rejected, `0` cancelled, `1` pending approval, `2` scheduled, `3` taken, `4` weekend, and `5` holiday. |
| `ohrm_leave_entitlement` and `ohrm_leave_type` | Entitlements track employee, type, period, `no_of_days`, and `days_used`. Both tables support soft deletion through `deleted`. |
| `hs_hr_employee` and `ohrm_user` | Employee records use `emp_number` internally. `employee_id` is a separate business identifier. Account rows link by `emp_number`, have an independent `id`, and can be soft-deleted. User role IDs are `1` Admin and `2` ESS. |
| `hs_hr_emp_reportto` | Supervisor and subordinate employee numbers are `erep_sup_emp_number` and `erep_sub_emp_number`. Reporting mode `1` is direct and `2` is indirect. |
| `ohrm_work_week` | Calendar day values `0` full working day, `4` half working day, and `8` non-working. |

In hybrid tests, correlate every assertion to the same owned identity. For example, provision the data via API, apply through the UI when the story is about the user journey, confirm the visible result, then query only the corresponding request-day rows if persistence is in scope. Bind parameters in ROA query enums, project only necessary columns, and account for soft deletion or intentional cancellation in the assertion.

### Database access for agents and tests

Use the `orangehrm-db` MCP when a task needs live schema facts, actual rows, or joins. Use `list_tables` or run `SHOW FULL TABLES`, `SHOW COLUMNS`, and targeted `SELECT` statements through `execute_sql`. To verify a foreign key, inspect `information_schema.KEY_COLUMN_USAGE` or the table definition. Give a specialist the exact schema or data question and share only the findings needed for the test. Skip live DB calls when the task can be completed from the API contract or the documented schema.

Use read-only SQL for discovery. Execute `INSERT`, `UPDATE`, or `DELETE` only when the requested testing task calls for it and the affected rows belong to that test. Identify the rows by their owned keys and account for cleanup. Keep repeatable database assertions and fixture operations in ROA via JDBC, using the repository's fixture and cleanup conventions. If MCP access is unavailable, use the relevant documentation or application source and report any essential facts that remain unverified.

Open the SSH forward in a separate terminal and leave it running.

```powershell
ssh -i "$env:USERPROFILE\.ssh\orangehrm_db" -o ExitOnForwardFailure=yes -N -L 127.0.0.1:3307:127.0.0.1:3306 tunnel@78.18.4.18
```

Set the following environment variables for the MCP. The ROA tests use `MYSQL_USER` and `MYSQL_PASSWORD` for authentication.

| Variable | Local value for the shared staging server |
| --- | --- |
| `MYSQL_HOST` | `127.0.0.1` |
| `MYSQL_PORT` | `3307` |
| `MYSQL_DATABASE` | `orangehrm` |
| `MYSQL_USER` | `qa_tests` |
| `MYSQL_PASSWORD` | Supply through your local secret setup. If you already set `OHRM_DB_PASSWORD` in this terminal, use `$env:MYSQL_PASSWORD = $env:OHRM_DB_PASSWORD`. |

For agents, launch Codex or Claude Code from `orange-api-test` with [MCP Toolbox v1.18.0](https://github.com/googleapis/mcp-toolbox/releases/tag/v1.18.0) on your PATH. The native provider configs launch the built-in `mysql/data` toolset. Approve `orangehrm-db` if Claude Code prompts you. For test runs, ROA reads the JDBC URL from `config-staging.properties`. The MariaDB driver reads `MYSQL_USER` and `MYSQL_PASSWORD` directly from the environment. Set those variables on your IntelliJ run configuration or in the shell that launches Maven. To point ROA tests at a different endpoint, override `db.default.host`, `db.default.port`, or `db.default.name` with JVM properties. In GitHub Actions, supply the credentials through secrets and provide a route to the database, such as an SSH forward.

## Shared data and safe cleanup

- Give each scenario unique fixtures and retain the IDs returned at creation. Keep seed accounts and global settings unchanged. Plan cleanup for partial setup and failures, and use ROA’s test-owned fixture and cleanup mechanisms where applicable.
- Cancel requests before removing their dependent entitlements, accounts, types, or employee records. Use the normal API for each owned resource. Leave requests are cancelled. Leave types, entitlements, and accounts are soft-deleted. Employee removal can be a hard delete. Verify the correct final state for each resource and report any residue.
- Coordinate parallelism on the shared environment. The team guide targets about ten concurrent test threads across the team. Resets are owner-managed. Browser control, database write access, or a published API operation does not by itself authorize a shared-data mutation.

## Evidence and limits

- The internal team setup guide and AI Testing Guide supply the auth flow, seed roles, operating boundaries, and observed Leave examples. Credential values belong in the team’s approved secret store.
- The hosted [OpenAPI JSON](https://78-18-4-18.sslip.io/docs/openapi.json) and [database schema JSON](https://78-18-4-18.sslip.io/docs/db/schema.json) were retrieved on 2026-12-11. They listed 275 API paths and 171 database tables. These are references for contract and structure. They do not establish current row contents, permissions for a specific actor, a browser locator, or the result of a new test run.
- The prior SCRUM-1 run supports the three Leave API scenarios. This reference does not establish a new UI or live JDBC test result, or verified business coverage across the other modules. Revalidate the smallest relevant surface for each new task.
