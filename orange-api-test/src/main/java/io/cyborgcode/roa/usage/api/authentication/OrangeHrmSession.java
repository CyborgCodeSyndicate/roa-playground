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
import io.restassured.http.Method;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Assertions;

/** Keeps a dynamically provisioned employee's session separate from the administrator's. */
public final class OrangeHrmSession {
    static final String COOKIE_HEADER = "Cookie";
    private static final String COOKIE_NAME = "orangehrm";
    private static final Pattern LOGIN_TOKEN = Pattern.compile(":token=\"&quot;([^&\"]+)&quot;\"");

    private final String cookie;

    private OrangeHrmSession(String cookie) {
        this.cookie = cookie;
    }

    /** Signs in as the owned employee after the setup journey provisions its account. */
    public static OrangeHrmSession login(SuperQuest quest, String username, String password) {
        return login(endpoint -> {
            quest.use(RING_OF_API).request(endpoint);
            return sessionResponse(quest, endpoint);
        }, (endpoint, body) -> {
            quest.use(RING_OF_API).request(endpoint, body);
            return sessionResponse(quest, endpoint);
        }, username, password);
    }

    static OrangeHrmSession login(Function<Endpoint<OrangeHrmEndpoints>, Response> get,
            BiFunction<Endpoint<OrangeHrmEndpoints>, String, Response> post, String username, String password) {
        Response form = get.apply(new SessionEndpoint(GET_LOGIN, null));
        Assertions.assertEquals(SC_OK, form.statusCode(), "Load OrangeHRM sign-in form");
        Matcher token = LOGIN_TOKEN.matcher(form.asString());
        Assertions.assertTrue(token.find(), "Sign-in form contains a CSRF token");
        String initialCookie = form.getCookie(COOKIE_NAME);
        Assertions.assertTrue(initialCookie != null && !initialCookie.isBlank(), "Sign-in form starts a session");

        String body = "_token=" + encode(token.group(1)) + "&username=" + encode(username)
                + "&password=" + encode(password);
        Response login = post.apply(new SessionEndpoint(POST_LOGIN, initialCookie), body);
        Assertions.assertEquals(SC_MOVED_TEMPORARILY, login.statusCode(), "OrangeHRM accepts sign-in");
        String location = login.getHeader("Location");
        Assertions.assertTrue(location != null && location.contains("/dashboard/index"), "Sign-in redirects to the dashboard");
        String authenticatedCookie = login.getCookie(COOKIE_NAME);
        return new OrangeHrmSession(authenticatedCookie == null ? initialCookie : authenticatedCookie);
    }

    /** Supplies only the owned employee's session to an employee operation. */
    public Endpoint<OrangeHrmEndpoints> apply(Endpoint<OrangeHrmEndpoints> endpoint) {
        return new SessionEndpoint(endpoint, cookie);
    }

    String cookieHeader() {
        return COOKIE_NAME + "=" + cookie;
    }

    private static Response sessionResponse(SuperQuest quest, Endpoint<OrangeHrmEndpoints> endpoint) {
        return quest.getStorage().sub(API).get(endpoint.enumImpl(), Response.class);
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
                request.removeHeader(COOKIE_HEADER);
                if (cookie != null) {
                    request.cookie(COOKIE_NAME, cookie);
                }
                return chain.next(request, response);
            });
        }

        @Override
        public String toString() {
            return enumImpl().name();
        }
    }
}
