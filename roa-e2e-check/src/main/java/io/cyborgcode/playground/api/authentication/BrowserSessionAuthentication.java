package io.cyborgcode.playground.api.authentication;

import io.cyborgcode.playground.ui.authentication.OrangeUiLogin;
import io.cyborgcode.roa.api.authentication.BaseAuthenticationClient;
import io.cyborgcode.roa.api.service.RestService;
import io.cyborgcode.roa.ui.authentication.LoginKey;
import io.restassured.http.Header;
import java.util.stream.Collectors;

public final class BrowserSessionAuthentication extends BaseAuthenticationClient {
   @Override
   protected Header authenticateImpl(RestService unused, String username, String password) {
      var session =
            new OrangeUiLogin()
                  .getAuthentication(new LoginKey(username, password, OrangeUiLogin.class))
                  .orElseThrow(() ->
                        new IllegalStateException("Sign in through ROA UI before replaying its session."));
      String cookie =
            session.getCookies().stream()
                  .map(entry -> entry.getName() + "=" + entry.getValue())
                  .collect(Collectors.joining("; "));
      if (cookie.isEmpty()) {
         throw new IllegalStateException("The cached browser session had no cookie.");
      }
      return new Header("Cookie", cookie);
   }
}
