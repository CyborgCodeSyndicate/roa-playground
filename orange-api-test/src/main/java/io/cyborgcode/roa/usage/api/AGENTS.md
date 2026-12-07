<!-- BEGIN AI CONFIG: roa/api -->
<!-- Managed by the AI CONFIG setup skill. Edits inside this block are overwritten. -->

# API layer

What lives here: the endpoint enum (one per API the tests call), and in its
subfolders the request and response models (`dto/`), the authentication
client and credentials (`authentication/`), the response path registry and
`ApiHookFlow` enums (`hooks/`) when the project has them.

## An endpoint

```java
GET_USER(Method.GET, "/users/{id}"),
```

- One constant per operation: `<METHOD>_<RESOURCE>` or the name its
  neighbours use; the URL is relative to `api.base.url`, with `{name}`
  placeholders for path values.
- The enum implements `Endpoint<Self>` with `method()`, `url()` and
  `enumImpl()`. A header every call needs goes in `headers()` or
  `defaultConfiguration()` (start from `Endpoint.super.defaultConfiguration()`),
  its value from configuration.
- Parameter names (`"id"`, `"page"`) are constants, shared by every caller.
- The `roa-api` skill has the full patterns (EX-API-01, EX-API-02).

Never here: a URL with a host, a token, a key, or a test's data.

<!-- END AI CONFIG: roa/api -->
