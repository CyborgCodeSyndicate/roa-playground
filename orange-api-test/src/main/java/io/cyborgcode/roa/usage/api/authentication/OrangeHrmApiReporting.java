package io.cyborgcode.roa.usage.api.authentication;

import io.cyborgcode.roa.api.client.RestClient;
import io.cyborgcode.roa.api.client.RestClientImpl;
import io.restassured.response.Response;

/** Supplies the API transport used when requests or responses contain staging credentials. */
public final class OrangeHrmApiReporting {
    private OrangeHrmApiReporting() {
    }

    /** Keeps transport payloads out of logs and Allure artifacts. */
    public static RestClient withoutPayloads() {
        return new RestClientImpl() {
            @Override
            protected void printRequest(String url, String method, String body, String headers) {
                // The login form and fixture requests carry credentials; assertions supply the evidence.
            }

            @Override
            protected void printResponse(String url, String method, Response response, long elapsed) {
                // The login response includes session cookies and a CSRF token.
            }
        };
    }
}
