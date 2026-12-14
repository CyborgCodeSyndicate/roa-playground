# ROA Playground

`roa-e2e-check` is the Maven module for validating ROA against OrangeHRM 5.9.1. It uses Java 27 and contains UI, API, database, and combined scenarios. Add future modules to the root POM.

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

Run the deployed UI and API subset using the staging profile:

```text
mvn -pl roa-e2e-check -Pe2e,staging -Dinclude.tags=shared test
```

For a separate OrangeHRM 5.9.1 test instance, use the dev profile with an authorized test database account. Override the standard URL and database properties when its addresses differ from `config-dev.properties`:

```text
mvn -pl roa-e2e-check -Pe2e,dev -Dexclude.tags=interception test
```

The `interception` scenario uses the same ROA annotation and fluent service as the examples. ROA rc-3 requires local Chrome compatible with its CDP 148 binding for this scenario. It can be selected with `-Dinclude.tags=interception`. See the [coverage matrix](docs/coverage.md) for the verification status and limitations.

The team deployment's database is private. The team guide describes its authorized SSH access. Test changes are limited to each scenario's own fixtures.

## GitHub Actions

Choose `staging` or `dev` in **Run workflow**. The choice sets the Maven profile, which selects the matching `config-*.properties` and `test_data-*.properties` files. Staging uses the team deployment and the protected `orangehrm-shared` GitHub environment. The workflow defaults to the `shared` tag. Dev needs a separately configured, runner-reachable deployment and credentials in `orangehrm-dev`; the current dev defaults are for workstation use.

The [shared workflow branch](https://github.com/CyborgCodeSyndicate/roa-github-workflows/tree/orangehrm-test-secrets) owns test discovery, fan-out, Grid, and Allure reporting. Individual GitHub Secrets are the credential source. The caller passes names only:

```yaml
with:
  test_profiles: e2e,staging
  github_environment: orangehrm-shared
  mvn_secret_test_args: |
    username=ORANGEHRM_ADMIN_USER
    password=ORANGEHRM_ADMIN_PASSWORD
    site.username=ORANGEHRM_SITE_USER
    site.password=ORANGEHRM_SITE_PASSWORD
secrets: inherit
```

Each runner resolves these names from its selected environment or inherited repository/organization secrets and passes separate Maven `-D` arguments. A missing requested secret fails clearly. Rotate each existing secret individually. `mvn_extra_test_args` remains available for ordinary options and property overrides. Maven package credentials retain their separate `maven_user` / `maven_token` purpose.

The module uses the reporting-mask build `0.0.0-SNAPSHOT-0a04d20b-46752109753` from the [successful library Deploy](https://github.com/CyborgCodeSyndicate/roa-libraries/actions/runs/46752109753). This masks login bodies, cookies and authentication headers without consumer-side Spring configuration. When passing test secrets, the shared workflow also omits Allure environment metadata that can export configuration credentials. See [secret migration validation](docs/secrets-validation.md).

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
