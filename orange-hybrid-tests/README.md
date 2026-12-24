# OrangeHRM Hybrid Tests

End-to-end tests of OrangeHRM that combine its web UI and its REST API, written with the open-source Ring of
Automation (ROA) framework (UI, REST API and database).

This module is a project of its own: open Claude Code or Codex **in this
folder**. Its AI configuration (the `roa` plugin from
[ccs-ai-central](https://github.com/CyborgCodeSyndicate/ccs-ai-central), set up
with the `ccs-base` setup skill) lives here, and its AI sessions are learned
from on their own: twice a month the repository's AI learning workflow
proposes improvements to the plugin and to this module's AI configuration,
as pull requests.

## What the tests cover

OrangeHRM 5.9.1 on the team's staging deployment. 13 tests, all tagged
`Regression`, 6 of them also `Smoke`:

| Class | What it checks | ROA features it shows |
| --- | --- | --- |
| `ui/LoginUiTests` | A mistyped password is refused; after logout the app asks for a login again | Input, button, alert, link, insertion model, `@Journey` without data, `@AuthenticateViaUi` |
| `ui/EmployeeUiTests` | A new employee opens on their profile | Custom ring, insertion model, `@Craft`, `@Ripper` |
| `ui/JobTitleUiTests` | A new job title is listed with its description | Table row model and table assertion, cached UI login |
| `ui/JobDetailsUiTests` | Assigning a job offers every job category the company defined | Select, link with an after-hook, UI `@Journey`, `@DbHook` |
| `api/EmployeeApiTests` | Adding employees, a missing first name, an Employee Id already in use, a search by Employee Id | `@AuthenticateViaApi`, request DTOs, status, header and body assertions, `Late` craft, `@StaticTestData` |
| `api/JobTitleApiTests` | A deleted job title is no longer listed | API `@Journey`, stored responses, `request` + `validate` lambda with an `AssertionMessages` message |
| `db/EmployeeDbTests` | A new employee is kept in the employee records | API and database ring in one quest |
| `db/JobTitleDbTests` | A deleted job title stays on record, marked as deleted | API `@Journey` with a database check, boolean column assertion |
| `e2e/HiringE2ETests` | A new hire added in the UI can be found and is kept in the records | UI, API with the browser session, and database in one quest |

The UI ring offers five component families (input, button, select, link,
alert) plus ROA's default table. One custom ring, `RING_OF_EMPLOYEES`
(`common/service/EmployeeService`), holds the only flow several tests share:
adding an employee. A step only one test needs stays in that test.

## Build and test

```bash
mvn -q -B -f orange-hybrid-tests/pom.xml test-compile
mvn -B -f orange-hybrid-tests/pom.xml test -Pe2e,staging -Dheadless=true
```

The `e2e` profile is required. Credentials are never committed:

| Setting | Source |
| --- | --- |
| Application login (`username`, `password`) | Environment variables `ORANGEHRM_ADMIN_USER`, `ORANGEHRM_ADMIN_PASSWORD` |
| HTTP Basic login of the deployment (`site.username`, `site.password`) | Environment variables `ORANGEHRM_SITE_USER`, `ORANGEHRM_SITE_PASSWORD` |
| Database password | `-Ddb.default.password=...` |

The database is reached through an SSH tunnel on `127.0.0.1:3307`. Without
the tunnel or the password, the classes marked `@RequiresDatabase` are
skipped. Select tests by tag with `-Dinclude.tags=Smoke`.

The ROA libraries come from GitHub Packages: Maven needs a token for
`github-roa-libraries` in its `settings.xml`.

## AI configuration

| What | Where |
| --- | --- |
| Settings and instructions for each assistant | `.claude/`, `CLAUDE.md`, `.codex/`, `AGENTS.md` |
| The plugin's per-project settings | `ai-config.yaml` |
| What setup wrote, and what each developer still does | `AI-SETUP.md` |

Re-run setup after a plugin update: ask the assistant to run the `ccs-base`
`update` skill for `roa` here.
