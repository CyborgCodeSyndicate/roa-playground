package io.cyborgcode.roa.usage.api;

import io.cyborgcode.roa.api.annotations.API;
import io.cyborgcode.roa.api.annotations.AuthenticateViaApi;
import io.cyborgcode.roa.framework.annotation.Journey;
import io.cyborgcode.roa.framework.annotation.JourneyData;
import io.cyborgcode.roa.framework.annotation.Regression;
import io.cyborgcode.roa.framework.annotation.Ripper;
import io.cyborgcode.roa.framework.annotation.Smoke;
import io.cyborgcode.roa.framework.base.BaseQuest;
import io.cyborgcode.roa.framework.quest.Quest;
import io.cyborgcode.roa.usage.api.authentication.AdminAuth;
import io.cyborgcode.roa.usage.api.authentication.AppAuth;
import io.cyborgcode.roa.usage.api.dto.request.CreateJobTitleDto;
import io.cyborgcode.roa.usage.api.dto.request.IdsDto;
import io.cyborgcode.roa.usage.common.data.cleaner.DataCleaner;
import io.cyborgcode.roa.usage.common.data.creator.DataCreator;
import io.cyborgcode.roa.validator.core.Assertion;
import io.qameta.allure.Description;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.cyborgcode.roa.api.storage.DataExtractorsApi.responseBodyExtraction;
import static io.cyborgcode.roa.api.storage.DataExtractorsApi.statusExtraction;
import static io.cyborgcode.roa.api.validator.RestAssertionTarget.BODY;
import static io.cyborgcode.roa.api.validator.RestAssertionTarget.STATUS;
import static io.cyborgcode.roa.framework.storage.StorageKeysTest.PRE_ARGUMENTS;
import static io.cyborgcode.roa.usage.api.AppEndpoints.CREATE_JOB_TITLE;
import static io.cyborgcode.roa.usage.api.AppEndpoints.DELETE_JOB_TITLES;
import static io.cyborgcode.roa.usage.api.AppEndpoints.GET_JOB_TITLES;
import static io.cyborgcode.roa.usage.api.extractors.ApiResponsesJsonPaths.JOB_TITLE_COUNT_BY_TITLE;
import static io.cyborgcode.roa.usage.api.extractors.ApiResponsesJsonPaths.JOB_TITLE_ID;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_API;
import static io.cyborgcode.roa.usage.common.data.constants.AssertionMessages.JOB_TITLE_DELETE_ACCEPTED;
import static io.cyborgcode.roa.usage.common.data.constants.QueryParams.ALL_RECORDS;
import static io.cyborgcode.roa.usage.common.data.constants.QueryParams.LIMIT;
import static io.cyborgcode.roa.usage.common.preconditions.Preconditions.Data.JOB_TITLE_API_PRECONDITION;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;
import static org.apache.http.HttpStatus.SC_OK;
import static org.junit.jupiter.api.Assertions.assertEquals;

@API
@DisplayName("Removing a job title")
class JobTitleApiTests extends BaseQuest {

   private static final int NONE = 0;

   @Test
   @Smoke
   @Regression
   @Description("A deleted job title no longer appears among the company's job titles")
   @AuthenticateViaApi(credentials = AdminAuth.class, type = AppAuth.class)
   @Journey(value = JOB_TITLE_API_PRECONDITION, journeyData = {@JourneyData(DataCreator.Data.JOB_TITLE_REQUEST)})
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_JOB_TITLES})
   void jobTitle_delete_noLongerListed(Quest quest) {
      CreateJobTitleDto jobTitle = retrieve(PRE_ARGUMENTS, DataCreator.JOB_TITLE_REQUEST, CreateJobTitleDto.class);
      Integer jobTitleId = retrieve(responseBodyExtraction(CREATE_JOB_TITLE, JOB_TITLE_ID.getJsonPath()), Integer.class);
      quest
            .use(RING_OF_API)
            .request(DELETE_JOB_TITLES, IdsDto.of(jobTitleId))
            .validate(() -> assertEquals(SC_OK, retrieve(statusExtraction(DELETE_JOB_TITLES), Integer.class),
                  JOB_TITLE_DELETE_ACCEPTED))
            .requestAndValidate(
                  GET_JOB_TITLES.withQueryParam(LIMIT, ALL_RECORDS),
                  Assertion.builder().target(STATUS).type(IS).expected(SC_OK).build(),
                  Assertion.builder().target(BODY).key(JOB_TITLE_COUNT_BY_TITLE.getJsonPath(jobTitle.getTitle()))
                        .type(IS).expected(NONE).build())
            .complete();
   }

}
