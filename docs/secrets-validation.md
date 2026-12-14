# Individual Maven test secrets

## Verified design

Compared shared workflow `main` (`30b7eba`) with `orangehrm-test-secrets` (`11067da`) before editing. Main accepts extra Maven arguments and three declared infrastructure secrets. It cannot resolve an arbitrary list of test secrets or select a GitHub environment. The replacement retains environment selection, Compose v2 and Grid connectivity changes.

GitHub disallows the `secrets` context in a reusable workflow caller's `with`. It permits inherited secrets and dynamic indexing in the called workflow's steps. Its environment protections apply to that job, and the selected environment's secrets take precedence. An actual [GitHub probe](https://github.com/CyborgCodeSyndicate/roa-playground/actions/runs/49375631222) verified dynamic lookup, inherited Maven credentials and the four existing OrangeHRM environment credentials. A [second probe](https://github.com/CyborgCodeSyndicate/roa-playground/actions/runs/49376019674) verified internal context serialization without emitting credential values.

The new `mvn_secret_test_args` accepts only `property=SECRET_NAME` lines. No combined credential secret is needed. The called step reads GitHub's context in memory, checks requested names, preserves each value as one quoted argument and unsets the context before launching Maven. It never evaluates secret values as shell code or includes resolved values in workflow outputs or transport files. Ordinary `mvn_extra_test_args` retains quoted option support and is parsed without shell execution.

Surefire promotes Maven user properties into the test JVM. ROA's `PropertiesUtil.addSystemProperties()` preserves existing properties when running under Surefire. OWNER configuration lists `system:properties` first. Together these allow the mapped `-Dusername`, `-Dpassword`, `-Dsite.username` and `-Dsite.password` values to override file defaults without framework changes. Outside Surefire, `addSystemProperties()` overwrites values with `system.properties`; this workflow uses Surefire.

Sources: [GitHub context availability](https://docs.github.com/en/actions/reference/workflows-and-actions/contexts#context-availability), [reusable workflows](https://docs.github.com/en/actions/how-tos/reuse-automations/reuse-workflows), [Maven property precedence](https://maven.apache.org/surefire/maven-surefire-plugin/examples/system-properties.html), and ROA `test-framework/.../PropertiesUtil.java`, `roa-parent/pom.xml`, and the consumer `DataProperties.java`.

## Migration scope

Scanned default-branch workflows in all 19 accessible CyborgCodeSyndicate repositories. Only `roa-playground/.github/workflows/roa-validation.yml` consumes the removed mechanism. The shared workflow definition and README are updated on its existing branch, which remains unmerged.

`orangehrm-shared` retains all four individual OrangeHRM secrets. After a successful hardened application run and artifact audit, its obsolete `ROA_TEST_PROPERTIES` secret was removed. The synthetic repository secret `ROA_MVN_ARGS_PROBE`, created only for transport verification, was also removed. The repository's separate Maven package credentials were preserved. No `orangehrm-dev` GitHub environment currently exists. Its default localhost application and database addresses are not reachable from hosted runners. Dev application validation therefore requires a separately configured target and secrets. No credentials or URLs have been invented or copied into another environment.

## Execution

| Check | Actual result |
| --- | --- |
| Shared workflow argument regression | [Passed on the final shared branch revision](https://github.com/CyborgCodeSyndicate/roa-github-workflows/actions/runs/49381816265): exact argument boundaries, spaces, both quote types, backslashes, dollar signs, shell-like text, embedded/trailing newlines, missing names, duplicate properties and omitted mappings. |
| Maven/Surefire/ROA configuration precedence | Two local Java probe tests passed. They called `addSystemProperties()` under Surefire and verified `Data.testData()` retained the Maven override. |
| Actual reusable workflow with no test-secret mapping | [Two tests passed](https://github.com/CyborgCodeSyndicate/roa-playground/actions/runs/49378371494), using the dev configuration selector without contacting a dev application. |
| Actual reusable workflow with an individual repository secret containing special characters | [Two tests passed](https://github.com/CyborgCodeSyndicate/roa-playground/actions/runs/49379015370), including exact quotes, shell-like text and trailing newlines. The GitHub CLI trims trailing CR/LF when reading secret values from stdin; the synthetic probe was set through its body argument to test the exact stored value. |
| Requested missing secret | [Failed as intended before Maven test execution](https://github.com/CyborgCodeSyndicate/roa-playground/actions/runs/49378379425), identifying the missing name and property without exposing a value. |

The first application run exposed an existing after-hook login problem. The hook now explicitly uses ROA's authentication cache when checking the already-authenticated service after the class. This does not weaken an assertion or add a transport/client.

The workstation's Chrome 148 run passed seven API scenarios and one UI scenario but failed the unsaved skill-form scenario, with sidebar visibility and validation-element timing failures across attempts. Exploratory UI changes did not establish a stable local result and were reverted. The GitHub Grid run passed both UI scenarios. The local full subset is therefore not reported as passing; the successful local validation is the two-test Maven/ROA property probe.

Artifact inspection caught credentials exported by ROA's generic Allure environment metadata. Eight intermediate Allure artifacts from two application validation runs were deleted. When mappings are supplied, the shared workflow now removes only generated `environment.properties` and `environment.xml` before uploading results. Actual test results and request/response attachments remain. Callers without mappings retain their metadata. GitHub masks logs, but does not mask artifact contents; request/response reporting therefore uses the previously deployed masking build. No new library implementation changes were needed for this migration.

The intermediate application reports were not published to Pages. Credentials present in those removed artifacts should be rotated, since deleting an artifact cannot revoke a previously downloaded copy. The independent audit checks every matrix job log, raw Allure results, attachments and generated report for raw passwords, encoded password forms, Basic authentication values and unmasked authentication headers. It reports only file identifiers and counts, never matching content.

The [hardened application run](https://github.com/CyborgCodeSyndicate/roa-playground/actions/runs/49380059864) passed nine distinct UI/API tests across three runners. Its [independent artifact audit](https://github.com/CyborgCodeSyndicate/roa-playground/actions/runs/49380790552) passed after inspecting 1,304 files, including nine test results and 631 attachments. The individual credentials were confirmed present before removal of the combined secret.

The [final application run](https://github.com/CyborgCodeSyndicate/roa-playground/actions/runs/49381822424) passed after the combined secret and temporary Java probes were removed. It executed all nine selected UI/API tests across three runners, merged Allure results and published the report. GitHub records its reusable workflow revision as `1f2b46476803d836830e7487d9f2d95a44200b34`. The subsequent [Pages deployment](https://github.com/CyborgCodeSyndicate/roa-playground/actions/runs/49382422925) and [final credential audit](https://github.com/CyborgCodeSyndicate/roa-playground/actions/runs/49382561129) also passed. The audit reported nine distinct passed tests and no raw passwords, encoded password forms, Basic credentials or unmasked authentication headers in the inspected logs and artifacts.

Temporary caller probe/audit workflows were removed after verification. The shared repository retains its generic argument regression workflow. `roa-github-workflows/main` was not changed or merged. The consumer's source changes are limited to its workflow mapping, the existing reporting-mask dependency and the API hook's cache setting, plus documentation.

Organization-secret inheritance follows the documented GitHub mechanism, but an organization-scoped secret was not separately exercised. Live validation used inherited repository secrets and the selected environment's credentials. A separately deployed dev application and a fully passing workstation UI run remain unverified.
