package io.cyborgcode.roa.usage.api.authentication;

import io.cyborgcode.roa.api.authentication.BaseAuthenticationClient;
import io.cyborgcode.roa.api.service.RestService;
import io.restassured.http.Header;

/** Provides the administrator session header required by the ROA API adapter. */
public class OrangeHrmAuthentication extends BaseAuthenticationClient {
    @Override
    protected Header authenticateImpl(RestService restService, String username, String password) {
        return OrangeHrmSession.login(restService::request, username, password).sessionHeader();
    }
}
