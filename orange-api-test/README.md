# OrangeHRM API Tests

End-to-end tests of OrangeHRM through its REST API, written with the open-source Ring of
Automation (ROA) framework (REST API and database).

This module is a project of its own: open Claude Code or Codex **in this
folder**. Its AI configuration (the `roa` plugin from
[ccs-ai-central](https://github.com/CyborgCodeSyndicate/ccs-ai-central), set up
with the `ccs-base` setup skill) lives here, and its AI sessions are learned
from on their own: twice a month the repository's AI learning workflow
proposes improvements to the plugin and to this module's AI configuration,
as pull requests.

## Build and test

```bash
mvn -q -B -f orange-api-test/pom.xml test-compile
mvn -B -f orange-api-test/pom.xml test -Pe2e,staging
```

Maven runs independent test methods concurrently in one Surefire fork with four
JUnit workers by default. Test classes run one at a time because the ROA DB
adapter closes the JVM-wide connection cache at the end of each class. Set
`-Djunit.parallel.workers=<count>` to change the worker count for a run.
Document the shared resource or ordering constraint when a test must run
serially.

The ROA libraries come from GitHub Packages: Maven needs a token for
`github-roa-libraries` in its `settings.xml`.

For SCRUM-1, supply `OHRM_SITE_USER`, `OHRM_SITE_PASSWORD`, `OHRM_ADMIN_PASSWORD`,
`MYSQL_USER` and `MYSQL_PASSWORD` through the process environment. The staging
database uses the local SSH forward documented in [APP-KNOWLEDGE.md](APP-KNOWLEDGE.md#database-access-for-agents-and-tests).
The suite creates a short-lived ESS employee, leave type and entitlement per test.
Admin signs in through ROA for setup and cleanup. The journey signs in as the
fixture employee in a separate session for employee operations.
For per-test cleanup evidence, use the scenario-tagged ROA log at `logs/log.log`
by default. Match the `[scenario=Class.method]` tag on each `Leave cleanup verified`
and `SCRUM-4 team cleanup verified` line to the test that owned the fixture.

## AI configuration

| What | Where |
| --- | --- |
| Settings and instructions for each assistant | `.claude/`, `CLAUDE.md`, `.codex/`, `AGENTS.md` |
| The plugin's per-project settings | `ai-config.yaml` |
| What setup wrote, and what each developer still does | `AI-SETUP.md` |

Re-run setup after a plugin update: ask the assistant to run the `ccs-base`
`update` skill for `roa` here.
