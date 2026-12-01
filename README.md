# ROA Playground

`roa-e2e-check` is the Maven module for validating ROA against OrangeHRM 5.9.1. It uses Java 27 and contains UI, API, database, and combined scenarios. Add future modules to the root POM.

- [ROA feature coverage](docs/coverage.md)
- [Implementation and verification plan](docs/implementation-plan.md)
- [GitHub Actions runs](https://github.com/CyborgCodeSyndicate/roa-playground/actions/workflows/roa-validation.yml)

## Run locally

Use JDK 27, Maven, Chrome, and an existing OrangeHRM instance. ROA creates the browser session. The Java test-data classes accept the following settings as Maven `-D` properties or environment variables, with Maven properties taking precedence.

| Setting | Purpose |
| --- | --- |
| `ORANGEHRM_BASE_URL` | OrangeHRM URL ending in `/web/index.php`. Defaults to the team deployment. |
| `ORANGEHRM_ADMIN_USER`, `ORANGEHRM_ADMIN_PASSWORD` | OrangeHRM application credentials. |
| `ORANGEHRM_SITE_USER`, `ORANGEHRM_SITE_PASSWORD` | HTTP Basic credentials from the team guide. Required for the team deployment. |
| `ORANGEHRM_DB_USER`, `ORANGEHRM_DB_PASSWORD` | Test database account for an authorized OrangeHRM database. |
| `ORANGEHRM_DB_HOST`, `ORANGEHRM_DB_PORT`, `ORANGEHRM_DB_NAME` | Database connection settings. Defaults are `127.0.0.1`, `3307`, and `orangehrm`. |

Run the deployed UI and API subset using the staging profile:

```text
mvn -pl roa-e2e-check -Pe2e,staging -Dinclude.tags=shared test
```

For a separate OrangeHRM 5.9.1 test instance, set `ORANGEHRM_BASE_URL` and use the dev profile with an authorized test database account:

```text
mvn -pl roa-e2e-check -Pe2e,dev -Dexclude.tags=interception test
```

The `interception` scenario uses the same ROA annotation and fluent service as the examples. ROA rc-3 requires local Chrome compatible with its CDP 148 binding for this scenario. It can be selected with `-Dinclude.tags=interception`. See the [coverage matrix](docs/coverage.md) for the verification status and limitations.

The team deployment's database is private. The team guide describes its authorized SSH access. Test changes are limited to each scenario's own fixtures.

## GitHub Actions

Choose `staging` or `dev` in **Run workflow**. The choice sets the Maven profile, which selects the matching `config-*.properties` and `test_data-*.properties` files. Staging uses the team deployment and the protected `orangehrm-shared` GitHub environment. Dev requires a separate runner-reachable deployment and a `ROA_TEST_PROPERTIES` secret in `orangehrm-dev` with its URL and credentials. The workflow defaults to the `shared` tag.

The [shared workflow branch](https://github.com/CyborgCodeSyndicate/roa-github-workflows/tree/orangehrm-test-secrets) owns test discovery, fan-out, Grid, and Allure reporting. It reads the selected GitHub Secret as a JSON object and passes each entry as a separate Maven property. Maven package credentials use their existing inputs.

Local Surefire and Allure results are under `roa-e2e-check/target`. The shared workflow attaches its merged report as `final-allure-report-roa-e2e-check`.
