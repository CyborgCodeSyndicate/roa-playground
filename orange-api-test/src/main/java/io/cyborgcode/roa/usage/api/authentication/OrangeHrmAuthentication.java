package io.cyborgcode.roa.usage.api.authentication;

import io.cyborgcode.roa.api.authentication.BaseAuthenticationClient;
import io.cyborgcode.roa.api.service.RestService;
import io.restassured.http.Header;

/** Provides the administrator session header required by the ROA API adapter. */
public class OrangeHrmAuthentication extends BaseAuthenticationClient {
    @Override
    protected Header authenticateImpl(RestService restService, String username, String password) {
        OrangeHrmSession session = OrangeHrmSession.login(restService::request, restService::request, username, password);
        return new Header(OrangeHrmSession.COOKIE_HEADER, session.cookieHeader());
    }
}
