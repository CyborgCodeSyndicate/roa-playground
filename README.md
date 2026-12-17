# ROA Playground

`roa-e2e-check` is the Maven module for validating ROA against OrangeHRM 5.9.1. It compiles for Java 17 and contains UI, API, database, and combined scenarios. The GitHub workflow runs it on Java 27. Add future modules to the root POM.

- [ROA feature coverage](docs/coverage.md)
- [Implementation and verification plan](docs/implementation-plan.md)
- [GitHub Actions runs](https://github.com/CyborgCodeSyndicate/roa-playground/actions/workflows/roa-validation.yml)

## Run locally

Use JDK 17 (17.0.11 or later) up to 27, Maven, Chrome, and an existing OrangeHRM instance. ROA creates the browser session and loads configuration. Test data uses the examples' `Data.testData()` / `DataProperties` pattern. Select the environment with a Maven profile and override individual properties with `-Dproperty=value`.

| Setting | Purpose |
| --- | --- |
| `ui.base.url`, `api.base.url` | OrangeHRM UI URL ending in `/web/index.php` and API URL ending in `/web/index.php/api/v2`. Defined in the selected ROA config file. |
| `username`, `password` | Application credentials. The test-data files also resolve `ORANGEHRM_ADMIN_USER` and `ORANGEHRM_ADMIN_PASSWORD` from the environment. |
| `site.username`, `site.password` | HTTP Basic credentials for the deployed reverse proxy. Staging also resolves `ORANGEHRM_SITE_USER` and `ORANGEHRM_SITE_PASSWORD`. |
| `db.default.username`, `db.default.password` | Standard ROA database credentials for an authorized test database. |
| `db.default.host`, `db.default.port`, `db.default.name` | Standard ROA connection properties. Dev defaults to `127.0.0.1`, `3307`, and `orangehrm`. |

Select the tests by tag with `-Dinclude.tags` and `-Dexclude.tags`. Tag names are case-sensitive.

| Tag | Tests | Purpose |
| --- | --- | --- |
| `Regression` | 75 | The whole suite |
| `shared` | 24 | A smaller set that covers most ROA features; the workflow's default |
| `Smoke` | 10 | The quickest check of the main features, part of `shared` |
| `interception` | 2 | Tests that record browser requests; they need a local Chrome |

For example, run the `shared` tests against the team deployment without opening browser windows:

```text
mvn -pl roa-e2e-check -Pe2e,staging -Dheadless=true -Dinclude.tags=shared test
```

Database tests are skipped when the database password is missing or the database is unreachable.

For a separate OrangeHRM 5.9.1 test instance, use the dev profile with an authorized test database account. Override the standard URL and database properties when its addresses differ from `config-dev.properties`:

```text
mvn -pl roa-e2e-check -Pe2e,dev -Dexclude.tags=interception test
```

The `interception` tests need a local Chrome, because ROA records requests only with a local `ChromeDriver`, not through Selenium Grid. See the [coverage matrix](docs/coverage.md) for the verification status and limitations.

The team deployment's database is private. The team guide describes its authorized SSH access. Test changes are limited to each scenario's own fixtures.

## GitHub Actions

Choose `staging` or `dev` in **Run workflow**. The choice sets the Maven profile, which selects the matching `config-*.properties` and `test_data-*.properties` files. The workflow runs the `shared` tag by default; leave the tag empty to run every test.

The [shared workflow](https://github.com/CyborgCodeSyndicate/roa-github-workflows/tree/rc/december-2026), `roa-tests.yml` on its `rc/december-2026` branch, owns test discovery, fan-out, the optional Selenium Grid, and Allure reporting. Both profiles run in the protected `orangehrm-shared` GitHub environment, which accepts only the branches it allows. The workflow's `mvn_secret_test_args` maps each `ORANGEHRM_*` secret of that environment to a ROA property, such as `password` or `db.default.password`. Maven package credentials use their existing inputs.

The project's own action, `.github/actions/roa-project-setup`, runs inside each job of the shared workflow. It switches the ROA parent to the snapshot given in **Run workflow**, if any, and opens and closes the SSH tunnel to the team database, so database tests can run on GitHub too. The tunnel uses the `ORANGEHRM_DB_SSH_KEY` secret and the `ORANGEHRM_DB_SSH_KNOWN_HOSTS` variable; turn **Open the required SSH tunnel** off only for tests without database access.

Tests run in a local Chrome on each runner by default. With **Use Selenium Grid**, also exclude the `interception` tag. Each job takes up to 4 test methods and runs them on 2 JUnit threads, and at most 2 jobs run at the same time. The merged report is published to GitHub Pages, at `https://cyborgcodesyndicate.github.io/roa-playground/<run number>/roa-e2e-check/`. Reports from runs on GitHub were checked for credentials before publishing was turned on: they show the app's usernames, but no passwords, tokens or database access details.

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
