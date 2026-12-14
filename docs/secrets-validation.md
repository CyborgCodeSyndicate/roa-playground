# Individual Maven test secrets

## Verified design

Compared shared workflow `main` (`30b7eba`) with `orangehrm-test-secrets` (`11067da`) before editing. Main accepts extra Maven arguments and three declared infrastructure secrets. It cannot resolve an arbitrary list of test secrets or select a GitHub environment. The replacement retains environment selection, Compose v2 and Grid connectivity changes.

GitHub disallows the `secrets` context in a reusable workflow caller's `with`. It permits inherited secrets and dynamic indexing in the called workflow's steps. Its environment protections apply to that job, and the selected environment's secrets take precedence. An actual [GitHub probe](https://github.com/CyborgCodeSyndicate/roa-playground/actions/runs/49375631222) verified dynamic lookup, inherited Maven credentials and the four existing OrangeHRM environment credentials. A [second probe](https://github.com/CyborgCodeSyndicate/roa-playground/actions/runs/49376019674) verified internal context serialization without emitting credential values.

The new `mvn_secret_test_args` accepts only `property=SECRET_NAME` lines. No combined credential secret is needed. The called step reads GitHub's context in memory, checks requested names, preserves each value as one quoted argument and unsets the context before launching Maven. It never evaluates secret values as shell code or includes resolved values in outputs or files. Ordinary `mvn_extra_test_args` retains quoted option support and is parsed without shell execution.

Surefire promotes Maven user properties into the test JVM. ROA's `PropertiesUtil.addSystemProperties()` preserves existing properties when running under Surefire. OWNER configuration lists `system:properties` first. Together these allow the mapped `-Dusername`, `-Dpassword`, `-Dsite.username` and `-Dsite.password` values to override file defaults without framework changes. Outside Surefire, `addSystemProperties()` overwrites values with `system.properties`; this workflow uses Surefire.

Sources: [GitHub context availability](https://docs.github.com/en/actions/reference/workflows-and-actions/contexts#context-availability), [reusable workflows](https://docs.github.com/en/actions/how-tos/reuse-automations/reuse-workflows), [Maven property precedence](https://maven.apache.org/surefire/maven-surefire-plugin/examples/system-properties.html), and ROA `test-framework/.../PropertiesUtil.java`, `roa-parent/pom.xml`, and the consumer `DataProperties.java`.

## Migration scope

Scanned default-branch workflows in all 19 accessible CyborgCodeSyndicate repositories. Only `roa-playground/.github/workflows/roa-validation.yml` consumes the removed mechanism. The shared workflow definition and README are updated on its existing branch, which remains unmerged.

`orangehrm-shared` contains all four individual OrangeHRM secrets and the obsolete combined secret. The repository has separate Maven package credentials. No `orangehrm-dev` GitHub environment currently exists. Its default localhost application and database addresses are not reachable from hosted runners. Dev validation therefore requires a separately configured target and secrets. No credentials or URLs have been invented or copied into another environment.

## Execution

Validation results and secret removal will be recorded here after the actual runs and artifact inspection finish. Reports are not published to Pages during migration validation.
