---
description: "Git guardrails that hold in every session, in every repository."
---

<!-- Managed by the AI CONFIG setup skill. Regenerated in full on every run. -->

# Git

- Never commit, push or merge on a protected branch, never force-push, never merge or approve a pull request, never delete a branch. Those stay with humans.
- Never rewrite history that has been pushed.
- Work on a task branch. An unprotected base may be used with `git.workOnBase`, and an unprotected shared branch with `git.sharedBranches`. Protection from the repository profile and `git.protectedBranches` applies together. Never start a task on a branch whose open pull request is other work.
- Talk to the code host only with the commands the package's `scripts/repo-host.mjs status` prints for it. Without them (unknown host, tool missing or signed out), hand off: push the branch with the user's approval and give them the pull request text to open.
- Before committing, review the staged diff: only what the task changed, no unrelated files, no secrets, no local settings.
