package io.cyborgcode.playground.ui;

import io.cyborgcode.playground.ui.authentication.OrangeUiLogin;
import io.cyborgcode.playground.ui.elements.Screens;
import io.cyborgcode.playground.ui.model.EmployeeRow;
import io.cyborgcode.playground.api.authentication.OrangeApiLogin;
import io.cyborgcode.playground.data.cleaner.DataCleaner;
import io.cyborgcode.playground.data.creator.DataCreator;
import io.cyborgcode.playground.data.creator.EmployeeFixture;
import io.cyborgcode.playground.data.test_data.AdminCredentials;
import io.cyborgcode.playground.preconditions.Preconditions;
import io.cyborgcode.roa.api.annotations.API;
import io.cyborgcode.roa.api.annotations.AuthenticateViaApi;
import io.cyborgcode.roa.framework.annotation.Journey;
import io.cyborgcode.roa.framework.annotation.JourneyData;
import io.cyborgcode.roa.framework.annotation.Regression;
import io.cyborgcode.roa.framework.annotation.Ripper;
import io.cyborgcode.roa.framework.base.BaseQuest;
import io.cyborgcode.roa.framework.quest.Quest;
import io.cyborgcode.roa.framework.quest.QuestHolder;
import io.cyborgcode.roa.ui.annotations.AuthenticateViaUi;
import io.cyborgcode.roa.ui.annotations.UI;
import io.cyborgcode.roa.ui.storage.StorageKeysUi;
import io.cyborgcode.roa.validator.core.Assertion;
import io.qameta.allure.Description;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.cyborgcode.playground.base.Rings.RING_OF_UI;
import static io.cyborgcode.playground.ui.elements.Tables.EMPLOYEES;
import static io.cyborgcode.playground.ui.elements.Tables.EMPLOYEE_ID;
import static io.cyborgcode.roa.ui.components.table.filters.FilterStrategy.SELECT_ONLY;
import static io.cyborgcode.roa.ui.components.table.sort.SortingStrategy.ASC;
import static io.cyborgcode.roa.ui.components.table.sort.SortingStrategy.DESC;
import static io.cyborgcode.roa.ui.validator.TableAssertionTypes.TABLE_DATA_MATCHES_EXPECTED;
import static io.cyborgcode.roa.ui.validator.UiTablesAssertionTarget.TABLE_VALUES;
import static org.junit.jupiter.api.Assertions.assertEquals;

@UI
@API
class EmployeeTableTest extends BaseQuest {
    @Test
    @Regression
    @Description("The PIM table orders both owned employees by ID and filters to the exact selected ID.")
    @AuthenticateViaUi(credentials = AdminCredentials.class, type = OrangeUiLogin.class, cacheCredentials = true)
    @AuthenticateViaApi(credentials = AdminCredentials.class, type = OrangeApiLogin.class, cacheCredentials = true)
    @Journey(value = Preconditions.Data.CREATE_EMPLOYEES, journeyData = @JourneyData(DataCreator.Data.EMPLOYEES))
    @Ripper(targets = DataCleaner.Data.OWNED_EMPLOYEES)
    void employeeTable_sortsAndFiltersOwnedRecords(Quest quest) {
        var pair = EmployeeFixture.owned(QuestHolder.get());
        String first = pair.first().employeeId();
        String second = pair.second().employeeId();
        List<String> ascending = List.of(first, second);
        List<String> descending = List.of(second, first);

        quest.use(RING_OF_UI).open(Screens.EMPLOYEES)
                .getTable().sortTable(EMPLOYEES, EMPLOYEE_ID, ASC)
                .awaitEmployeeIds(ascending, false)
                .getTable().readTable(EMPLOYEES, EMPLOYEE_ID)
                .validate(() -> assertOwnedOrder(ascending))
                .getTable().sortTable(EMPLOYEES, EMPLOYEE_ID, DESC)
                .awaitEmployeeIds(descending, false)
                .getTable().readTable(EMPLOYEES, EMPLOYEE_ID)
                .validate(() -> assertOwnedOrder(descending))
                .getTable().filterTable(EMPLOYEES, EMPLOYEE_ID, SELECT_ONLY, first)
                .awaitEmployeeIds(List.of(first), true)
                .getTable().readTable(EMPLOYEES, EMPLOYEE_ID)
                .getTable().validate(EMPLOYEES, Assertion.builder().target(TABLE_VALUES)
                        .type(TABLE_DATA_MATCHES_EXPECTED).expected(List.of(List.of(first))).build())
                .drop().complete();
    }

    private void assertOwnedOrder(List<String> expected) {
        List<?> rows = retrieve(StorageKeysUi.UI, EMPLOYEES, List.class);
        List<String> ids = rows.stream().map(EmployeeRow.class::cast).map(row -> row.getEmployeeId().getText())
                .filter(expected::contains).toList();
        assertEquals(expected, ids);
    }
}
