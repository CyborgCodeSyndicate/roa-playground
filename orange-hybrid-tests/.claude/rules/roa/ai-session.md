---
description: "Every commit the assistant writes names its session, so the learning loop can find it."
---

<!-- Managed by the AI CONFIG setup skill. Regenerated in full on every run. -->

# AI session trailer

- Every commit you write ends its message with the line `AI-Session: <assistant>/<this session's id>`, beside the co-author line. The session start gives you the exact line; a commit without it is blocked.
- Never write another session's trailer, and never drop one from a commit you amend or rebase.
