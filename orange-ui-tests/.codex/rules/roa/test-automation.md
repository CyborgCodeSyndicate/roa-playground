---
description: "Test automation practice for ROA projects - the right layer, traceability, independence, flakiness, known bugs and run time - on top of the ROA test rules."
paths:
  - "**/src/test/java/**"
---

<!-- Managed by the AI CONFIG setup skill. Regenerated in full on every run. -->

# Test automation practice

Hard rules for what a suite is allowed to be. How an ROA test class is shaped
is in `roa-tests`; these are the practices around it.

1. Test at the lowest layer that proves the behaviour: a rule or contract through the API, what a user sees or does through the UI, stored state through the DB only when the requirement is about storage. A UI test that only checks what an API call could check is a slower duplicate.
2. Every test traces to what it proves: its `@Description` states the behaviour, and the ticket or test case id is in the description or a tag the project uses for it.
3. Own mutable data by invocation across retries, workers and forks. Avoid accidental order dependencies, shared mutable identities and unsafe cached browser/authentication state. Clean up only exact owned identities, tolerate partial setup, and verify restoration or report residue. Follow the lifecycle reference for justified sequential exceptions.
4. A flaky test is a defect to fix at its cause (a missing wait condition, shared data, an unstable locator), never retried until green, re-run in CI to hide it, or given a longer timeout.
5. A correct test exposing a verified application bug stays enabled and failing. Record failed identities, actual outcomes, expected/observed evidence and a bug ID when available; never invent an ID. Report PASS_WITH_DOCUMENTED_APPLICATION_FAILURES separately from PASS when repository policy permits. Never exclude, retag, weaken or disable such tests to obtain green results. Any other policy-approved scope exclusion needs an explicit reason and disclosure.
6. Apply the expectation-source rule in `roa-tests`; observed implementation is not authority for unspecified business behavior.
7. Failures explain themselves with a named assertion and the smallest useful redacted step, correlation ID or screenshot. Control or record time, locale, timezone and randomness when they affect the result.
8. Keep the suite fast: no UI test for setup that an API journey or a data creator can do; no full-page waits where an element's readiness is enough; tag slow tests so they can be selected.
9. Test code is production code: the same review, the rules, no duplication (a second copy of a flow becomes a ring method, a journey or a data creator).
10. Keep environment endpoints, credentials and mutable external identities in approved configuration or owned fixtures. Contract constants, boundary inputs and deterministic synthetic values are valid when their role is clear. Review portability, ownership, mutability, sensitivity and collision risk.
