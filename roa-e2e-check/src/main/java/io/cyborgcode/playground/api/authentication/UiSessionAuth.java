package io.cyborgcode.playground.api.authentication;

import io.cyborgcode.playground.ui.authentication.AppUiLogin;
import io.cyborgcode.playground.ui.authentication.SessionCookie;
import io.cyborgcode.roa.api.authentication.BaseAuthenticationClient;
import io.cyborgcode.roa.api.service.RestService;
import io.cyborgcode.roa.ui.authentication.LoginKey;
import io.cyborgcode.roa.ui.authentication.SessionInfo;
import io.restassured.http.Header;
import org.openqa.selenium.Cookie;

import static io.cyborgcode.playground.data.constants.Headers.COOKIE;
import static io.cyborgcode.playground.ui.authentication.SessionCookie.SESSION_COOKIE_NAME;

/**
 * Authenticates the API ring with the session of a cached UI login, without logging in again.
 *
 * <p>{@code @AuthenticateViaUi(cacheCredentials = true)} makes ROA keep the browser session of each
 * login, keyed by a {@link LoginKey} of username, password and login client. This client looks the session
 * up by the same key and sends its {@code orangehrm} cookie, so API calls act as the user signed in to
 * the browser. A test uses it with {@code quest.use(RING_OF_API).authenticate(username, password,
 * UiSessionAuth.class)} after the UI login.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public class UiSessionAuth extends BaseAuthenticationClient {

   @Override
   protected Header authenticateImpl(final RestService restService, final String username, final String password) {
      SessionInfo session = new AppUiLogin()
            .getAuthentication(new LoginKey(username, password, AppUiLogin.class))
            .orElseThrow(() -> new IllegalStateException(
                  "No cached UI session for " + username + "; log in with @AuthenticateViaUi(cacheCredentials = true)"));
      Cookie cookie = session.getCookies().stream()
            .filter(sessionCookie -> SESSION_COOKIE_NAME.equals(sessionCookie.getName()))
            .findFirst()
            .orElseThrow(() -> new IllegalStateException("The cached UI session has no " + SESSION_COOKIE_NAME + " cookie"));
      return new Header(COOKIE, SessionCookie.format(cookie.getValue()));
   }

}
