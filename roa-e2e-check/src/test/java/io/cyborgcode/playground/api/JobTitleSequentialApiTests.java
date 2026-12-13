package io.cyborgcode.playground.api;

import io.cyborgcode.playground.api.authentication.AdminAuth;
import io.cyborgcode.playground.api.authentication.AppAuth;
import io.cyborgcode.playground.api.dto.request.CreateJobTitleDto;
import io.cyborgcode.playground.api.dto.request.IdsDto;
import io.cyborgcode.playground.data.creator.DataCreatorFunctions;
import io.cyborgcode.playground.data.test_data.Data;
import io.cyborgcode.roa.api.annotations.API;
import io.cyborgcode.roa.api.annotations.AuthenticateViaApi;
import io.cyborgcode.roa.api.service.RestService;
import io.cyborgcode.roa.api.service.fluent.RestServiceFluent;
import io.cyborgcode.roa.framework.annotation.Regression;
import io.cyborgcode.roa.framework.base.BaseQuestSequential;
import io.cyborgcode.roa.framework.base.Services;
import io.cyborgcode.roa.framework.quest.Quest;
import io.cyborgcode.roa.validator.core.Assertion;
import io.qameta.allure.Description;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;

import java.util.List;
import java.util.regex.Pattern;

import static io.cyborgcode.playground.api.AppEndpoints.CREATE_JOB_TITLE;
import static io.cyborgcode.playground.api.AppEndpoints.DELETE_JOB_TITLES;
import static io.cyborgcode.playground.api.AppEndpoints.GET_JOB_TITLES;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.ERROR_INVALID_PARAMETERS;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.JOB_TITLE_DESCRIPTION_BY_TITLE;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.JOB_TITLE_ID;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.JOB_TITLE_TITLES;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.JOB_TITLE_TITLE_BY_ID;
import static io.cyborgcode.playground.base.Rings.RING_OF_API;
import static io.cyborgcode.playground.data.constants.AssertionMessages.SHARED_JOB_TITLE_CREATED;
import static io.cyborgcode.playground.data.constants.AssertionMessages.SHARED_JOB_TITLE_DELETED;
import static io.cyborgcode.playground.data.constants.QueryParams.ALL_RECORDS;
import static io.cyborgcode.playground.data.constants.QueryParams.LIMIT;
import static io.cyborgcode.playground.data.constants.TestConstants.Api.JOB_TITLE_PATTERN;
import static io.cyborgcode.playground.data.constants.TestConstants.Api.TITLE_FIELD;
import static io.cyborgcode.playground.data.constants.TestConstants.Tags.SHARED;
import static io.cyborgcode.roa.api.validator.RestAssertionTarget.BODY;
import static io.cyborgcode.roa.api.validator.RestAssertionTarget.STATUS;
import static io.cyborgcode.roa.validator.core.AssertionTypes.CONTAINS_ALL;
import static io.cyborgcode.roa.validator.core.AssertionTypes.CONTAINS_ANY;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;
import static io.cyborgcode.roa.validator.core.AssertionTypes.MATCHES_REGEX;
import static org.apache.http.HttpStatus.SC_OK;
import static org.apache.http.HttpStatus.SC_UNPROCESSABLE_ENTITY;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Admin job title API tests that share one job title, created once for the class.
 *
 * <p>The class extends {@link BaseQuestSequential}: {@code beforeAll(Services)} and
 * {@code afterAll(Services)} run once around all tests and reach the API ring's {@link RestService}
 * through {@link Services}, outside any quest. Here they create the shared job title and delete it
 * again, so the tests only read it. {@code @Execution(SAME_THREAD)} keeps the tests of the class on one
 * thread, while other classes still run in parallel.
 *
 * <p>A class-level fixture suits data many tests read but none change; test-owned data belongs in a
 * precondition with a {@code @Ripper}, as in {@code JobTitleApiTests}.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@API
@Execution(ExecutionMode.SAME_THREAD)
@DisplayName("Admin job title API with a job title shared by the class")
class JobTitleSequentialApiTests extends BaseQuestSequential {

   private CreateJobTitleDto sharedJobTitle;
   private int sharedJobTitleId;

   @Override
   protected void beforeAll(Services services) {
      RestService api = authenticatedApi(services);
      sharedJobTitle = DataCreatorFunctions.createJobTitleRequest();
      Response created = api.request(CREATE_JOB_TITLE, sharedJobTitle);
      assertEquals(SC_OK, created.statusCode(), SHARED_JOB_TITLE_CREATED);
      sharedJobTitleId = created.jsonPath().getInt(JOB_TITLE_ID.getJsonPath());
   }

   @Test
   @Tag(SHARED)
   @Regression
   @Description("The job title created once for the class is listed with its title and description")
   @AuthenticateViaApi(credentials = AdminAuth.class, type = AppAuth.class)
   void sharedJobTitle_listedWithTitleAndDescription(Quest quest) {
      quest
            .use(RING_OF_API)
            .requestAndValidate(
                  GET_JOB_TITLES.withQueryParam(LIMIT, ALL_RECORDS),
                  Assertion.builder().target(STATUS).type(IS).expected(SC_OK).build(),
                  Assertion.builder().target(BODY).key(JOB_TITLE_TITLES.getJsonPath())
                        .type(CONTAINS_ANY).expected(List.of(sharedJobTitle.getTitle())).soft(true).build(),
                  Assertion.builder().target(BODY).key(JOB_TITLE_DESCRIPTION_BY_TITLE.getJsonPath(sharedJobTitle.getTitle()))
                        .type(IS).expected(sharedJobTitle.getDescription()).soft(true).build())
            .complete();
   }

   @Test
   @Regression
   @Description("The shared job title keeps the configured name followed by its unique number")
   @AuthenticateViaApi(credentials = AdminAuth.class, type = AppAuth.class)
   void sharedJobTitle_titleKeepsConfiguredNameAndNumber(Quest quest) {
      quest
            .use(RING_OF_API)
            .requestAndValidate(
                  GET_JOB_TITLES.withQueryParam(LIMIT, ALL_RECORDS),
                  Assertion.builder().target(STATUS).type(IS).expected(SC_OK).build(),
                  Assertion.builder().target(BODY).key(JOB_TITLE_TITLE_BY_ID.getJsonPath(sharedJobTitleId))
                        .type(MATCHES_REGEX)
                        .expected(String.format(JOB_TITLE_PATTERN, Pattern.quote(Data.testData().jobTitleName())))
                        .soft(true).build())
            .complete();
   }

   @Test
   @Regression
   @Description("A second job title with the shared job title's title is rejected with 422 naming the title")
   @AuthenticateViaApi(credentials = AdminAuth.class, type = AppAuth.class)
   void sharedJobTitle_sameTitleAgain_isRejected(Quest quest) {
      quest
            .use(RING_OF_API)
            .requestAndValidate(
                  CREATE_JOB_TITLE,
                  sharedJobTitle,
                  Assertion.builder().target(STATUS).type(IS).expected(SC_UNPROCESSABLE_ENTITY).build(),
                  Assertion.builder().target(BODY).key(ERROR_INVALID_PARAMETERS.getJsonPath())
                        .type(CONTAINS_ALL).expected(List.of(TITLE_FIELD)).soft(true).build())
            .complete();
   }

   @Override
   protected void afterAll(Services services) {
      Response deleted = authenticatedApi(services).request(DELETE_JOB_TITLES, IdsDto.of(sharedJobTitleId));
      assertEquals(SC_OK, deleted.statusCode(), SHARED_JOB_TITLE_DELETED);
   }

   private static RestService authenticatedApi(Services services) {
      RestService api = services.service(RestServiceFluent.class, RestService.class);
      api.authenticate(Data.testData().username(), Data.testData().password(), AppAuth.class);
      return api;
   }

}
