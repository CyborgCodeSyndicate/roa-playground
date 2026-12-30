<!-- BEGIN AI CONFIG: roa/ui-authentication -->
<!-- Managed by the AI CONFIG setup skill. Edits inside this block are overwritten. -->

# UI authentication

```java
@AuthenticateViaUi(credentials = AdminCredentials.class, type = AppUiLogin.class, cacheCredentials = true)
```

- A credentials class implements `LoginCredentials` and reads its values from
  the test data (`Data.testData()`: `test_data-<env>.properties`, or `-D` in
  CI); never a literal.
- The login client extends `BaseLoginClient`: `loginImpl` drives the login
  form through the `get<Family>Field()` services and element constants;
  `successfulLoginElementLocator()` returns the locator of an element only a
  logged-in page shows, from an element enum.
- One credentials class per role the tests need; one login client per login
  form.

<!-- END AI CONFIG: roa/ui-authentication -->
