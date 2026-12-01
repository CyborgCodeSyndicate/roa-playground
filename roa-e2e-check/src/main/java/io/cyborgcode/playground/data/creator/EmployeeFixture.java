package io.cyborgcode.playground.data.creator;

import io.cyborgcode.playground.api.dto.EmployeePair;
import io.cyborgcode.roa.api.storage.StorageKeysApi;
import io.cyborgcode.roa.framework.quest.SuperQuest;
import io.restassured.response.Response;

import java.util.List;
import java.util.Map;

import static io.cyborgcode.playground.api.ApiAssertions.status;
import static io.cyborgcode.playground.api.AppEndpoints.*;
import static io.cyborgcode.playground.api.ResponsePaths.ITEM_EMPLOYEE_NUMBERS;
import static io.cyborgcode.playground.base.Rings.RING_OF_API;
import static org.apache.http.HttpStatus.SC_OK;
import static org.junit.jupiter.api.Assertions.assertTrue;

public final class EmployeeFixture {
    private enum State {
        PAIR
    }

    private EmployeeFixture() {
    }

    public static void create(SuperQuest quest, EmployeePair pair) {
        quest.getStorage().put(State.PAIR, pair);
        var api = quest.use(RING_OF_API);
        for (EmployeePair.Employee employee : pair.employees()) {
            api.requestAndValidate(CREATE_EMPLOYEE, employee, status(SC_OK));
        }
    }

    public static EmployeePair owned(SuperQuest quest) {
        return quest.getStorage().get(State.PAIR, EmployeePair.class);
    }

    public static void clean(SuperQuest quest) {
        EmployeePair pair = owned(quest);
        if (pair == null) {
            return;
        }
        var api = quest.use(RING_OF_API);
        for (EmployeePair.Employee employee : pair.employees()) {
            var matching = LIST_EMPLOYEES.withQueryParam(EMPLOYEE_ID, employee.employeeId());
            api.requestAndValidate(matching, status(SC_OK));
            List<Integer> ids = matchingIds(quest);
            if (!ids.isEmpty()) {
                api.requestAndValidate(DELETE_EMPLOYEES, Map.of("ids", ids), status(SC_OK))
                        .requestAndValidate(matching, status(SC_OK));
                assertTrue(matchingIds(quest).isEmpty(), "The owned employee survived cleanup.");
            }
        }
    }

    private static List<Integer> matchingIds(SuperQuest quest) {
        return quest.getStorage().sub(StorageKeysApi.API).get(LIST_EMPLOYEES, Response.class)
                .jsonPath().getList(ITEM_EMPLOYEE_NUMBERS.path(), Integer.class);
    }
}
