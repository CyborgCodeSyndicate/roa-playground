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

```bash
mvn -q -B -f orange-ui-tests/pom.xml test-compile
mvn -B -f orange-ui-tests/pom.xml test -Pstaging
```

The ROA libraries come from GitHub Packages: Maven needs a token for
`github-roa-libraries` in its `settings.xml`.

Without that token or without the shared test server, for example in a Claude
cloud session, `orange-ui-tests/local-app/start.sh` builds the libraries from
their public source and starts OrangeHRM and a browser with Docker. Run the
tests against it with `-Pe2e,dev`.

## AI configuration

| What | Where |
| --- | --- |
| Settings and instructions for each assistant | `.claude/`, `CLAUDE.md`, `.codex/`, `AGENTS.md` |
| The plugin's per-project settings | `ai-config.yaml` |
| What setup wrote, and what each developer still does | `AI-SETUP.md` |

Re-run setup after a plugin update: ask the assistant to run the `ccs-base`
`update` skill for `roa` here.
