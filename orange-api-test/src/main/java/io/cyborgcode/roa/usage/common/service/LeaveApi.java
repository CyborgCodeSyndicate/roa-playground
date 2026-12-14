package io.cyborgcode.roa.usage.common.service;

import static io.cyborgcode.roa.api.storage.StorageKeysApi.API;
import static io.cyborgcode.roa.api.validator.RestAssertionTarget.BODY;
import static io.cyborgcode.roa.api.validator.RestAssertionTarget.STATUS;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_API;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;

import io.cyborgcode.roa.api.core.Endpoint;
import io.cyborgcode.roa.framework.quest.SuperQuest;
import io.cyborgcode.roa.usage.api.OrangeHrmEndpoints;
import io.cyborgcode.roa.usage.api.OrangeHrmFields;
import io.cyborgcode.roa.usage.api.authentication.OrangeHrmSession;
import io.cyborgcode.roa.validator.core.Assertion;
import io.restassured.response.Response;

record LeaveApi(SuperQuest quest, OrangeHrmSession session) {
    Response get(Endpoint<OrangeHrmEndpoints> endpoint, int status) {
        quest.use(RING_OF_API).requestAndValidate(forActor(endpoint), status(status));
        return response(endpoint);
    }

    Response send(Endpoint<OrangeHrmEndpoints> endpoint, Object body, Assertion... assertions) {
        quest.use(RING_OF_API).requestAndValidate(forActor(endpoint), body, assertions);
        return response(endpoint);
    }

    static Assertion status(int expected) {
        return Assertion.builder().target(STATUS).type(IS).expected(expected).build();
    }

    static Assertion field(OrangeHrmFields field, Object expected) {
        return Assertion.builder().target(BODY).type(IS).key(field.path()).expected(expected).build();
    }

    private Response response(Endpoint<OrangeHrmEndpoints> endpoint) {
        return quest.getStorage().sub(API).get(endpoint.enumImpl(), Response.class);
    }

    private Endpoint<OrangeHrmEndpoints> forActor(Endpoint<OrangeHrmEndpoints> endpoint) {
        return session == null ? endpoint : session.withSession(endpoint);
    }
}
