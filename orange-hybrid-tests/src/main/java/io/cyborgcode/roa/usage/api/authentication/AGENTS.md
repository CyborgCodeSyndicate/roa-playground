<!-- BEGIN AI CONFIG: roa/api-authentication -->
<!-- Managed by the AI CONFIG setup skill. Edits inside this block are overwritten. -->

# API authentication

Two classes per kind of caller, used by `@AuthenticateViaApi(credentials = ...,
type = ...)` on a test:

```java
public class AdminCredentials implements Credentials {
   @Override public String username() { return Data.testData().username(); }
   @Override public String password() { return Data.testData().password(); }
}

public class AppAuthentication extends BaseAuthenticationClient {
   @Override
   protected Header authenticateImpl(RestService restService, String username, String password) {
      String token = restService.request(POST_LOGIN, new LoginDto(username, password))
            .getBody().jsonPath().getString(ApiResponsesJsonPaths.TOKEN.getJsonPath());
      return new Header("Authorization", "Bearer " + token);
   }
}
```

- Credentials always come from the test-data properties (`Data.testData()`),
  never from a literal.
- The client calls the login endpoint through the `RestService` it is given
  and returns the header every later request carries.
- One credentials class per role the tests need; `cacheCredentials = true` on
  the annotation reuses a login across tests of that role.

<!-- END AI CONFIG: roa/api-authentication -->
