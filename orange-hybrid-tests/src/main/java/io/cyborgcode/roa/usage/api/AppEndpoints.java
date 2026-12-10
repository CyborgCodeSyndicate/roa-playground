package io.cyborgcode.roa.usage.api;

import io.cyborgcode.roa.api.core.Endpoint;
import io.cyborgcode.roa.usage.common.data.test_data.Data;
import io.restassured.http.ContentType;
import io.restassured.http.Method;
import io.restassured.specification.RequestSpecification;
import java.util.List;
import java.util.Map;

public enum AppEndpoints implements Endpoint<AppEndpoints> {

    LIST_SKILLS(Method.GET, "/admin/skills"),
    DELETE_SKILLS(Method.DELETE, "/admin/skills");

    public static final String NAME_FILTER = "name";
    public static final String LIMIT = "limit";

    private final Method method;
    private final String url;

    AppEndpoints(Method method, String url) {
        this.method = method;
        this.url = url;
    }

    @Override
    public Method method() {
        return method;
    }

    @Override
    public String url() {
        return url;
    }

    @Override
    public AppEndpoints enumImpl() {
        return this;
    }

    @Override
    public Map<String, List<String>> headers() {
        return Map.of("Accept", List.of(ContentType.JSON.toString()));
    }

    @Override
    public RequestSpecification defaultConfiguration() {
        RequestSpecification spec = Endpoint.super.defaultConfiguration()
                .contentType(ContentType.JSON)
                .redirects().follow(false);
        if (!Data.testData().siteUsername().isBlank()) {
            spec.auth().preemptive().basic(Data.testData().siteUsername(), Data.testData().sitePassword());
        }
        return spec;
    }
}
