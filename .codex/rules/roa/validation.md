---
description: "Evidence before \"done\" - changed behaviour is proven by tests, checks are really run, and tests are never weakened to get green."
---

<!-- Managed by the AI CONFIG setup skill. Regenerated in full on every run. -->

# Validation

- Evidence before "done": run the repository's checks and show their real output. The checks are the plugin's `quality-gate` skill when it has one, otherwise the build and test commands in the project instructions. A check that did not run is reported as not run, never as passed.
- When the plugin has a `definition-of-done` skill, it decides when a change is complete.
- New or changed behaviour ships with tests that prove it. A bug fix ships with a test that reproduces the bug: it fails before the fix and passes after.
- Tests are deterministic: no dependence on the wall clock, test order or another test's data, and no sleep where the test should wait for a condition. A unit test calls no live external service; a test that exercises a deployed system (end to end, through its UI, API or database) creates the data it needs, cleans it up, and waits on observable conditions.
- Never weaken a test to make it pass: no loosened assertion, no expected value bent to match the output, no skipped, commented-out or deleted test.
- A failing test is fixed at its cause: the code, the test's own defect, or the environment. Say which.
