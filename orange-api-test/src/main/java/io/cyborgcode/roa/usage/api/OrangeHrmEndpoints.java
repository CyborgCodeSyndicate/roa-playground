package io.cyborgcode.roa.usage.api;

import static io.cyborgcode.roa.usage.common.config.OrangeHrmEnvironment.SITE_PASSWORD;
import static io.cyborgcode.roa.usage.common.config.OrangeHrmEnvironment.SITE_USER;
import static io.cyborgcode.roa.usage.common.data.constants.OrangeHrmApiParameters.EMP_NUMBER;
import static io.cyborgcode.roa.usage.common.data.constants.OrangeHrmApiParameters.LEAVE_REQUEST_ID;
import static io.cyborgcode.roa.usage.common.data.constants.OrangeHrmApiParameters.LEAVE_TYPE_ID;
import static io.restassured.http.Method.DELETE;
import static io.restassured.http.Method.GET;
import static io.restassured.http.Method.POST;
import static io.restassured.http.Method.PUT;

import io.cyborgcode.roa.api.core.Endpoint;
import io.restassured.config.RedirectConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.http.Method;
import io.restassured.specification.RequestSpecification;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/** Declares the OrangeHRM login, fixture, calendar and leave operations used by the suite. */
public enum OrangeHrmEndpoints implements Endpoint<OrangeHrmEndpoints> {
    GET_LOGIN(GET, "/auth/login"),
    POST_LOGIN(POST, "/auth/validate"),
    POST_EMPLOYEE(POST, "/api/v2/pim/employees"),
    DELETE_EMPLOYEES(DELETE, "/api/v2/pim/employees"),
    POST_SUPERVISOR(POST, "/api/v2/pim/employees/{" + EMP_NUMBER + "}/supervisors"),
    DELETE_SUPERVISORS(DELETE, "/api/v2/pim/employees/{" + EMP_NUMBER + "}/supervisors"),
    POST_USER(POST, "/api/v2/admin/users"),
    DELETE_USERS(DELETE, "/api/v2/admin/users"),
    GET_LEAVE_PERIOD(GET, "/api/v2/leave/leave-period"),
    GET_LEAVE_PERIODS(GET, "/api/v2/leave/leave-periods"),
    GET_WORKWEEK(GET, "/api/v2/leave/workweek"),
    GET_HOLIDAYS(GET, "/api/v2/leave/holidays"),
    POST_LEAVE_TYPE(POST, "/api/v2/leave/leave-types"),
    DELETE_LEAVE_TYPES(DELETE, "/api/v2/leave/leave-types"),
    POST_ENTITLEMENT(POST, "/api/v2/leave/leave-entitlements"),
    DELETE_ENTITLEMENTS(DELETE, "/api/v2/leave/leave-entitlements"),
    GET_MY_LEAVE_REQUESTS(GET, "/api/v2/leave/leave-requests"),
    POST_LEAVE_REQUEST(POST, "/api/v2/leave/leave-requests"),
    PUT_MY_LEAVE_REQUEST(PUT, "/api/v2/leave/leave-requests/{" + LEAVE_REQUEST_ID + "}"),
    PUT_TEAM_LEAVE_REQUEST(PUT, "/api/v2/leave/employees/leave-requests/{" + LEAVE_REQUEST_ID + "}"),
    GET_LEAVE_BALANCE(GET, "/api/v2/leave/leave-balance/leave-type/{" + LEAVE_TYPE_ID + "}");

    private final Method method;
    private final String path;

    OrangeHrmEndpoints(Method method, String path) {
        this.method = method;
        this.path = path;
    }

    @Override
    public Method method() {
        return method;
    }

    @Override
    public String url() {
        return path;
    }

    @Override
    public OrangeHrmEndpoints enumImpl() {
        return this;
    }

    @Override
    public RequestSpecification defaultConfiguration() {
        RequestSpecification specification = Endpoint.super.defaultConfiguration();
        specification.config(RestAssuredConfig.config().redirect(RedirectConfig.redirectConfig().followRedirects(false)));
        specification.filter((request, response, chain) -> {
            // API parameter logging runs before the filter adds the site credentials.
            request.header("Authorization", siteAuthorization());
            return chain.next(request, response);
        });
        if (this == POST_LOGIN) {
            specification.contentType(ContentType.URLENC);
        }
        return specification;
    }

    private static String siteAuthorization() {
        String credentials = SITE_USER.requiredValue() + ":" + SITE_PASSWORD.requiredValue();
        return "Basic " + Base64.getEncoder().encodeToString(credentials.getBytes(StandardCharsets.UTF_8));
    }
}
