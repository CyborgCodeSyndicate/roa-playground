# OrangeHRM Hybrid Tests

End-to-end tests of OrangeHRM that combine its web UI and its REST API, written with the open-source Ring of
Automation (ROA) framework (UI, REST API and database).

This module is a project of its own: open Claude Code or Codex **in this
folder**. Its AI configuration (the `roa` plugin from
[ccs-ai-central](https://github.com/CyborgCodeSyndicate/ccs-ai-central), set up
with the `ccs-base` setup skill) lives here, and its AI sessions are learned
from on their own: twice a month the repository's AI learning workflow
proposes improvements to the plugin and to this module's AI configuration,
as pull requests.

## Build and test

```bash
mvn -q -B -f orange-hybrid-tests/pom.xml test-compile
mvn -B -f orange-hybrid-tests/pom.xml test -Pstaging
```

The ROA libraries come from GitHub Packages: Maven needs a token for
`github-roa-libraries` in its `settings.xml`.

## Environment

`config-staging.properties` and `test_data-staging.properties` hold no secrets; they resolve these environment
variables. Restart the IDE or terminal after setting them. A `-D` property overrides any key.

| Variables | Property keys |
| --- | --- |
| `ORANGEHRM_SITE_USER`, `ORANGEHRM_SITE_PASSWORD` | `site.username`, `site.password` (HTTP Basic gate) |
| `ORANGEHRM_ADMIN_USER`, `ORANGEHRM_ADMIN_PASSWORD` | `admin.username`, `admin.password` |
| `ORANGEHRM_SUPERVISOR_USER`, `ORANGEHRM_SUPERVISOR_PASSWORD` | `supervisor.username`, `supervisor.password` |
| `ORANGEHRM_EMP1_USER`, `ORANGEHRM_EMP1_PASSWORD` | `employee1.username`, `employee1.password` |
| `ORANGEHRM_EMP2_USER`, `ORANGEHRM_EMP2_PASSWORD` | `employee2.username`, `employee2.password` |
| `ORANGEHRM_DB_USER`, `ORANGEHRM_DB_PASSWORD` | `db.default.username`, `db.default.password` |

Database checks need the team's SSH tunnel open on `127.0.0.1:3307`.

## AI configuration

| What | Where |
| --- | --- |
| Settings and instructions for each assistant | `.claude/`, `CLAUDE.md`, `.codex/`, `AGENTS.md` |
| The plugin's per-project settings | `ai-config.yaml` |
| What setup wrote, and what each developer still does | `AI-SETUP.md` |

Re-run setup after a plugin update: ask the assistant to run the `ccs-base`
`update` skill for `roa` here.
