package io.cyborgcode.roa.usage.db;

import io.cyborgcode.roa.api.annotations.API;
import io.cyborgcode.roa.api.annotations.AuthenticateViaApi;
import io.cyborgcode.roa.db.annotations.DB;
import io.cyborgcode.roa.framework.annotation.Craft;
import io.cyborgcode.roa.framework.annotation.Regression;
import io.cyborgcode.roa.framework.annotation.Ripper;
import io.cyborgcode.roa.framework.base.BaseQuest;
import io.cyborgcode.roa.framework.quest.Quest;
import io.cyborgcode.roa.usage.api.authentication.AdminAuth;
import io.cyborgcode.roa.usage.api.authentication.AppAuth;
import io.cyborgcode.roa.usage.api.dto.request.CreateEmployeeDto;
import io.cyborgcode.roa.usage.common.base.RequiresDatabase;
import io.cyborgcode.roa.usage.common.data.cleaner.DataCleaner;
import io.cyborgcode.roa.usage.common.data.creator.DataCreator;
import io.cyborgcode.roa.usage.db.queries.AppQueries.Params;
import io.cyborgcode.roa.validator.core.Assertion;
import io.qameta.allure.Description;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.cyborgcode.roa.api.validator.RestAssertionTarget.STATUS;
import static io.cyborgcode.roa.db.validator.DbAssertionTarget.NUMBER_ROWS;
import static io.cyborgcode.roa.db.validator.DbAssertionTarget.QUERY_RESULT;
import static io.cyborgcode.roa.usage.api.AppEndpoints.CREATE_EMPLOYEE;
import static io.cyborgcode.roa.usage.api.extractors.StoredResponses.createdEmployee;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_API;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_DB;
import static io.cyborgcode.roa.usage.db.extractors.DbResponsesJsonPaths.EMPLOYEE_FIRST_NAME;
import static io.cyborgcode.roa.usage.db.extractors.DbResponsesJsonPaths.EMPLOYEE_LAST_NAME;
import static io.cyborgcode.roa.usage.db.extractors.DbResponsesJsonPaths.EMPLOYEE_NUMBER;
import static io.cyborgcode.roa.usage.db.extractors.DbResponsesJsonPaths.NUMBER_OF_ROWS;
import static io.cyborgcode.roa.usage.db.queries.AppQueries.QUERY_EMPLOYEE_BY_EMPLOYEE_ID;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;
import static org.apache.http.HttpStatus.SC_OK;

@API
@DB
@RequiresDatabase
@DisplayName("Employee records")
class EmployeeDbTests extends BaseQuest {

   private static final int FIRST_ROW = 0;

   @Test
   @Regression
   @Description("A newly added employee is kept in the employee records with the name and Employee Id entered")
   @AuthenticateViaApi(credentials = AdminAuth.class, type = AppAuth.class)
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_EMPLOYEES})
   void employee_add_keptInEmployeeRecords(Quest quest,
         @Craft(model = DataCreator.Data.EMPLOYEE_REQUEST) CreateEmployeeDto employee) {
      quest
            .use(RING_OF_API)
            .requestAndValidate(
                  CREATE_EMPLOYEE,
                  employee,
                  Assertion.builder().target(STATUS).type(IS).expected(SC_OK).build())
            .drop()
            .use(RING_OF_DB)
            .queryAndValidate(QUERY_EMPLOYEE_BY_EMPLOYEE_ID.withParam(Params.EMPLOYEE_ID, employee.getEmployeeId()),
                  Assertion.builder()
                        .target(NUMBER_ROWS).key(NUMBER_OF_ROWS.getJsonPath())
                        .type(IS).expected(1)
                        .build(),
                  Assertion.builder()
                        .target(QUERY_RESULT).key(EMPLOYEE_NUMBER.getJsonPath(FIRST_ROW))
                        .type(IS).expected(createdEmployee().getEmpNumber()).soft(true)
                        .build(),
                  Assertion.builder()
                        .target(QUERY_RESULT).key(EMPLOYEE_FIRST_NAME.getJsonPath(FIRST_ROW))
                        .type(IS).expected(employee.getFirstName()).soft(true)
                        .build(),
                  Assertion.builder()
                        .target(QUERY_RESULT).key(EMPLOYEE_LAST_NAME.getJsonPath(FIRST_ROW))
                        .type(IS).expected(employee.getLastName()).soft(true)
                        .build())
            .complete();
   }

}
