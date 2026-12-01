# Delivery profile

ROA workflow policy: V1

This model-read profile guides authorized publication; it does not grant permission.
Setup preserves it. Resolve incomplete/contradictory policy before the affected action.

## Branches

- Base branch: UNRESOLVED (confirm the repository default/base before publication) (ai-config.yaml git.base overrides it).
- The branching policy (branch name, ticket, trunk-based, shared and protected
  branches) and the code host come from ai-config.yaml `git:`; scripts/repo-host.mjs
  status prints what is in effect. Rules the host enforces win; ask about a conflict.
- Protected (never pushed directly): the base and actual repository protections.

## Commits and PRs

- Publish only through separately invoked prepare-pr or explicitly authorized CI delivery.
- Use only the host commands repo-host status prints; otherwise hand off (push with approval, give the PR text).
- Confirm operation-specific authority and exact reviewed content before commit, push or PR changes.
- Format: follow repository conventions; otherwise a concise test(<area>): <summary>.
- Draft: only when requested or required by repository policy.
- Labels: none unless configured.
- Reviewers: none unless configured.
- Reuse the current valid final gate; do not rerun all tests for PR preparation.
- Disclose scenario coverage, changes, commands/counts, review, limitations and application failures.
- For a policy-permitted application, pre-existing or mixed-failure verdict,
  disclose all failed checks, their classification and the actual suite status.
  CI and branch protection still determine merge readiness.

## CI

- Required checks: actual repository requirements, associated with the pushed SHA.
- Wait limit: 60 minutes, bounded polling with user updates.
- Repair limit: three rounds, only authorized causal automation/build repairs.
- Repair edits and later delivery require their own scoped authority and current evidence.
- Revalidate/re-review affected changes; preserve product failures and report them.

## Never

- Publish without authority, merge, approve, enable auto-merge or delete remote branches.
- Force-push, rewrite pushed history, silently include unrelated changes or fabricate CI success.
