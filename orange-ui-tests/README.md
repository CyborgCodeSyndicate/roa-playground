# OrangeHRM UI Tests

End-to-end tests of OrangeHRM through its web UI, written with the open-source Ring of
Automation (ROA) framework (UI and database).

This module is a project of its own: open Claude Code or Codex **in this
folder**. Its AI configuration (the `roa` plugin from
[ccs-ai-central](https://github.com/CyborgCodeSyndicate/ccs-ai-central), set up
with the `ccs-base` setup skill) lives here, and its AI sessions are learned
from on their own: twice a month the repository's AI learning workflow
proposes improvements to the plugin and to this module's AI configuration,
as pull requests.

## Build and test

From this module:

```bash
mvn -q -B test-compile
mvn -B test -Pe2e,staging
```

The ROA libraries come from GitHub Packages: Maven needs a token for
`github-roa-libraries` in its `settings.xml`.

## OrangeHRM credentials and local runners

Read [APP-KNOWLEDGE.md](APP-KNOWLEDGE.md) before OrangeHRM work. Its credential table
defines the twelve canonical `ORANGEHRM_*` environment inputs. Set them through
your private local environment or CI secret store; never paste their values into
tracked files, command arguments, logs or reports.

`Data.testData()` exposes typed site, Admin, supervisor and employee credentials.
OWNER merges JVM properties, environment and the selected test-data resource.
The test-classpath `DatabaseCredentialsListener` runs automatically before JUnit
discovery in Maven and IntelliJ. It supplies absent `system.properties` defaults
and bridges the selected DB resource's canonical environment placeholders into
JVM properties for ROA. Explicit JVM properties win; direct DB property/resource
overrides do not require unused canonical inputs. Missing or blank required DB
inputs fail with names only. This runs for all JUnit selections in this module;
it does not create a database connection.

In IntelliJ, reload the Maven project and run with the module's test classpath and
JUnit launcher auto-registration enabled. Fully exit and restart IntelliJ after
changing Windows user environment variables; existing IDE processes do not inherit
them. The same applies to terminals and assistant processes. Non-JUnit Java entry
points need their own early binding.

Surefire's XML JVM-property dump is disabled because runtime properties contain
credentials. Keep it disabled. Do not log configuration objects, environment
contents, credentials, authentication headers or cookies. Direct IntelliJ runners
do not use Surefire's reporting settings; review any added reporter separately.

`CredentialConfigurationTest` uses isolated child JVMs with dummy credentials and
does not contact the UI or DB. Live staging execution additionally requires site
HTTP Basic login support and the authorized SSH tunnel described in application
knowledge. OXD input/button/select types and UI login still need implementation.

For CI, expose the canonical environment names in the step that actually starts
Maven, forwarding secrets through reusable workflows. Laptop variables are not
available on runners. DB tests require an authorized tunnel on each test worker.
Existing CI targets the sibling module and is unchanged by this module setup.

## AI configuration

| What | Where |
| --- | --- |
| Settings and instructions for each assistant | `.claude/`, `CLAUDE.md`, `.codex/`, `AGENTS.md` |
| The plugin's per-project settings | `ai-config.yaml` |
| What setup wrote, and what each developer still does | `AI-SETUP.md` |

Re-run setup after a plugin update: ask the assistant to run the `ccs-base`
`update` skill for `roa` here.
