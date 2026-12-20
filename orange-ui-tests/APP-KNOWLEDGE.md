# OrangeHRM application knowledge

## Application and environments

| Item | Documented value |
| --- | --- |
| Product | OrangeHRM Starter, open source, version 5.9.1 |
| Front end | Vue 3 single-page application with custom OXD controls |
| Back end | PHP 8.5, Symfony components, Doctrine ORM, REST API v2 |
| Database | MariaDB 11.4 |
| Application source | https://github.com/orangehrm/orangehrm, tag `v5.9.1` |
| Seed organization | Bench Corp, country US |
| Application areas | Admin, PIM, Leave, Time, Attendance, Recruitment, Performance, Claim, Buzz, Directory, Dashboard and Maintenance |

The shared deployment is a team test environment. Its documented clean baseline has four employees and four user accounts, a calendar-year leave period, a Monday-Friday work week, and no leave types, entitlements or requests. This describes a reset baseline, not the current shared contents.

### Shared staging endpoints

| Purpose | Address |
| --- | --- |
| UI base | `https://78-18-4-18.sslip.io/web/index.php` |
| Login page | `https://78-18-4-18.sslip.io/web/index.php/auth/login` |
| Dashboard | `https://78-18-4-18.sslip.io/web/index.php/dashboard/index` |
| API base | `https://78-18-4-18.sslip.io/web/index.php/api/v2` |
| Swagger UI | `https://78-18-4-18.sslip.io/docs/` |
| OpenAPI document | `https://78-18-4-18.sslip.io/docs/openapi.json` |
| DB reference | `https://78-18-4-18.sslip.io/docs/db/` |

The shared application, API and documentation require site HTTP Basic authentication.
An optional local Docker deployment uses `http://localhost:8080/web/index.php`, with its API below `/api/v2` and no site HTTP Basic authentication. It is a separate target from shared staging.

## Accounts, roles and credential references

| Account | Role | Relationship or access |
| --- | --- | --- |
| `Admin` | Admin | Full application administration access |
| `sam.supervisor` | ESS employee with supervisor responsibilities | Supervisor of Eva and Ed |
| `eva.employee` | ESS employee | Reports to Sam |
| `ed.employee` | ESS employee | Reports to Sam |
| `team` | Reverse-proxy HTTP Basic account | Entry to the shared site before OrangeHRM login |
| `qa_tests` | MariaDB test account | SELECT/INSERT/UPDATE/DELETE; no CREATE/ALTER/DROP |

Supervisor access comes from reporting relationships, not a third OrangeHRM account role. Visible menus and permitted actions depend on the signed-in user's role and relationships. Seed users are reserved for login and reading.

### Canonical credentials

These are references only; actual secret values belong outside this document.
Employee 1 means Eva; employee 2 means Ed.

| Environment variable | Account / purpose | Property mapping |
| --- | --- | --- |
| `ORANGEHRM_SITE_USER` | Shared-site HTTP Basic username (`team`) | `site.username` |
| `ORANGEHRM_SITE_PASSWORD` | Shared-site HTTP Basic password | `site.password` |
| `ORANGEHRM_ADMIN_USER` | Admin username (`Admin`) | `username` |
| `ORANGEHRM_ADMIN_PASSWORD` | Admin application password | `password` |
| `ORANGEHRM_SUPERVISOR_USER` | Supervisor username (`sam.supervisor`) | `supervisor.username` |
| `ORANGEHRM_SUPERVISOR_PASSWORD` | Supervisor application password | `supervisor.password` |
| `ORANGEHRM_EMP1_USER` | First employee username (`eva.employee`) | `employee1.username` |
| `ORANGEHRM_EMP1_PASSWORD` | First employee application password | `employee1.password` |
| `ORANGEHRM_EMP2_USER` | Second employee username (`ed.employee`) | `employee2.username` |
| `ORANGEHRM_EMP2_PASSWORD` | Second employee application password | `employee2.password` |
| `ORANGEHRM_DB_USER` | MariaDB username (`qa_tests`) | `db.default.username` |
| `ORANGEHRM_DB_PASSWORD` | MariaDB password | `db.default.password` |

## Authentication

Shared staging has two independent authentication layers:

1. The reverse proxy requires site HTTP Basic authentication before the application, API or docs are reachable. The proxy removes that authentication before forwarding to OrangeHRM.
2. OrangeHRM accepts the selected application account through its login form and maintains an authenticated session.

Site authentication does not sign in an OrangeHRM user. MariaDB authentication is independent of both.

The documented application session flow is:

1. GET the UI base plus `/auth/login`; the form token is in the HTML's encoded `:token` attribute.
2. POST the UI base plus `/auth/validate` as form data with `_token`, `username` and `password`.
3. Successful authentication redirects to the dashboard and sets an `orangehrm` cookie with path `/web`.
4. Subsequent requests use that session. Cookies, CSRF tokens and temporary session data are obtained during login; no static API bearer token is defined for this flow.

The OAuth flow in the OpenAPI document is the mobile-app authorization flow.

## Navigation and UI behavior

Navigation menus depend on the signed-in user's role. Admin controls may be absent for an ESS user.
Route suffixes below are relative to the UI base ending in `/web/index.php`.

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

OrangeHRM uses custom OXD dropdowns, autocomplete inputs, date pickers, filtered tables, dialogs and loading indicators. A visually select-like control is not necessarily a native HTML select. Empty results, loading and permission/error states are distinct.

### Skills

Skills are under **Admin → Qualifications → Skills**. Qualifications may appear under More at narrower window widths.
The form contains Name and Description. Shared staging displays Name-field validation messages `general.required` for an empty name and `general.already_exists` for a duplicate name; these are translation keys rather than English display text.

## API facts

The documented response envelope contains `data`, `meta` and `rels`.
Validation errors are documented as HTTP 422 with `Invalid Parameter` and `invalidParamKeys`; business-rule errors as HTTP 400; permission errors as HTTP 403. Specific operation contracts determine the applicable response.

The supplied OpenAPI snapshot describes 275 paths, 490 operations and 171 schemas. Sixteen routes lack annotations, including some timesheet, report and attendance routes. These snapshot counts do not establish current deployment completeness.
Leave `duration` is required in the specification, while documented application behavior accepts omission for a full-day request; this is an unresolved contract/behavior discrepancy.
Swagger UI's Try it out executes API requests and can change application data.

## Database facts

The application database is `orangehrm` on MariaDB. The service is private and reached through SSH.
The schema reference describes 171 tables in 16 modules, 1,067 columns and 172 foreign keys in its supplied snapshot. Table prefixes include `hs_hr_` and `ohrm_`.

| Fact | Documented value |
| --- | --- |
| Skills | `ohrm_skill`, with `id`, `name` and `description` |
| Daily leave status, `ohrm_leave.status` | -1 rejected; 0 cancelled; 1 pending approval; 2 scheduled; 3 taken; 4 weekend; 5 holiday |
| Request status | `ohrm_leave_request` has no request-status column; status comes from its daily `ohrm_leave` rows |
| Account roles, `ohrm_user.user_role_id` | 1 Admin; 2 ESS |
| Supervisor relationship | `hs_hr_emp_reportto`; not a separate user-role ID |
| Reporting method | 1 Direct; 2 Indirect |
| Work-week day codes | 0 full day; 4 half day; 8 non-working |
| Soft deletion | Leave types, entitlements and user accounts retain rows with `deleted = 1` |
| Employee deletion | Employees are removed from `hs_hr_employee` |

Active records must account for applicable soft deletion. Leave requests are cancelled rather than deleted.

## Leave business rules

The following behavior is documented by the team; calendar, holidays, timezone, leave period and account relationships affect the applicable result.

1. Admin creates leave types. Duplicate leave-type names are refused with HTTP 422 and a `name` validation error.
2. Adding a second entitlement for the same type and period adds to the existing entitlement; for example, 10 + 2 becomes 12 days.
3. An employee sees only eligible leave types for which they have entitlement.
4. Full-day leave counts working days; under the default calendar, Friday-to-Monday is two days.
5. A morning or afternoon half day counts 0.5 days.
6. A weekend-only request is refused with HTTP 400, `Failed to Submit: No Working Days Selected`.
7. Overlap with an existing leave request is refused with HTTP 400, `Overlapping Leave Request Found`.
8. Requests exceeding the remaining balance are refused with HTTP 400, `Leave Balance Exceeded`; the same error is documented for an employee without entitlement.
9. Pending leave reduces available balance: entitlement minus pending, scheduled and taken leave.
10. A supervisor sees and approves/rejects requests for employees they supervise.
11. Employees cannot approve their own requests: HTTP 400, `Performed action not allowed`. An unauthorized non-supervisor acting on another employee's request receives HTTP 403.
12. Approval changes days to scheduled; rejection restores balance. A rejected request cannot subsequently be approved.
13. Employees can cancel their own pending or scheduled requests, restoring the affected balance.
14. Leave lists support date/status filters; the documented filter status values are -1 through 3.
15. Past dates are accepted and the request becomes pending in the documented case.
16. An end date before the start date is refused with HTTP 422; `fromDate` and `duration` are identified among the invalid parameters.
17. A leave type in use can be soft-deleted.
