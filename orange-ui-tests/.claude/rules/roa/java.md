---
description: "Java rules for ROA test projects - Java 17 idiom, naming, Lombok, imports, errors and logging - on top of the shared engineering rules."
paths:
  - "**/*.java"
---

<!-- Managed by the AI CONFIG setup skill. Regenerated in full on every run. -->

# Java

Hard rules for Java code here. The shared `engineering` rules (simplicity,
one source of truth, naming, no hidden errors) apply too; these add what is
specific to Java and to this kind of project.

1. Follow the project's formatting and its neighbours (the ROA reference projects use 3-space indentation); when the project has a formatter (Spotless, a Checkstyle config), its result is the format.
2. Names: classes and enums in `PascalCase` saying what they are (`OrderService`, `ButtonFields`); methods and fields in `camelCase`; constants and enum constants in `UPPER_SNAKE_CASE`; test methods `<subject>_<expectedOutcome>`. No abbreviations a reader has to decode.
3. No wildcard imports. Static imports only for constants, enum constants, assertion targets and types, rings and storage keys, the way the neighbours use them.
4. Prefer immutable data: `final` fields, Lombok `@Builder`/`@Getter` (or a record) for models; `@Setter` only where the framework fills the object (table rows, insertion models).
5. Use Java 17 idiom where it reads better: `var` for obvious local types, `switch` expressions, `List.of`/`Map.of`, text blocks for long SQL or JSON. Never raw types; an unchecked cast only where a framework interface forces it (`componentType()`), annotated.
6. `Optional` for return values that may be absent, never for fields or parameters. Never `Optional.get()` without a check.
7. Never catch `Exception` or `Throwable` to continue as if nothing happened, and never an empty catch. Catch the specific exception you can handle; otherwise let it fail the test with its message.
8. No `System.out`/`printStackTrace`: use the project's logger, and never log a secret, a token or a full response body with personal data.
9. Durations, retries and sizes are named constants or configuration, never magic numbers (`Duration.ofSeconds(WAIT_FOR_ORDER_SECONDS)`).
10. Utility classes are `final` with a private constructor (or Lombok `@UtilityClass`); no mutable `static` state, which breaks parallel tests.
11. Public framework-layer types and non-obvious methods get one line of Javadoc saying what they are for; tests do not need Javadoc beyond `@Description`.
