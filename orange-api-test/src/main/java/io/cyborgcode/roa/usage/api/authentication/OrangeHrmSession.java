package io.cyborgcode.roa.usage.api.authentication;

import static io.cyborgcode.roa.api.storage.StorageKeysApi.API;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.GET_LOGIN;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.POST_LOGIN;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_API;
import static org.apache.http.HttpStatus.SC_MOVED_TEMPORARILY;
import static org.apache.http.HttpStatus.SC_OK;

import io.cyborgcode.roa.api.core.Endpoint;
import io.cyborgcode.roa.framework.quest.SuperQuest;
import io.cyborgcode.roa.usage.api.OrangeHrmEndpoints;
import io.restassured.http.Cookie;
import io.restassured.http.Header;
import io.restassured.http.Method;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.RequestSpecification;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.function.BiFunction;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Assertions;

/** Signs in to OrangeHRM and applies one actor's session to a request. */
public final class OrangeHrmSession {
    private static final String COOKIE_HEADER = "Cookie";
    private static final String COOKIE_NAME = "orangehrm";
    private static final Pattern LOGIN_TOKEN = Pattern.compile(":token=\"&quot;([^&\"]+)&quot;\"");
    private static final String LOGIN_FORM = "_token=%s&username=%s&password=%s";
    private static final String DASHBOARD_PATH = "dashboard/index";

    private final String cookie;

    private OrangeHrmSession(String cookie) {
        this.cookie = cookie;
    }

    /** Signs in as the owned employee after the setup journey provisions its account. */
    public static OrangeHrmSession login(SuperQuest quest, String username, String password) {
        return login((endpoint, body) -> {
            quest.use(RING_OF_API).request(endpoint, body);
            return quest.getStorage().sub(API).get(endpoint.enumImpl(), Response.class);
        }, username, password);
    }

    static OrangeHrmSession login(BiFunction<Endpoint<OrangeHrmEndpoints>, String, Response> request,
            String username, String password) {
        Response form = request.apply(withoutSession(GET_LOGIN), null);
        Assertions.assertEquals(SC_OK, form.statusCode(), "Load OrangeHRM sign-in form");
        Matcher token = LOGIN_TOKEN.matcher(form.asString());
        Assertions.assertTrue(token.find(), "OrangeHRM sign-in form contains a CSRF token");
        String initialCookie = form.getCookie(COOKIE_NAME);
        Assertions.assertTrue(initialCookie != null && !initialCookie.isBlank(), "OrangeHRM sign-in form starts a session");

        OrangeHrmSession initialSession = new OrangeHrmSession(initialCookie);
        String body = LOGIN_FORM.formatted(encode(token.group(1)), encode(username), encode(password));
        Response login = request.apply(initialSession.withSession(POST_LOGIN), body);
        Assertions.assertEquals(SC_MOVED_TEMPORARILY, login.statusCode(), "OrangeHRM accepts sign-in");
        validateDashboardRedirect(login.getHeader("Location"));

        Cookie replacement = login.getDetailedCookie(COOKIE_NAME);
        if (replacement == null) {
            return initialSession;
        }
        String authenticatedCookie = replacement.getValue();
        Assertions.assertTrue(authenticatedCookie != null && !authenticatedCookie.isBlank(),
                "OrangeHRM sign-in returned an empty orangehrm session cookie");
        return new OrangeHrmSession(authenticatedCookie);
    }

    /** Replaces the inherited cookie with this session when the request is sent. */
    public Endpoint<OrangeHrmEndpoints> withSession(Endpoint<OrangeHrmEndpoints> endpoint) {
        return new SessionEndpoint(endpoint, cookie);
    }

    Header sessionHeader() {
        return new Header(COOKIE_HEADER, COOKIE_NAME + "=" + cookie);
    }

    private static Endpoint<OrangeHrmEndpoints> withoutSession(Endpoint<OrangeHrmEndpoints> endpoint) {
        return new SessionEndpoint(endpoint, null);
    }

    private static void validateDashboardRedirect(String location) {
        Assertions.assertNotNull(location, "OrangeHRM sign-in response includes a redirect location");
        String baseUrl = POST_LOGIN.baseUrl();
        URI applicationBase = URI.create(baseUrl.endsWith("/") ? baseUrl : baseUrl + "/");
        URI loginUrl = applicationBase.resolve("." + POST_LOGIN.url());
        String dashboardPath = applicationBase.resolve(DASHBOARD_PATH).getPath();
        try {
            String redirectPath = loginUrl.resolve(new URI(location)).normalize().getPath();
            Assertions.assertTrue(dashboardPath.equals(redirectPath), "OrangeHRM sign-in redirects to the dashboard");
        } catch (URISyntaxException exception) {
            throw new AssertionError("OrangeHRM sign-in returned an invalid redirect location");
        }
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private record SessionEndpoint(Endpoint<OrangeHrmEndpoints> endpoint, String cookie)
            implements Endpoint<OrangeHrmEndpoints> {
        @Override
        public Method method() {
            return endpoint.method();
        }

        @Override
        public String url() {
            return endpoint.url();
        }

        @Override
        public OrangeHrmEndpoints enumImpl() {
            return endpoint.enumImpl();
        }

        @Override
        public RequestSpecification prepareRequestSpec(Object body) {
            // The adapter adds the inherited administrator header after the request is prepared.
            return endpoint.prepareRequestSpec(body).filter((request, response, chain) -> {
                replaceInheritedSessionCookie(request);
                return chain.next(request, response);
            });
        }

        private void replaceInheritedSessionCookie(FilterableRequestSpecification request) {
            request.removeHeader(COOKIE_HEADER);
            if (cookie != null) {
                request.cookie(COOKIE_NAME, cookie);
            }
        }

        @Override
        public String toString() {
            return enumImpl().name();
        }
    }
}
