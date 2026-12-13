package io.cyborgcode.playground.api;

import io.cyborgcode.playground.api.authentication.AdminAuth;
import io.cyborgcode.playground.api.authentication.AppAuth;
import io.cyborgcode.playground.api.dto.request.CreateSystemUserDto;
import io.cyborgcode.playground.api.dto.response.SystemUserDto;
import io.cyborgcode.playground.api.dto.response.SystemUserListDto;
import io.cyborgcode.playground.data.cleaner.DataCleaner;
import io.cyborgcode.playground.data.creator.DataCreator;
import io.cyborgcode.playground.data.test_data.Data;
import io.cyborgcode.roa.api.annotations.API;
import io.cyborgcode.roa.api.annotations.AuthenticateViaApi;
import io.cyborgcode.roa.api.storage.StorageKeysApi;
import io.cyborgcode.roa.framework.annotation.Craft;
import io.cyborgcode.roa.framework.annotation.Journey;
import io.cyborgcode.roa.framework.annotation.JourneyData;
import io.cyborgcode.roa.framework.annotation.Regression;
import io.cyborgcode.roa.framework.annotation.Ripper;
import io.cyborgcode.roa.framework.base.BaseQuest;
import io.cyborgcode.roa.framework.parameters.Late;
import io.cyborgcode.roa.framework.quest.Quest;
import io.cyborgcode.roa.validator.core.Assertion;
import io.qameta.allure.Description;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.cyborgcode.playground.api.AppEndpoints.CREATE_SYSTEM_USER;
import static io.cyborgcode.playground.api.AppEndpoints.GET_PERSONAL_DETAILS;
import static io.cyborgcode.playground.api.AppEndpoints.SEARCH_SYSTEM_USERS;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.EMPLOYEE_NUMBER;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.ERROR_INVALID_PARAMETERS;
import static io.cyborgcode.playground.base.Rings.RING_OF_API;
import static io.cyborgcode.playground.data.constants.PathVariables.EMP_NUMBER;
import static io.cyborgcode.playground.data.constants.QueryParams.USERNAME;
import static io.cyborgcode.playground.data.constants.TestConstants.Api.PASSWORD_FIELD;
import static io.cyborgcode.playground.data.constants.TestConstants.Roles.ESS;
import static io.cyborgcode.playground.data.constants.TestConstants.Tags.SHARED;
import static io.cyborgcode.playground.preconditions.Preconditions.Data.EMPLOYEE_API_PRECONDITION;
import static io.cyborgcode.playground.preconditions.Preconditions.Data.SYSTEM_USER_API_PRECONDITION;
import static io.cyborgcode.roa.api.validator.RestAssertionTarget.BODY;
import static io.cyborgcode.roa.api.validator.RestAssertionTarget.STATUS;
import static io.cyborgcode.roa.framework.storage.StorageKeysTest.PRE_ARGUMENTS;
import static io.cyborgcode.roa.validator.core.AssertionTypes.CONTAINS_ALL;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;
import static org.apache.http.HttpStatus.SC_FORBIDDEN;
import static org.apache.http.HttpStatus.SC_OK;
import static org.apache.http.HttpStatus.SC_UNPROCESSABLE_ENTITY;

/**
 * Admin system user REST API tests, without a browser.
 *
 * <p>Besides assertion builders they show reading a stored response as a DTO and checking it with soft
 * assertions, chaining two preconditions (an employee, then a user for it), and switching the
 * quest's session to another user with {@code RING_OF_API.authenticate(...)}.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@API
@DisplayName("Admin system user API")
class SystemUserApiTests extends BaseQuest {

   private static final int FIRST = 0;

   @Test
   @Regression
   @Description("Searching users by the seeded username returns that enabled ESS user and its employee")
   @AuthenticateViaApi(credentials = AdminAuth.class, type = AppAuth.class)
   void searchSystemUsers_bySeedUsername_returnsLinkedEmployee(Quest quest) {
      quest
            .use(RING_OF_API)
            .request(SEARCH_SYSTEM_USERS.withQueryParam(USERNAME, Data.testData().seedUserUsername()))
            .validate(softAssertions -> {
               SystemUserListDto users = retrieve(StorageKeysApi.API, SEARCH_SYSTEM_USERS, Response.class)
                     .as(SystemUserListDto.class);
               softAssertions.assertThat(users.getMeta().getTotal()).isEqualTo(1);
               SystemUserDto user = users.getData().get(FIRST);
               softAssertions.assertThat(user.getUserName()).isEqualTo(Data.testData().seedUserUsername());
               softAssertions.assertThat(user.getEmployee().getFirstName() + " " + user.getEmployee().getLastName())
                     .isEqualTo(Data.testData().seedUserEmployeeName());
               softAssertions.assertThat(user.getUserRole().getName()).isEqualTo(ESS);
               softAssertions.assertThat(user.getStatus()).isTrue();
               softAssertions.assertThat(user.getDeleted()).isFalse();
            })
            .complete();
   }

   @Test
   @Regression
   @Description("A user whose password is too weak is rejected with 422 naming the password parameter")
   @AuthenticateViaApi(credentials = AdminAuth.class, type = AppAuth.class)
   @Journey(value = EMPLOYEE_API_PRECONDITION, journeyData = {@JourneyData(DataCreator.Data.EMPLOYEE_REQUEST)})
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_EMPLOYEES})
   void createSystemUser_weakPassword_isRejected(Quest quest,
         @Craft(model = DataCreator.Data.WEAK_PASSWORD_USER_REQUEST) Late<CreateSystemUserDto> user) {
      quest
            .use(RING_OF_API)
            .requestAndValidate(
                  CREATE_SYSTEM_USER,
                  user.create(),
                  Assertion.builder().target(STATUS).type(IS).expected(SC_UNPROCESSABLE_ENTITY).build(),
                  Assertion.builder().target(BODY).key(ERROR_INVALID_PARAMETERS.getJsonPath())
                        .type(CONTAINS_ALL).expected(List.of(PASSWORD_FIELD)).soft(true).build())
            .complete();
   }

   @Test
   @Tag(SHARED)
   @Regression
   @Description("An ESS user can read its own personal details but gets 403 from the admin user list")
   @AuthenticateViaApi(credentials = AdminAuth.class, type = AppAuth.class)
   @Journey(value = EMPLOYEE_API_PRECONDITION, journeyData = {@JourneyData(DataCreator.Data.EMPLOYEE_REQUEST)}, order = 1)
   @Journey(value = SYSTEM_USER_API_PRECONDITION, journeyData = {@JourneyData(DataCreator.Data.SYSTEM_USER_REQUEST)}, order = 2)
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_USERS, DataCleaner.Data.DELETE_CREATED_EMPLOYEES})
   void essUser_adminUserList_isForbidden(Quest quest) {
      CreateSystemUserDto user = retrieve(PRE_ARGUMENTS, DataCreator.SYSTEM_USER_REQUEST, CreateSystemUserDto.class);
      quest
            .use(RING_OF_API)
            .authenticate(user.getUsername(), user.getPassword(), AppAuth.class)
            .requestAndValidate(
                  GET_PERSONAL_DETAILS.withPathParam(EMP_NUMBER, user.getEmpNumber()),
                  Assertion.builder().target(STATUS).type(IS).expected(SC_OK).build(),
                  Assertion.builder().target(BODY).key(EMPLOYEE_NUMBER.getJsonPath())
                        .type(IS).expected(user.getEmpNumber()).soft(true).build())
            .requestAndValidate(
                  SEARCH_SYSTEM_USERS,
                  Assertion.builder().target(STATUS).type(IS).expected(SC_FORBIDDEN).build())
            .complete();
   }

}
