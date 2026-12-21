package io.cyborgcode.roa.usage.api.authentication;

import io.cyborgcode.roa.usage.ui.authentication.SessionCookie;
import io.cyborgcode.roa.api.allure.RestClientAllureImpl;
import io.cyborgcode.roa.api.allure.RestResponseValidatorAllureImpl;
import io.cyborgcode.roa.api.authentication.BaseAuthenticationClient;
import io.cyborgcode.roa.api.service.RestService;
import io.restassured.http.Header;
import io.restassured.response.Response;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static io.cyborgcode.roa.usage.api.AppEndpoints.LOGIN_PAGE;
import static io.cyborgcode.roa.usage.api.AppEndpoints.VALIDATE_LOGIN;
import static io.cyborgcode.roa.usage.common.data.constants.Headers.COOKIE;
import static io.cyborgcode.roa.usage.common.data.constants.TestConstants.Pages.DASHBOARD_PATH;
import static io.cyborgcode.roa.usage.ui.authentication.SessionCookie.SESSION_COOKIE_NAME;
import static org.apache.http.HttpHeaders.LOCATION;

/**
 * Logs in to OrangeHRM without a browser, for {@code @AuthenticateViaApi(type = AppAuth.class)}.
 *
 * <p>OrangeHRM has no token endpoint; its REST API accepts the session cookie of the login form. The
 * client therefore does what the browser does:
 *
 * <ol>
 *   <li>opens the login page ({@code LOGIN_PAGE}), which starts a session and embeds the form's CSRF
 *       token in the page
 *   <li>posts the form ({@code VALIDATE_LOGIN}) with that session; a successful login redirects to
 *       the dashboard and renews the session cookie
 * </ol>
 *
 * <p>The returned {@code Cookie} header is added by ROA to every later request of the quest's
 * {@code RING_OF_API}. The form requests go through a separate {@link RestService}: the quest's own
 * service adds its current session to every request, and with a valid session the login page
 * redirects instead of starting a new one, so logging in again (for example as another user) would
 * fail.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public class AppAuth extends BaseAuthenticationClient {

   private static final Pattern CSRF_TOKEN = Pattern.compile(":token=\"&quot;([^&]+)&quot;\"");
   private static final String TOKEN_FIELD = "_token";
   private static final String USERNAME_FIELD = "username";
   private static final String PASSWORD_FIELD = "password";

   @Override
   protected Header authenticateImpl(final RestService restService, final String username, final String password) {
      RestService formService = new RestService(new RestClientAllureImpl(), new RestResponseValidatorAllureImpl());
      Response loginPage = formService.request(LOGIN_PAGE);
      Response login = formService.request(
            VALIDATE_LOGIN.withHeader(COOKIE, sessionCookie(loginPage)),
            loginForm(csrfToken(loginPage), username, password));
      String location = login.getHeader(LOCATION);
      if (location == null || !location.endsWith(DASHBOARD_PATH)) {
         throw new IllegalStateException("OrangeHRM did not open the dashboard after the login of user " + username);
      }
      return new Header(COOKIE, sessionCookie(login));
   }

   private static String sessionCookie(Response response) {
      String value = response.getCookie(SESSION_COOKIE_NAME);
      if (value == null) {
         throw new IllegalStateException("OrangeHRM did not set the " + SESSION_COOKIE_NAME + " cookie");
      }
      return SessionCookie.format(value);
   }

   private static String csrfToken(Response loginPage) {
      Matcher matcher = CSRF_TOKEN.matcher(loginPage.asString());
      if (!matcher.find()) {
         throw new IllegalStateException("CSRF token not found on the OrangeHRM login page");
      }
      return matcher.group(1);
   }

   private static String loginForm(String token, String username, String password) {
      return formField(TOKEN_FIELD, token) + "&" + formField(USERNAME_FIELD, username) + "&"
            + formField(PASSWORD_FIELD, password);
   }

   private static String formField(String name, String value) {
      return name + "=" + URLEncoder.encode(value, StandardCharsets.UTF_8);
   }

}
