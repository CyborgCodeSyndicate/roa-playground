package io.cyborgcode.playground.api.authentication;

import io.cyborgcode.playground.data.test_data.Environment;
import io.cyborgcode.roa.api.authentication.BaseAuthenticationClient;
import io.cyborgcode.roa.api.service.RestService;
import io.restassured.http.Header;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.HttpCookie;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public final class OrangeApiLogin extends BaseAuthenticationClient {
    private static final Pattern TOKEN = Pattern.compile(":token=\"&quot;([^&]+)&quot;\"");

    @Override
    protected Header authenticateImpl(RestService unused, String username, String password) {
        CookieManager cookies = new CookieManager(null, CookiePolicy.ACCEPT_ORIGINAL_SERVER);
        HttpClient client = HttpClient.newBuilder()
                .cookieHandler(cookies)
                .connectTimeout(Duration.ofSeconds(15))
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();
        try {
            HttpResponse<String> login = client.send(request("/auth/login").GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            var token = TOKEN.matcher(login.body());
            if (login.statusCode() != 200 || !token.find()) {
                throw new IllegalStateException("OrangeHRM did not return its login form (HTTP "
                        + login.statusCode() + ").");
            }
            String form = "_token=" + encode(token.group(1)) + "&username=" + encode(username)
                    + "&password=" + encode(password);
            HttpResponse<Void> result = client.send(request("/auth/validate")
                            .header("Content-Type", "application/x-www-form-urlencoded")
                            .POST(HttpRequest.BodyPublishers.ofString(form)).build(),
                    HttpResponse.BodyHandlers.discarding());
            if (result.statusCode() != 302 || result.headers().firstValue("Location")
                    .filter(value -> value.endsWith("/dashboard/index")).isEmpty()) {
                throw new IllegalStateException("OrangeHRM did not accept the API login (HTTP "
                        + result.statusCode() + ").");
            }
            String session = cookies.getCookieStore().getCookies().stream()
                    .filter(cookie -> !cookie.hasExpired())
                    .map(OrangeApiLogin::cookiePair)
                    .collect(Collectors.joining("; "));
            if (session.isEmpty()) {
                throw new IllegalStateException("OrangeHRM issued no login cookie.");
            }
            return new Header("Cookie", session);
        } catch (IOException e) {
            throw new UncheckedIOException("OrangeHRM login request failed.", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("OrangeHRM login was interrupted.", e);
        }
    }

    private static HttpRequest.Builder request(String path) {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(Environment.baseUrl() + path))
                .timeout(Duration.ofSeconds(20));
        Environment.siteCredentials().ifPresent(credentials ->
                request.header("Authorization", credentials.basicHeader()));
        return request;
    }

    private static String cookiePair(HttpCookie cookie) {
        return cookie.getName() + "=" + cookie.getValue();
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
