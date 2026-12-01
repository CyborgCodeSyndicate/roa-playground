# ROA Playground

The `roa-e2e-check` Maven module exercises Ring of Automation 1.0.0-rc-3 against OrangeHRM 5.9.1. It uses Java 27 and contains browser, REST, MariaDB, and combined scenarios. The root POM aggregates it and can host additional Maven modules.

- [Feature coverage matrix](docs/coverage.md)
- [Implementation and verification plan](docs/implementation-plan.md)
- [GitHub Actions runs](https://github.com/CyborgCodeSyndicate/roa-playground/actions/workflows/roa-validation.yml)

## Run the complete suite

Use JDK 27, Maven, Docker with Compose, and Chrome for Testing **148.0.7778.178** with its matching ChromeDriver. Point `ORANGEHRM_CHROME_BINARY` and `ORANGEHRM_CHROMEDRIVER_BINARY` at the executable files. Chrome 148 is required for the released ROA network interception adapter.

On Linux or macOS with Docker running:

```bash
bash environment/start.sh
set -a
source environment/.env.playground
set +a
export ORANGEHRM_BASE_URL="http://127.0.0.1:$PLAYGROUND_HTTP_PORT/web/index.php"
mvn -B -ntp -pl roa-e2e-check test -Pe2e
```

On Windows, run the startup script in WSL with Docker accessible. Import the execution settings in PowerShell, then run Maven in that shell:

```powershell
wsl --exec bash environment/start.sh
Get-Content environment/.env.playground | ForEach-Object {
    $name, $value = $_ -split '=', 2
    if ($name -match '^ORANGEHRM_(ADMIN_|DB_)') {
        [Environment]::SetEnvironmentVariable($name, $value)
    }
    if ($name -eq 'PLAYGROUND_HTTP_PORT') {
        $env:ORANGEHRM_BASE_URL = "http://127.0.0.1:$value/web/index.php"
    }
}
mvn -B -ntp -pl roa-e2e-check test -Pe2e
```

The installer generates isolated credentials in a Git-ignored file and binds HTTP and MariaDB to loopback. The test database account has data access without schema privileges. Each changing test registers its owned records for cleanup, and the suite leaves the seeded administrator intact.

## Run against the deployed application

For the team deployment in the environment guide, populate `ORANGEHRM_SITE_USER`, `ORANGEHRM_SITE_PASSWORD`, `ORANGEHRM_ADMIN_USER`, and `ORANGEHRM_ADMIN_PASSWORD` in the environment of the Maven process. Leave `ORANGEHRM_BASE_URL` unset to use the team deployment. Run the UI and API subset:

```bash
mvn -B -ntp -pl roa-e2e-check test -Pe2e -Dinclude.tags=shared
```

The deployment database is private. This project runs DB and UI/API/DB validation against the isolated 5.9.1 installation. The guide describes the SSH enrollment required to connect to the shared database.

## Distributed execution

GitHub Actions calls the same [reusable ROA workflow](https://github.com/CyborgCodeSyndicate/roa-github-workflows/blob/v1.0.0-rc-3/.github/workflows/roa-tests.yml) as the example projects. It discovers the module's tests with the ROA splitter, fans them out to GitHub runners with Selenium Grid, and merges the Allure results. The module's CI profile starts OrangeHRM and MariaDB on each runner. Network interception runs in a native Chrome session within its assigned shard because ROA requires a `ChromeDriver` instance.

The deployed job uses protected credentials from the `orangehrm-shared` GitHub environment. It runs the shared UI and API subset separately because the reusable workflow accepts Maven and reporting credentials only. The job scans its reports for credentials. The isolated suite uses disposable credentials and a verification job compares every executed test with its splitter assignment.

Local reports are under `roa-e2e-check/target/surefire-reports` and `roa-e2e-check/target/allure-results`. The shared workflow attaches the merged report to the GitHub run as `final-allure-report-roa-e2e-check`.
