# ROA playground

Each module is a project of its own. Read the `AGENTS.md` of the module you work in
(`orange-ui-tests`, `orange-api-test`, `orange-hybrid-tests`) before you change it, and
follow it from that module's folder.

## In a Claude cloud session

Cloud sessions start in this folder, not in a module, so they don't load the module's
plugins. For work on UI tests:

1. Run `orange-ui-tests/local-app/start.sh`. It needs no token: it builds the ROA
   libraries and starts OrangeHRM and a browser on this machine. Test with `-Pe2e,dev`.
2. The module's skills (`automate-tests`, `prepare-pr` and the others) come from the `roa`
   plugin. If they are not in your list of skills, add the repository
   `CyborgCodeSyndicate/ccs-ai-central` to the session, clone it next to this one, and read
   `dist/claude/plugins/roa/skills/<name>/SKILL.md` there. That folder is the installed
   package the skill talks about. If you can't add it, say so; don't make up its steps.

This repository is public and the plugin is not: never copy its files into this one.
