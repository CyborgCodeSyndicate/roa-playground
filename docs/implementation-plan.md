# Implementation plan

1. Review the three example modules and the ROA source, tests and documentation on their `main` branches. Record applicable API, UI, DB and core framework behavior in the [coverage matrix](coverage.md).
2. Keep the tests and fixtures in the `roa-e2e-check` Maven module, with Java 17 language/API compatibility and JDK 27 execution. Use the December snapshot adapters with the examples' configuration and JUnit entry points. Keep ROA plugins unchanged.
3. Validate skill persistence through UI, REST and MariaDB. Exercise UI components against skills, employees, work shifts, locations, Leave, and Buzz. Restrict test changes to test-owned fixtures.
4. Run all 22 scenarios against the team deployment and its database through authorized SSH. Use `dev` locally and `staging` in GitHub; both currently target the same deployed application.
5. Delegate execution to the shared ROA workflow. Confirm full-suite, Chrome/Edge provider and Grid results, with at most four concurrent tests. Replace the libraries' three example jobs with one job that dispatches and awaits Playground using the version from a successful Deploy run.
6. Compare the executed scenarios with the three example modules and library references. Record unverified features and framework or environment dependencies.

These stages have been executed against the team deployment with both authorized SSH keys. The final local suite, GitHub suite, Chrome/Edge Grid checks and libraries' replacement E2E job pass; results and target-specific boundaries are recorded in the coverage matrix. The post-Deploy workflow change remains on the RC branch, with automatic activation awaiting its presence on the default branch.
