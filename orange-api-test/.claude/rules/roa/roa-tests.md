---
description: "Hard rules for ROA test classes - base class, adapter annotations, the quest chain, assertions, tags and names."
paths:
  - "**/src/test/java/**"
---

<!-- Managed by the AI CONFIG setup skill. Regenerated in full on every run. -->

# ROA tests

Hard rules. Why, and the options: the `roa-core` skill.

1. Prefer independent, parallel-safe methods with `BaseQuest` and the adapter annotations for the rings used. A verified `@Odyssey`/Spring pattern or justified `BaseQuestSequential` class is valid. Document shared-resource or ordering exceptions and verify their scheduling using the lifecycle guidance in the roa-core reference. (EX-CORE-04)
2. A test method takes `Quest quest` (plus `@Craft` parameters), starts with `quest.use(...)`, switches rings with `.drop()`, and ends the chain with `.complete()`, which raises the soft assertions. Only the test calls `.complete()`: never a ring method, journey or cleaner. (EX-CORE-04)
3. Preconditions are annotations, not steps in the body: `@AuthenticateViaUi` / `@AuthenticateViaApi` for a login that is setup, `@Journey` for state the test needs, `@Craft` for its data, `@Ripper` (on the method; on a class it is ignored) for cleanup. Setup never performs the action under test.
4. Assert the required outcome at its observable boundary. Source expectations from the authoritative requirement or controlled test data. An assertion must distinguish the expected outcome from a plausible incorrect result. Status alone suffices when status is the entire contract.
5. Several checks of one outcome are soft (`.soft(true)` or `validate(soft -> ...)`); a check that makes the rest meaningless (a status, a page loaded) is hard.
6. The method name says the behaviour (`createOrder_showsOrderInList`), never only a number. Each test has a one-sentence `@Description` and follows the actual project's tagging conventions. Use `@Smoke`/`@Regression` only where those tags exist and the project uses them; never require a fixed number of tags or invent a tag to satisfy a selection.
7. No locator, URL, SQL, raw driver call or credential in a test; no logic a second test would copy (that belongs in a custom ring, a journey or a data creator).
8. A test reads top to bottom as its scenario: no branches, loops, try/catch or waits in its body, and no helper, constant or ring method created for one test. The shared `engineering` rules on simplicity and one source of truth apply to test code as much as to any code.
