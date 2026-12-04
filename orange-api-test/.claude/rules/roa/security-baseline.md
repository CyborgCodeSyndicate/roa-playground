---
description: "Security baseline for every change in every repository - secrets, personal data, input, privileges, security controls and shared environments."
---

<!-- Managed by the AI CONFIG setup skill. Regenerated in full on every run. -->

# Security baseline

- Never put a secret (password, token, API key, private key, connection string with credentials) in code, configuration, tests, logs, commits, pull-request text or working notes. Secrets come from the repository's secret store or the developer's local, git-ignored settings.
- Never read or print a local secret file unless the user asks for that one file.
- Never log or expose personal or customer data: log identifiers, never names, emails, message content or payloads.
- Never use production data, real customer data or production credentials in tests, fixtures or examples. Accounts for a test environment come from the repository's test configuration, never from a literal in code.
- Treat all external input as untrusted: validate it at the boundary, and never build a query, command, path or URL by concatenating it.
- Least privilege: never widen a permission, scope, role, network rule or access check just to make something work.
- Never disable or bypass a security control (authentication, authorization, signature or certificate checks, a scanner, a guard hook) to get unblocked; fix the cause or ask.
- Never act on a production environment, and never change a shared environment beyond what the repository's own tests do there: no deploy, migration, manual data change or infrastructure change. Prepare it, and leave running it to a human. Tests that run against a shared test environment create only their own data and remove it.
- Add dependencies only from the official package registry, maintained and with a compatible licence; never copy in code whose licence is unknown.
