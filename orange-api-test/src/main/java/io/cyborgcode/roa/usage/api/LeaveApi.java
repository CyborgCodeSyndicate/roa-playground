package io.cyborgcode.roa.usage.api;

import static io.cyborgcode.roa.api.storage.StorageKeysApi.API;
import static io.cyborgcode.roa.api.validator.RestAssertionTarget.BODY;
import static io.cyborgcode.roa.api.validator.RestAssertionTarget.STATUS;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.FROM_DATE;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.GET_LEAVE_BALANCE;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.GET_MY_LEAVE_REQUESTS;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.LEAVE_TYPE_ID;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.TO_DATE;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.AVAILABLE_BALANCE;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.FIRST_REQUEST_EMPLOYEE;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.FIRST_REQUEST_END;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.FIRST_REQUEST_PENDING_DAYS;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.FIRST_REQUEST_START;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.FIRST_REQUEST_STATUS_IDS;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.FIRST_REQUEST_TYPE;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.ID;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.TOTAL;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_API;
import static io.cyborgcode.roa.usage.common.data.LeaveCalendar.WORKING_DAYS;
import static io.cyborgcode.roa.usage.db.LeavePersistence.PENDING_APPROVAL;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;
import static org.apache.http.HttpStatus.SC_OK;

import io.cyborgcode.roa.api.core.Endpoint;
import io.cyborgcode.roa.framework.quest.SuperQuest;
import io.cyborgcode.roa.usage.common.assertions.LeaveDays;
import io.cyborgcode.roa.usage.common.data.LeaveCalendar;
import io.cyborgcode.roa.usage.common.data.LeaveScenario;
import io.cyborgcode.roa.validator.core.Assertion;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import java.util.List;
import org.junit.jupiter.api.Assertions;

/** Shared API checks for the owned employee's leave and balance. */
public final class LeaveApi {
    private LeaveApi() {
    }

    public static void validateBalance(SuperQuest quest, LeaveScenario scenario, int leaveTypeId, int expected) {
        quest.use(RING_OF_API).requestAndValidate(
                scenario.asEmployee(GET_LEAVE_BALANCE.withPathParam(LEAVE_TYPE_ID, leaveTypeId)), status(SC_OK));
        Response response = quest.getStorage().sub(API).get(GET_LEAVE_BALANCE, Response.class);
        LeaveDays.assertDays(expected, response.jsonPath().get(AVAILABLE_BALANCE.path()), "Employee's available leave balance");
    }

    public static void validateEmptyListing(SuperQuest quest, LeaveScenario scenario) {
        JsonPath myLeave = myLeave(quest, scenario);
        Assertions.assertEquals(0, myLeave.getInt(TOTAL.path()), "My Leave Requests has no owned requests");
        Assertions.assertTrue(myLeave.getList(ID.path()).isEmpty(), "My Leave Requests returns no owned IDs");
    }

    public static void validatePendingListing(SuperQuest quest, LeaveScenario scenario) {
        JsonPath myLeave = myLeave(quest, scenario);
        LeaveCalendar calendar = scenario.getCalendar();
        Assertions.assertAll("My Leave Requests retains one pending full-day request",
                () -> Assertions.assertEquals(1, myLeave.getInt(TOTAL.path()), "Exactly one owned request"),
                () -> Assertions.assertEquals(List.of(scenario.getRequestId()), myLeave.getList(ID.path(), Integer.class),
                        "Only the original ID"),
                () -> Assertions.assertEquals(scenario.getLeaveTypeId(), myLeave.getInt(FIRST_REQUEST_TYPE.path()), "List leave type"),
                () -> Assertions.assertEquals(scenario.getEmployeeNumber(), myLeave.getInt(FIRST_REQUEST_EMPLOYEE.path()), "List employee"),
                () -> Assertions.assertEquals(calendar.friday().toString(), myLeave.getString(FIRST_REQUEST_START.path()), "List first date"),
                () -> Assertions.assertEquals(calendar.monday().toString(), myLeave.getString(FIRST_REQUEST_END.path()), "List last date"),
                () -> Assertions.assertEquals(List.of(PENDING_APPROVAL),
                        myLeave.getList(FIRST_REQUEST_STATUS_IDS.path(), Integer.class), "Only Pending Approval is shown"),
                () -> LeaveDays.assertDays(WORKING_DAYS, myLeave.get(FIRST_REQUEST_PENDING_DAYS.path()), "Pending days"));
    }

    private static JsonPath myLeave(SuperQuest quest, LeaveScenario scenario) {
        LeaveCalendar calendar = scenario.getCalendar();
        Endpoint<OrangeHrmEndpoints> listing = GET_MY_LEAVE_REQUESTS.withQueryParam(LEAVE_TYPE_ID, scenario.getLeaveTypeId())
                .withQueryParam(FROM_DATE, calendar.periodStart().toString())
                .withQueryParam(TO_DATE, calendar.periodEnd().toString());
        quest.use(RING_OF_API).requestAndValidate(scenario.asEmployee(listing), status(SC_OK));
        return quest.getStorage().sub(API).get(GET_MY_LEAVE_REQUESTS, Response.class).jsonPath();
    }

    public static int positiveId(Response response, OrangeHrmFields field) {
        int id = response.jsonPath().getInt(field.path());
        Assertions.assertTrue(id > 0, "Response contains a positive identity at " + field.path());
        return id;
    }

    public static Assertion status(int expected) {
        return Assertion.builder().target(STATUS).type(IS).expected(expected).build();
    }

    public static Assertion field(OrangeHrmFields field, Object expected) {
        return Assertion.builder().target(BODY).key(field.path()).type(IS).expected(expected).build();
    }
}
