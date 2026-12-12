package io.cyborgcode.playground.api;

import io.cyborgcode.playground.api.authentication.AdminAuth;
import io.cyborgcode.playground.api.authentication.AppAuth;
import io.cyborgcode.playground.api.dto.request.CreateEmployeeDto;
import io.cyborgcode.playground.api.dto.request.IdsDto;
import io.cyborgcode.playground.api.dto.request.PersonalDetailsDto;
import io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths;
import io.cyborgcode.playground.base.RequiresDatabase;
import io.cyborgcode.playground.data.cleaner.DataCleaner;
import io.cyborgcode.playground.data.creator.DataCreator;
import io.cyborgcode.playground.db.extractors.DbResponsesJsonPaths;
import io.cyborgcode.playground.db.queries.AppQueries.Params;
import io.cyborgcode.roa.api.annotations.API;
import io.cyborgcode.roa.api.annotations.AuthenticateViaApi;
import io.cyborgcode.roa.db.annotations.DB;
import io.cyborgcode.roa.framework.annotation.Craft;
import io.cyborgcode.roa.framework.annotation.Journey;
import io.cyborgcode.roa.framework.annotation.JourneyData;
import io.cyborgcode.roa.framework.annotation.Regression;
import io.cyborgcode.roa.framework.annotation.Ripper;
import io.cyborgcode.roa.framework.annotation.Smoke;
import io.cyborgcode.roa.framework.base.BaseQuest;
import io.cyborgcode.roa.framework.parameters.Late;
import io.cyborgcode.roa.framework.quest.Quest;
import io.cyborgcode.roa.validator.core.Assertion;
import io.qameta.allure.Description;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.cyborgcode.playground.api.AppEndpoints.CREATE_EMPLOYEE;
import static io.cyborgcode.playground.api.AppEndpoints.DELETE_EMPLOYEES;
import static io.cyborgcode.playground.api.AppEndpoints.UPDATE_PERSONAL_DETAILS;
import static io.cyborgcode.playground.api.extractors.StoredResponses.createdEmployee;
import static io.cyborgcode.playground.base.Rings.RING_OF_API;
import static io.cyborgcode.playground.base.Rings.RING_OF_DB;
import static io.cyborgcode.playground.data.constants.PathVariables.EMP_NUMBER;
import static io.cyborgcode.playground.db.extractors.DbResponsesJsonPaths.EMPLOYEE_FIRST_NAME;
import static io.cyborgcode.playground.db.extractors.DbResponsesJsonPaths.EMPLOYEE_LAST_NAME;
import static io.cyborgcode.playground.db.extractors.DbResponsesJsonPaths.EMPLOYEE_NUMBER;
import static io.cyborgcode.playground.db.extractors.DbResponsesJsonPaths.NUMBER_OF_ROWS;
import static io.cyborgcode.playground.db.queries.AppQueries.QUERY_EMPLOYEE_BY_EMPLOYEE_ID;
import static io.cyborgcode.playground.preconditions.Preconditions.Data.EMPLOYEE_API_PRECONDITION;
import static io.cyborgcode.roa.api.validator.RestAssertionTarget.BODY;
import static io.cyborgcode.roa.api.validator.RestAssertionTarget.STATUS;
import static io.cyborgcode.roa.db.validator.DbAssertionTarget.NUMBER_ROWS;
import static io.cyborgcode.roa.db.validator.DbAssertionTarget.QUERY_RESULT;
import static io.cyborgcode.roa.framework.storage.StorageKeysTest.PRE_ARGUMENTS;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;
import static org.apache.http.HttpStatus.SC_OK;

/**
 * PIM employee REST API tests checked in the database.
 *
 * <p>Each test changes an employee through the API ({@code RING_OF_API}) and then checks the
 * {@code hs_hr_employee} row with {@code RING_OF_DB}. The {@code empNumber} the API assigned is read
 * from the stored {@code CREATE_EMPLOYEE} response ({@code StoredResponses.createdEmployee()}).
 *
 * <p>The database is reached through an SSH tunnel; see {@link RequiresDatabase}.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@API
@DB
@RequiresDatabase
@DisplayName("PIM employee API checked in the database")
class EmployeeApiDbTests extends BaseQuest {

   private static final int FIRST_ROW = 0;

   @Test
   @Smoke
   @Regression
   @Description("An employee added through the API is stored in hs_hr_employee under the returned empNumber")
   @AuthenticateViaApi(credentials = AdminAuth.class, type = AppAuth.class)
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_EMPLOYEES})
   void createEmployee_viaApi_storedInEmployeeTable(Quest quest,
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

   @Test
   @Regression
   @Description("Other Id and Driver's License Number updated through the API are stored in hs_hr_employee")
   @AuthenticateViaApi(credentials = AdminAuth.class, type = AppAuth.class)
   @Journey(value = EMPLOYEE_API_PRECONDITION, journeyData = {@JourneyData(DataCreator.Data.EMPLOYEE_REQUEST)})
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_EMPLOYEES})
   void personalDetails_updateViaApi_storedInDatabase(Quest quest,
         @Craft(model = DataCreator.Data.PERSONAL_DETAILS_REQUEST) Late<PersonalDetailsDto> details) {
      PersonalDetailsDto changes = details.create();
      quest
            .use(RING_OF_API)
            .requestAndValidate(
                  UPDATE_PERSONAL_DETAILS.withPathParam(EMP_NUMBER, createdEmployee().getEmpNumber()),
                  changes,
                  Assertion.builder().target(STATUS).type(IS).expected(SC_OK).build(),
                  Assertion.builder().target(BODY).key(ApiResponsesJsonPaths.EMPLOYEE_OTHER_ID.getJsonPath())
                        .type(IS).expected(changes.getOtherId()).soft(true).build(),
                  Assertion.builder().target(BODY).key(ApiResponsesJsonPaths.EMPLOYEE_LICENSE_NUMBER.getJsonPath())
                        .type(IS).expected(changes.getDrivingLicenseNo()).soft(true).build())
            .drop()
            .use(RING_OF_DB)
            .queryAndValidate(QUERY_EMPLOYEE_BY_EMPLOYEE_ID.withParam(Params.EMPLOYEE_ID, changes.getEmployeeId()),
                  Assertion.builder()
                        .target(QUERY_RESULT).key(DbResponsesJsonPaths.EMPLOYEE_OTHER_ID.getJsonPath(FIRST_ROW))
                        .type(IS).expected(changes.getOtherId()).soft(true)
                        .build(),
                  Assertion.builder()
                        .target(QUERY_RESULT).key(DbResponsesJsonPaths.EMPLOYEE_LICENSE_NUMBER.getJsonPath(FIRST_ROW))
                        .type(IS).expected(changes.getDrivingLicenseNo()).soft(true)
                        .build())
            .complete();
   }

   @Test
   @Regression
   @Description("An employee deleted through the API no longer has a row in hs_hr_employee")
   @AuthenticateViaApi(credentials = AdminAuth.class, type = AppAuth.class)
   @Journey(value = EMPLOYEE_API_PRECONDITION, journeyData = {@JourneyData(DataCreator.Data.EMPLOYEE_REQUEST)})
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_EMPLOYEES})
   void deleteEmployee_viaApi_removedFromDatabase(Quest quest) {
      CreateEmployeeDto employee = retrieve(PRE_ARGUMENTS, DataCreator.EMPLOYEE_REQUEST, CreateEmployeeDto.class);
      quest
            .use(RING_OF_API)
            .requestAndValidate(
                  DELETE_EMPLOYEES,
                  IdsDto.of(createdEmployee().getEmpNumber()),
                  Assertion.builder().target(STATUS).type(IS).expected(SC_OK).build())
            .drop()
            .use(RING_OF_DB)
            .queryAndValidate(QUERY_EMPLOYEE_BY_EMPLOYEE_ID.withParam(Params.EMPLOYEE_ID, employee.getEmployeeId()),
                  Assertion.builder()
                        .target(NUMBER_ROWS).key(NUMBER_OF_ROWS.getJsonPath())
                        .type(IS).expected(0)
                        .build())
            .complete();
   }

}
