<!-- BEGIN AI CONFIG: roa/resources -->
<!-- Managed by the AI CONFIG setup skill. Edits inside this block are overwritten. -->

# Configuration

- `system.properties` names the files the framework loads
  (`ui.config.file`, `api.config.file`, `db.config.file`,
  `framework.config.file`, `test.data.file`) and `project.packages`, the
  package the framework scans for the project's enums; keep it the base
  package.
- `config-<env>.properties` holds one environment's settings: `ui.base.url`,
  browser and wait settings and component default types for UI;
  `api.base.url` and logging for API; `db.default.*` for DB. Every
  environment file has the same keys.
- `test_data-<env>.properties` holds the environment's test data, read
  through the test-data interface.
- Maven profiles in `pom.xml` choose the files per environment
  (`-P<env>`, together with `e2e` when running tests: `-Pe2e,<env>`); a `-D`
  system property overrides any key.
- No secret in a committed file: CI passes real passwords, tokens and keys
  as system properties.

<!-- END AI CONFIG: roa/resources -->
