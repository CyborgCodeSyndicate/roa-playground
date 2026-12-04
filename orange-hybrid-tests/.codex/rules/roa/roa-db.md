---
description: "Hard rules for ROA database checks - query enums, parameters, assertions, hooks and the rows tests own."
paths:
  - "**/src/main/java/**/db/**"
  - "**/src/main/java/**/cleaner/**"
  - "**/src/test/java/**"
---

<!-- Managed by the AI CONFIG setup skill. Regenerated in full on every run. -->

# ROA database

Hard rules. Why, and the options: the `roa-db` skill.

1. Every statement is a constant of a `DbQuery` enum, run through `quest.use(RING_OF_DB)`; no SQL string anywhere else, and no raw JDBC. (EX-DB-01)
2. Values go in through `{name}` placeholders and `withParam`. `withParam` substitutes text and escapes nothing: pass only values the test controls (ids, generated keys), and write string quotes in the query template. (EX-DB-02)
3. A query that changes data is named for what it does (`DELETE_ORDER`, `INSERT_SELLER`), never with the prefix the reads use.
4. Assert a row's values with `QUERY_RESULT` and a path from the JSON path registry enum; assert that a row is absent with `NUMBER_ROWS` (a path on a missing row throws instead of failing). (EX-DB-03)
5. Column names in paths follow how the project's database reports them (H2 and Oracle upper case, PostgreSQL lower case); keep them in the registry, not in tests.
6. A DB check proves what the application stored: it reads the rows the test's own action created, by the key the test created, never a seeded row by a fixed id.
7. Every row a test inserts is removed by a `DataCleaner` entry; the cleaner deletes by the test's own keys, tolerates a row already gone, and uses hard assertions (soft ones in a cleaner are never evaluated). (EX-DB-04)
8. A `@DbHook` that creates schema or seed data can run twice without failing (`IF NOT EXISTS`, or a check first), and runs only against a database the tests own; never against a shared one.
9. Connection credentials come from system properties or the environment in every shared environment; `config-<env>.properties` holds only local, throwaway databases' values.
