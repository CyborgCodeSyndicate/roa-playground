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
OWNER uses MERGE in this order: `system:properties`, `system:env`, then
`classpath:${test.data.file}.properties`. Typed accessors are `siteUsername()` /
`sitePassword()`, `username()` / `password()`, `supervisorUsername()` /
`supervisorPassword()`, `employee1Username()` / `employee1Password()` and
`employee2Username()` / `employee2Password()`.

ROA's DB configuration uses the same precedence with
`classpath:${db.config.file}.properties` as its resource. The staging resource
maps `db.default.username` and `db.default.password` to `ORANGEHRM_DB_USER`
and `ORANGEHRM_DB_PASSWORD`. Explicit JVM properties for the canonical names
take precedence over environment values. Direct DB property overrides or values
in a selected DB resource can supply a credential without its environment input.
ROA resolves environment credentials through OWNER without copying them into
JVM properties.

In IntelliJ, use the UI module's test classpath and restart the IDE after
changing Windows user environment variables.

Surefire's XML JVM-property dump is disabled for passing tests. Caller-supplied
JVM secrets can still appear in failed-suite XML, so use the canonical environment
variables for live runs. Do not log configuration objects, environment
contents, credentials, authentication headers or cookies. Direct IntelliJ runners
do not use Surefire's reporting settings; review any added reporter separately.

Live staging execution requires site
HTTP Basic login support and the authorized SSH tunnel described in
[AI-SETUP.md](AI-SETUP.md#database-tunnel-and-client-configuration). OXD input, button and success-alert components and Admin UI login are
implemented for the Skills tests. Select controls remain a skeleton.

`SkillsTest` covers SCRUM-2's five scenarios using invocation-owned Skills fixtures,
UI mutation-response capture and DB assertions. Run it with
`mvn -B test -Pe2e,staging "-Dtest=SkillsTest"`. Cleanup is registered with `@Ripper`
and verifies that captured identities and registered owned markers have no remaining
rows. The empty-name case checks that the rejected submission produces no record
with its unique description and that its control skill retains its original ID,
name and description.

SkillScenario and Screens live with UI models. SkillRow.Fields
contains field mappings in a nested holder to avoid ROA row-field reflection,
while Tables owns registration and readiness. DataCleanerFunctions uses the DB
ring directly and reads registered mutation details and verified IDs from the
invocation's Quest storage under SkillStorageKey entries. Journey and craft inputs
remain in PRE_ARGUMENTS and ARGUMENTS.
DB result-path enums live in `db/extractors`, and DB assertion helpers live in
`db/assertions`.

Skills methods use JUnit CONCURRENT execution. For a bounded run, select one fork
and fixed parallelism/max-pool-size 5 with the existing JUnit configuration; this
leaves five slots of the shared approximate ten-test budget for other users.
Coordinate other runners separately; this process cannot enforce their limits.
Skills methods operate on independent records and need no observation lock.
Each invocation owns its browser profile, interception list and Quest storage.
The database and Spring beans can still be shared.

Basic authentication uses per-browser,
origin-restricted request-stage Fetch callbacks, avoiding response-pausing conflicts
with concurrent response capture. Global JUnit parallel settings are unchanged.

Selenium and CDP versions are inherited from the ROA parent; there is no module
BOM or legacy CDP dependency. Reload Maven in IntelliJ after parent changes.
Login uses the framework's `SensitiveData` / `insertSensitive` API for both fields,
and Allure masks sensitive configuration keys. No temporary logger configuration
or logger-suppression checks remain. The credential regression's `masking` case
verifies dummy input redaction, Allure metadata and the JVM report-property map in
an isolated process. A separate dummy-only intentional-failure probe also verified
failed XML/log/metadata without password values. These checks cover the canonical
environment path; review new reporters and explicit JVM-secret inputs separately.
Previously contaminated artifacts remain redacted and excluded from reusable evidence.

See [CI credential and connectivity setup](AI-SETUP.md#ci-credential-and-connectivity-setup)
for the current workflow and per-worker tunnel requirements.

## Implementation and test-data conventions

The module package is `io.cyborgcode.roa.usage`. UI and DB adapters and the MariaDB
driver are declared in the POM; `Rings` registers the available rings. API checks
observe browser-generated traffic through UI interception; no standalone API
adapter is declared. Read the current POM, resources and folder guides for the
implemented types rather than treating an application fact as an implemented capability.

OrangeHRM login uses site authentication scoped to the configured origin,
followed by the application form. Verify browser or Grid support before running
the suite. Keep authentication traffic out of attachments.

Preserve seed accounts and other users' records. Respect entity-specific
deletion behavior and dependencies, and never reset the shared environment.

Benchmarks belong on an isolated local deployment. Environment resets, migrations,
deployments and SSH-account administration remain owner-managed.

Application facts originate in the team's `AI-TESTING-GUIDE.md` and `TEAM-GUIDE.md`;
credential-bearing originals remain private. The sibling `roa-e2e-check` module
provides implementation references for routes, elements and authentication, not
proof of the deployed DOM.

## AI configuration

| What | Where |
| --- | --- |
| Settings and instructions for each assistant | `.claude/`, `CLAUDE.md`, `.codex/`, `AGENTS.md` |
| The plugin's per-project settings | `ai-config.yaml` |
| What setup wrote, and what each developer still does | `AI-SETUP.md` |

Re-run setup after a plugin update: ask the assistant to run the `ccs-base`
`update` skill for `roa` here.
