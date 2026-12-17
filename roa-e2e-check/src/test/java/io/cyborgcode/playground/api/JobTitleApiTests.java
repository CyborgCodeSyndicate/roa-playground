package io.cyborgcode.playground.api;

import io.cyborgcode.playground.api.authentication.AdminAuth;
import io.cyborgcode.playground.api.authentication.AppAuth;
import io.cyborgcode.playground.api.dto.request.CreateJobTitleDto;
import io.cyborgcode.playground.api.dto.request.IdsDto;
import io.cyborgcode.playground.data.cleaner.DataCleaner;
import io.cyborgcode.playground.data.creator.DataCreator;
import io.cyborgcode.roa.api.annotations.API;
import io.cyborgcode.roa.api.annotations.AuthenticateViaApi;
import io.cyborgcode.roa.framework.annotation.Craft;
import io.cyborgcode.roa.framework.annotation.Journey;
import io.cyborgcode.roa.framework.annotation.JourneyData;
import io.cyborgcode.roa.framework.annotation.Regression;
import io.cyborgcode.roa.framework.annotation.Ripper;
import io.cyborgcode.roa.framework.annotation.Smoke;
import io.cyborgcode.roa.framework.base.BaseQuest;
import io.cyborgcode.roa.framework.quest.Quest;
import io.cyborgcode.roa.validator.core.Assertion;
import io.qameta.allure.Description;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.cyborgcode.playground.api.AppEndpoints.CREATE_JOB_TITLE;
import static io.cyborgcode.playground.api.AppEndpoints.DELETE_JOB_TITLES;
import static io.cyborgcode.playground.api.AppEndpoints.GET_JOB_TITLES;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.ERROR_INVALID_PARAMETERS;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.ERROR_MESSAGE;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.JOB_TITLE_DESCRIPTION_BY_TITLE;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.JOB_TITLE_ID;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.JOB_TITLE_TITLES;
import static io.cyborgcode.playground.api.retry.ApiRetryConditions.jobTitleNotListed;
import static io.cyborgcode.playground.base.Rings.RING_OF_API;
import static io.cyborgcode.playground.data.constants.AssertionMessages.JOB_TITLE_DELETE_ACCEPTED;
import static io.cyborgcode.playground.data.constants.QueryParams.ALL_RECORDS;
import static io.cyborgcode.playground.data.constants.QueryParams.LIMIT;
import static io.cyborgcode.playground.data.constants.TestConstants.Api.INVALID_PARAMETER;
import static io.cyborgcode.playground.data.constants.TestConstants.Api.TITLE_FIELD;
import static io.cyborgcode.playground.data.constants.TestConstants.Retry.RETRY_INTERVAL;
import static io.cyborgcode.playground.data.constants.TestConstants.Retry.RETRY_TIMEOUT;
import static io.cyborgcode.playground.data.constants.TestConstants.Tags.SHARED;
import static io.cyborgcode.playground.preconditions.Preconditions.Data.JOB_TITLE_API_PRECONDITION;
import static io.cyborgcode.playground.validator.AppAssertionTypes.CONTAINS_ONCE;
import static io.cyborgcode.roa.api.storage.DataExtractorsApi.responseBodyExtraction;
import static io.cyborgcode.roa.api.storage.DataExtractorsApi.statusExtraction;
import static io.cyborgcode.roa.api.validator.RestAssertionTarget.BODY;
import static io.cyborgcode.roa.api.validator.RestAssertionTarget.STATUS;
import static io.cyborgcode.roa.framework.storage.StorageKeysTest.PRE_ARGUMENTS;
import static io.cyborgcode.roa.validator.core.AssertionTypes.CONTAINS_ALL;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;
import static io.cyborgcode.roa.validator.core.AssertionTypes.NOT_NULL;
import static org.apache.http.HttpStatus.SC_OK;
import static org.apache.http.HttpStatus.SC_UNPROCESSABLE_ENTITY;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Admin job title REST API tests, without a browser.
 *
 * <p>A job title is created by the test or by {@code JOB_TITLE_API_PRECONDITION} and removed by the
 * {@code DELETE_CREATED_JOB_TITLES} ripper, which finds it by its unique title.
 *
 * <p>The delete test reads the stored responses with ROA's built-in {@code DataExtractorsApi}
 * ({@code responseBodyExtraction}, {@code statusExtraction}) and waits with a project-defined
 * {@code RetryConditionImpl} from {@code ApiRetryConditions}.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@API
@DisplayName("Admin job title API")
class JobTitleApiTests extends BaseQuest {

   @Test
   @Regression
   @Description("POST /admin/job-titles adds the job title and the job title list returns it with its description")
   @AuthenticateViaApi(credentials = AdminAuth.class, type = AppAuth.class)
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_JOB_TITLES})
   void createJobTitle_validPayload_listedWithDescription(Quest quest,
         @Craft(model = DataCreator.Data.JOB_TITLE_REQUEST) CreateJobTitleDto jobTitle) {
      quest
            .use(RING_OF_API)
            .requestAndValidate(
                  CREATE_JOB_TITLE,
                  jobTitle,
                  Assertion.builder().target(STATUS).type(IS).expected(SC_OK).build(),
                  Assertion.builder().target(BODY).key(JOB_TITLE_ID.getJsonPath())
                        .type(NOT_NULL).expected(true).soft(true).build(),
                  Assertion.builder().target(BODY).key(JOB_TITLE_TITLES.getJsonPath())
                        .type(IS).expected(jobTitle.getTitle()).soft(true).build())
            .requestAndValidate(
                  GET_JOB_TITLES.withQueryParam(LIMIT, ALL_RECORDS),
                  Assertion.builder().target(STATUS).type(IS).expected(SC_OK).build(),
                  Assertion.builder().target(BODY).key(JOB_TITLE_TITLES.getJsonPath())
                        .type(CONTAINS_ALL).expected(List.of(jobTitle.getTitle())).soft(true).build(),
                  Assertion.builder().target(BODY).key(JOB_TITLE_DESCRIPTION_BY_TITLE.getJsonPath(jobTitle.getTitle()))
                        .type(IS).expected(jobTitle.getDescription()).soft(true).build())
            .complete();
   }

   @Test
   @Regression
   @Description("Adding a job title whose title already exists is rejected with 422 naming the title parameter "
         + "and the list keeps the title only once")
   @AuthenticateViaApi(credentials = AdminAuth.class, type = AppAuth.class)
   @Journey(value = JOB_TITLE_API_PRECONDITION, journeyData = {@JourneyData(DataCreator.Data.JOB_TITLE_REQUEST)})
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_JOB_TITLES})
   void createJobTitle_duplicateTitle_isRejected(Quest quest) {
      CreateJobTitleDto existing = retrieve(PRE_ARGUMENTS, DataCreator.JOB_TITLE_REQUEST, CreateJobTitleDto.class);
      quest
            .use(RING_OF_API)
            .requestAndValidate(
                  CREATE_JOB_TITLE,
                  existing,
                  Assertion.builder().target(STATUS).type(IS).expected(SC_UNPROCESSABLE_ENTITY).build(),
                  Assertion.builder().target(BODY).key(ERROR_MESSAGE.getJsonPath())
                        .type(IS).expected(INVALID_PARAMETER).soft(true).build(),
                  Assertion.builder().target(BODY).key(ERROR_INVALID_PARAMETERS.getJsonPath())
                        .type(CONTAINS_ALL).expected(List.of(TITLE_FIELD)).soft(true).build())
            .requestAndValidate(
                  GET_JOB_TITLES.withQueryParam(LIMIT, ALL_RECORDS),
                  Assertion.builder().target(STATUS).type(IS).expected(SC_OK).build(),
                  Assertion.builder().target(BODY).key(JOB_TITLE_TITLES.getJsonPath())
                        .type(CONTAINS_ONCE).expected(existing.getTitle()).soft(true).build())
            .complete();
   }

   @Test
   @Tag(SHARED)
   @Smoke
   @Regression
   @Description("After DELETE /admin/job-titles the job title list stops listing the title")
   @AuthenticateViaApi(credentials = AdminAuth.class, type = AppAuth.class)
   @Journey(value = JOB_TITLE_API_PRECONDITION, journeyData = {@JourneyData(DataCreator.Data.JOB_TITLE_REQUEST)})
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_JOB_TITLES})
   void deleteJobTitle_viaApi_noLongerListed(Quest quest) {
      CreateJobTitleDto jobTitle = retrieve(PRE_ARGUMENTS, DataCreator.JOB_TITLE_REQUEST, CreateJobTitleDto.class);
      Integer jobTitleId = retrieve(responseBodyExtraction(CREATE_JOB_TITLE, JOB_TITLE_ID.getJsonPath()), Integer.class);
      quest
            .use(RING_OF_API)
            .request(DELETE_JOB_TITLES, IdsDto.of(jobTitleId))
            .validate(() -> assertEquals(SC_OK, retrieve(statusExtraction(DELETE_JOB_TITLES), Integer.class),
                  JOB_TITLE_DELETE_ACCEPTED))
            .retryUntil(jobTitleNotListed(jobTitle.getTitle()), RETRY_TIMEOUT, RETRY_INTERVAL)
            .complete();
   }

}
