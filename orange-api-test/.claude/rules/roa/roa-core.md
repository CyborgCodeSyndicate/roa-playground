---
description: "Hard rules for every ROA project - rings, framework layer, configuration, data ownership, waits and the Maven runs that prove a change."
---

<!-- Managed by the AI CONFIG setup skill. Regenerated in full on every run. -->

# Ring of Automation

Hard rules. Why, and the options: the `roa-core` skill.

1. Tests reach the application only through rings, `quest.use(RING_OF_...)`: never an independent WebDriver, HTTP client or JDBC connection. A ring the project needs is a `FluentService` with `@Ring`, registered in the project's `Rings` class. (EX-CORE-01)
2. What a test talks to is declared once in the framework layer, as an enum constant (element, endpoint, query, journey, data creator, cleaner) or a model, and referenced from tests. Reuse an existing constant before adding one.
3. An annotation that names a constant (`@Craft`, `@Journey`, `@JourneyData`, `@Ripper`, `@ApiHook`, `@DbHook`, `@ImplementationOfType`) references the enum's nested `Data` string constant, never a string literal; add the `Data` constant together with the enum constant. (EX-CORE-02)
4. Environment endpoints, accounts and environment-specific values come from approved configuration or fixtures. Inject secrets through the consumer's approved mechanism. See `test-automation` for fixture ownership and valid contract literals.
5. A test owns its data: created through data creators, unique per run when it is stored, and removed by a cleaner registered with `@Ripper`, also when the test fails. Never depend on another test's data or on order. (EX-CORE-03)
6. Wait for an observable condition using an element readiness hook, a component wait or bounded `retryUntil`. Never use fixed sleeps or raise a timeout to hide a failure. Poll a read when possible and justify idempotence before retrying a write. Verify a recovered locator still selects the intended element.
7. A test is proven by a Maven run that executed it: `mvn -B test -Pe2e -Dtest=<Class>#<method>` (with `-f <module>/pom.xml` or `-pl <module>`). The `e2e` profile is required; `Tests run: 0` is not a pass.
8. Never skip, disable or weaken a test to get green, and never change the application under test to make a test pass.
9. New code goes in the package the project uses for its kind (the archetype's layout, even a package that is still empty); never a parallel structure. A ROA class, method or annotation attribute you are not sure of is checked in the project's existing usages or in the ROA library itself (`javap`, or its sources jar, from the local Maven repository); never guessed.
