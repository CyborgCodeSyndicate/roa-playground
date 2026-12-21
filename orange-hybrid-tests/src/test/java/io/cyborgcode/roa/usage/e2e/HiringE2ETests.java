package io.cyborgcode.roa.usage.e2e;

import io.cyborgcode.roa.api.annotations.API;
import io.cyborgcode.roa.db.annotations.DB;
import io.cyborgcode.roa.framework.annotation.Craft;
import io.cyborgcode.roa.framework.annotation.Regression;
import io.cyborgcode.roa.framework.annotation.Ripper;
import io.cyborgcode.roa.framework.annotation.Smoke;
import io.cyborgcode.roa.framework.base.BaseQuest;
import io.cyborgcode.roa.framework.quest.Quest;
import io.cyborgcode.roa.ui.annotations.AuthenticateViaUi;
import io.cyborgcode.roa.ui.annotations.UI;
import io.cyborgcode.roa.usage.common.base.RequiresDatabase;
import io.cyborgcode.roa.usage.common.data.cleaner.DataCleaner;
import io.cyborgcode.roa.usage.common.data.creator.DataCreator;
import io.cyborgcode.roa.usage.db.queries.AppQueries.Params;
import io.cyborgcode.roa.usage.ui.authentication.AdminCredentials;
import io.cyborgcode.roa.usage.ui.authentication.AppUiLogin;
import io.cyborgcode.roa.usage.ui.model.Employee;
import io.cyborgcode.roa.validator.core.Assertion;
import io.qameta.allure.Description;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.cyborgcode.roa.api.validator.RestAssertionTarget.BODY;
import static io.cyborgcode.roa.api.validator.RestAssertionTarget.STATUS;
import static io.cyborgcode.roa.db.validator.DbAssertionTarget.NUMBER_ROWS;
import static io.cyborgcode.roa.db.validator.DbAssertionTarget.QUERY_RESULT;
import static io.cyborgcode.roa.usage.api.AppEndpoints.SEARCH_EMPLOYEES;
import static io.cyborgcode.roa.usage.api.extractors.ApiResponsesJsonPaths.LISTED_EMPLOYEE_FIRST_NAME;
import static io.cyborgcode.roa.usage.api.extractors.ApiResponsesJsonPaths.LISTED_EMPLOYEE_LAST_NAME;
import static io.cyborgcode.roa.usage.api.extractors.ApiResponsesJsonPaths.TOTAL;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_API;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_DB;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_EMPLOYEES;
import static io.cyborgcode.roa.usage.common.data.constants.Headers.COOKIE;
import static io.cyborgcode.roa.usage.common.data.constants.QueryParams.NAME_OR_ID;
import static io.cyborgcode.roa.usage.db.extractors.DbResponsesJsonPaths.EMPLOYEE_FIRST_NAME;
import static io.cyborgcode.roa.usage.db.extractors.DbResponsesJsonPaths.EMPLOYEE_LAST_NAME;
import static io.cyborgcode.roa.usage.db.extractors.DbResponsesJsonPaths.NUMBER_OF_ROWS;
import static io.cyborgcode.roa.usage.db.queries.AppQueries.QUERY_EMPLOYEE_BY_EMPLOYEE_ID;
import static io.cyborgcode.roa.usage.ui.authentication.SessionCookie.getSessionCookie;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;
import static org.apache.http.HttpStatus.SC_OK;

@UI
@API
@DB
@RequiresDatabase
@DisplayName("Hiring an employee")
class HiringE2ETests extends BaseQuest {

   private static final int FIRST = 0;

   @Test
   @Smoke
   @Regression
   @Description("A new hire added by HR can be found by Employee Id and is kept in the employee records")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = AppUiLogin.class)
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_EMPLOYEES})
   void newHire_add_foundAndKeptInRecords(Quest quest,
         @Craft(model = DataCreator.Data.EMPLOYEE) Employee employee) {
      quest
            .use(RING_OF_EMPLOYEES)
            .addEmployee(employee)
            .drop()
            .use(RING_OF_API)
            .requestAndValidate(
                  SEARCH_EMPLOYEES.withQueryParam(NAME_OR_ID, employee.getEmployeeId())
                        .withHeader(COOKIE, getSessionCookie()),
                  Assertion.builder().target(STATUS).type(IS).expected(SC_OK).build(),
                  Assertion.builder().target(BODY).key(TOTAL.getJsonPath()).type(IS).expected(1).soft(true).build(),
                  Assertion.builder().target(BODY).key(LISTED_EMPLOYEE_FIRST_NAME.getJsonPath(FIRST))
                        .type(IS).expected(employee.getFirstName()).soft(true).build(),
                  Assertion.builder().target(BODY).key(LISTED_EMPLOYEE_LAST_NAME.getJsonPath(FIRST))
                        .type(IS).expected(employee.getLastName()).soft(true).build())
            .drop()
            .use(RING_OF_DB)
            .queryAndValidate(QUERY_EMPLOYEE_BY_EMPLOYEE_ID.withParam(Params.EMPLOYEE_ID, employee.getEmployeeId()),
                  Assertion.builder()
                        .target(NUMBER_ROWS).key(NUMBER_OF_ROWS.getJsonPath())
                        .type(IS).expected(1)
                        .build(),
                  Assertion.builder()
                        .target(QUERY_RESULT).key(EMPLOYEE_FIRST_NAME.getJsonPath(FIRST))
                        .type(IS).expected(employee.getFirstName()).soft(true)
                        .build(),
                  Assertion.builder()
                        .target(QUERY_RESULT).key(EMPLOYEE_LAST_NAME.getJsonPath(FIRST))
                        .type(IS).expected(employee.getLastName()).soft(true)
                        .build())
            .complete();
   }

}
