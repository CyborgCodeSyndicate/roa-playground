# Implementation plan

1. Inventory the three example modules, published ROA libraries, OrangeHRM routes and schema, central AI rules, and the shared execution workflow.
2. Establish one Maven module with ROA UI, API and database adapters, Spring discovery and per-run test data. Support the shared deployment and an isolated installation of OrangeHRM 5.9.1.
3. Use Admin Skills for API lifecycle and consistent UI/API/database checks. Use test-owned job titles or employees for forms, file interactions, relationships and UI controls that Skills does not expose. Use the seed administrator for authentication only.
4. Verify source contracts against live observations. Run feature methods individually while developing, then run the full suite against the isolated installation. Run shared UI/API coverage too. Confirm fixture cleanup through observable state.
5. Generate distributed selectors with the shared ROA Maven splitter. Run Chrome Grid-compatible shards remotely and execute native Chrome interceptors in a separate job.
6. Review all example calls and library capabilities against the coverage matrix, resolve findings, and record actual local and CI execution results.

The shared deployment exposes HTTP. Its database requires an owner-enrolled SSH key. The owner is unavailable, so database and combined coverage will use the same OrangeHRM version in an isolated instance with its own database. That instance can also exercise DB setup hooks within its own schema.
