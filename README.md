# ROA Playground

`roa-e2e-check` is the Maven module for validating ROA against OrangeHRM 5.9.1. It runs on JDK 27, compiles with Java 17 syntax and APIs, and contains UI, API, database, and combined scenarios. Add future modules to the root POM.

- [ROA feature coverage](docs/coverage.md)
- [Implementation and verification plan](docs/implementation-plan.md)
- [GitHub Actions runs](https://github.com/CyborgCodeSyndicate/roa-playground/actions/workflows/roa-validation.yml)

## Run locally

Use JDK 27, Maven, Chrome, and an existing OrangeHRM instance. ROA creates the browser session and loads configuration. Test data uses the examples' `Data.testData()` / `DataProperties` pattern. Select the environment with a Maven profile and override individual properties with `-Dproperty=value`.

| Setting | Purpose |
| --- | --- |
| `ui.base.url`, `api.base.url` | OrangeHRM UI URL ending in `/web/index.php` and API URL ending in `/web/index.php/api/v2`. Defined in the selected ROA config file. |
| `username`, `password` | Application credentials. The test-data files also resolve `ORANGEHRM_ADMIN_USER` and `ORANGEHRM_ADMIN_PASSWORD` from the environment. |
| `site.username`, `site.password` | HTTP Basic credentials for the deployed reverse proxy. Staging also resolves `ORANGEHRM_SITE_USER` and `ORANGEHRM_SITE_PASSWORD`. |
| `db.default.username`, `db.default.password` | Standard ROA database credentials for an authorized test database. |
| `db.default.host`, `db.default.port`, `db.default.name` | Standard ROA connection properties. Dev defaults to `127.0.0.1`, `3307`, and `orangehrm`. |

Open the authorized database tunnel in a separate PowerShell terminal:

```powershell
ssh -i "$env:USERPROFILE\.ssh\orangehrm_db" -N -L 3307:127.0.0.1:3306 tunnel@78.18.4.18
```

Run all tests with the database credentials supplied through environment variables and Maven properties:

```powershell
mvn -pl roa-e2e-check -Pe2e,dev "-Ddb.default.username=$env:ORANGEHRM_DB_USER" "-Ddb.default.password=$env:ORANGEHRM_DB_PASSWORD" test
```

The `dev` and `staging` profiles currently address the same team deployment. They select their respective configuration and test-data files. Application and HTTP Basic credentials come from the environment variables listed above. No credentials are committed.

The UI and API subset can also run without database access:

```text
mvn -pl roa-e2e-check -Pe2e,staging -Dinclude.tags=shared test
```

The `interception` scenario uses the ROA annotation and fluent service from the examples. The current snapshot uses Selenium 4.54 and CDP 158. Interception requires a local Chrome session and can be selected with `-Dinclude.tags=interception`. See the [coverage matrix](docs/coverage.md) for results and boundaries.

The team deployment's database is private. The team guide describes its authorized SSH access. Test changes are limited to each scenario's own fixtures.

`reporting.sensitive.keys=username` extends ROA's built-in credential masking in both environment configurations. Consumers can add comma-separated literal name fragments, such as `nationalId,x-api-key`, without changing ROA. Matching ignores case and applies to UI element names/locators, API diagnostics, and framework field/config reports. Normal input values remain visible; a one-off value can be marked with `insertSensitive(element, SensitiveData.of(value))`.

## GitHub Actions

Choose `staging` or `dev` in **Run workflow**. The choice sets the Maven profile, which selects the matching `config-*.properties` and `test_data-*.properties` files. Both currently use the protected `orangehrm-shared` GitHub environment. The default run includes all 22 tests, opens the database tunnel, and allows at most four concurrent tests: two workers with two JUnit threads each. Runs are serialized to preserve that limit across workflow invocations.

The [shared workflow branch](https://github.com/CyborgCodeSyndicate/roa-github-workflows/tree/rc/december-2026) owns discovery, fan-out, Grid, and Allure reporting. Playground's `.github/actions/roa-project-setup` action owns SSH forwarding and optional snapshot-parent selection, through the shared workflow's optional project setup hook. `mvn_secret_test_args` maps Maven properties to existing individual GitHub Secrets. Values are resolved in the worker and passed as separate `-D` arguments. Maven package credentials retain their existing inputs.

The protected environment holds the four application/proxy secrets, `ORANGEHRM_DB_HOST`, `ORANGEHRM_DB_PORT`, `ORANGEHRM_DB_NAME`, `ORANGEHRM_DB_USER`, `ORANGEHRM_DB_PASSWORD`, and `ORANGEHRM_DB_SSH_KEY`. The repository variable `ORANGEHRM_DB_SSH_KNOWN_HOSTS` pins the server host key. Each worker loads its private key into a temporary SSH agent and closes the tunnel after execution.

The `browserType` choice selects ROA's `CHROME` or `EDGE` provider through `-Dbrowser.type`. For the explicit Grid subset, select `useGrid=true`, `tagsInclude=shared`, `tagsExclude=interception`, and `useDbTunnel=false`; the node image follows the browser choice. Default full runs use local Chrome on each runner because ROA interception requires `ChromeDriver`.

Local Surefire and Allure results are under `roa-e2e-check/target`. The shared workflow attaches its merged report as `final-allure-report-roa-e2e-check`.

## ROA AI setup

The AI configuration is per module, not at the root. Three modules are projects
of their own, each with the `roa` plugin from `CyborgCodeSyndicate/ccs-ai-central`
set up for Claude Code and Codex by the `ccs-base` setup skill:

| Module | Tests |
| --- | --- |
| [`orange-ui-tests`](orange-ui-tests/README.md) | OrangeHRM through its web UI |
| [`orange-hybrid-tests`](orange-hybrid-tests/README.md) | OrangeHRM through its web UI and its REST API |
| [`orange-api-test`](orange-api-test/README.md) | OrangeHRM through its REST API |

Open Claude Code or Codex in the module's folder, and follow that module's
`AI-SETUP.md` once per machine. `roa-e2e-check` has no AI configuration.

### Learning from AI sessions

Every commit an assistant writes in a module names its session in an
`AI-Session` trailer, and the session's log is published to the private
`CyborgCodeSyndicate/ai-oracle`, under the module's name. On the 1st and the
15th of every month, and on demand (Actions → AI learning → Run workflow), the
[AI learning workflow](.github/workflows/ai-learning.yml) reads the sessions
behind the commits merged into `main` since its last run and opens up to two
pull requests, labelled `ai-learning`: one in `ccs-ai-central` with what the
`roa` plugin should say, and one here with what each module's own AI
configuration should say. Nothing changes without review. The tag
`ai-learning/last` marks the last commit learned from.
