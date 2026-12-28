package io.cyborgcode.playground.api.authentication;

import static io.cyborgcode.playground.api.AuthenticationEndpoints.LOGIN_FORM;
import static io.cyborgcode.playground.api.AuthenticationEndpoints.VALIDATE_LOGIN;
import static org.apache.http.HttpStatus.SC_MOVED_TEMPORARILY;
import static org.apache.http.HttpStatus.SC_OK;

import io.cyborgcode.playground.api.dto.request.LoginDto;
import io.cyborgcode.roa.api.authentication.BaseAuthenticationClient;
import io.cyborgcode.roa.api.service.RestService;
import io.restassured.http.Header;
import io.restassured.response.Response;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/** Obtains an OrangeHRM session through the ROA authentication service. */
public class OrangeApiLogin extends BaseAuthenticationClient {
   private static final Pattern TOKEN = Pattern.compile(":token=\"&quot;([^&]+)&quot;\"");

   @Override
   protected Header authenticateImpl(RestService restService, String username, String password) {
      Response form = restService.request(LOGIN_FORM);
      Matcher token = TOKEN.matcher(form.asString());
      if (form.statusCode() != SC_OK || !token.find()) {
         throw new IllegalStateException("OrangeHRM did not return its login form.");
      }
      Response login =
            restService.request(
                  VALIDATE_LOGIN.withHeader("Cookie", cookies(form)),
                  new LoginDto(token.group(1), username, password));
      if (login.statusCode() != SC_MOVED_TEMPORARILY
            || !login.header("Location").endsWith("/dashboard/index")) {
         throw new IllegalStateException("OrangeHRM did not accept the login.");
      }
      return new Header("Cookie", cookies(login));
   }

   private static String cookies(Response response) {
      return response.getCookies().entrySet().stream()
            .map(cookie -> cookie.getKey() + "=" + cookie.getValue())
            .collect(Collectors.joining("; "));
   }
}
