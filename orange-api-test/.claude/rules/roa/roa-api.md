---
description: "Hard rules for ROA API automation - endpoints, models, response paths, authentication, assertions and polling."
paths:
  - "**/src/main/java/**/api/**"
  - "**/src/test/java/**"
---

<!-- Managed by the AI CONFIG setup skill. Regenerated in full on every run. -->

# ROA API

Hard rules. Why, and the options: the `roa-api` skill.

1. Every call goes through `quest.use(RING_OF_API)` with an endpoint enum constant (`Endpoint<T>`); never a raw URL, REST Assured call or HTTP client in a test. (EX-API-01)
2. Path, query and header values are added with `withPathParam`, `withQueryParam` and `withHeader`, their names from constants; never by building the URL string. (EX-API-01)
3. A header every call needs goes in the endpoint enum's `headers()` or `defaultConfiguration()`, starting from `Endpoint.super.defaultConfiguration()`; its value comes from configuration, never a literal key or token. (EX-API-02)
4. A request body is a request model that mirrors the contract's schema; a response read in several places is a response model with `@JsonIgnoreProperties(ignoreUnknown = true)`. (EX-API-03)
5. Response fields are asserted through a JSON path registry enum; paths are bare REST Assured paths (`data[%d].id`), not `$.`-prefixed. (EX-API-04)
6. `requestAndValidate` asserts the status and the field the requirement names; a status alone proves only that the call returned. Use `request` only when the response is read afterwards. (EX-API-05)
7. Authentication that is setup uses `@AuthenticateViaApi` with a `Credentials` class reading the test-data properties and a `BaseAuthenticationClient`; a test never handles a token by hand unless authentication is what it tests. (EX-API-06)
8. A value from an earlier response is read with `retrieve(StorageKeysApi.API, ENDPOINT, Response.class)` in tests, or a `DataExtractorsApi` extractor; never re-parsed inline in several places. (EX-API-07)
9. Waiting for an eventually consistent API uses `retryUntil` with a `RetryConditionApi` condition; never a sleep or a loop. (EX-API-08)
10. Cleanup deletes the resource the test created, by the id its response returned; never a fixed id. (EX-API-09)
11. Paths, parameters, schemas, status codes and error bodies come from the API's contract (its OpenAPI document); a fact the contract does not give is reported as unverified, and a disagreement between the contract and the application is reported, not settled silently. A negative test breaks one input the contract defines and asserts the documented error.
