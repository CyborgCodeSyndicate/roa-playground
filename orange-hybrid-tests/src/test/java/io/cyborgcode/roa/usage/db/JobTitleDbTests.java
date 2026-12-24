package io.cyborgcode.roa.usage.db;

import io.cyborgcode.roa.api.annotations.API;
import io.cyborgcode.roa.api.annotations.AuthenticateViaApi;
import io.cyborgcode.roa.db.annotations.DB;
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
import io.cyborgcode.roa.usage.common.base.RequiresDatabase;
import io.cyborgcode.roa.usage.common.data.cleaner.DataCleaner;
import io.cyborgcode.roa.usage.common.data.creator.DataCreator;
import io.cyborgcode.roa.usage.db.queries.AppQueries.Params;
import io.cyborgcode.roa.validator.core.Assertion;
import io.qameta.allure.Description;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.cyborgcode.roa.api.storage.DataExtractorsApi.responseBodyExtraction;
import static io.cyborgcode.roa.api.validator.RestAssertionTarget.STATUS;
import static io.cyborgcode.roa.db.validator.DbAssertionTarget.NUMBER_ROWS;
import static io.cyborgcode.roa.db.validator.DbAssertionTarget.QUERY_RESULT;
import static io.cyborgcode.roa.framework.storage.StorageKeysTest.PRE_ARGUMENTS;
import static io.cyborgcode.roa.usage.api.AppEndpoints.CREATE_JOB_TITLE;
import static io.cyborgcode.roa.usage.api.AppEndpoints.DELETE_JOB_TITLES;
import static io.cyborgcode.roa.usage.api.extractors.ApiResponsesJsonPaths.JOB_TITLE_ID;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_API;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_DB;
import static io.cyborgcode.roa.usage.common.preconditions.Preconditions.Data.JOB_TITLE_API_PRECONDITION;
import static io.cyborgcode.roa.usage.db.extractors.DbResponsesJsonPaths.JOB_TITLE_DELETED;
import static io.cyborgcode.roa.usage.db.extractors.DbResponsesJsonPaths.JOB_TITLE_NAME;
import static io.cyborgcode.roa.usage.db.extractors.DbResponsesJsonPaths.NUMBER_OF_ROWS;
import static io.cyborgcode.roa.usage.db.queries.AppQueries.QUERY_JOB_TITLE_BY_ID;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;
import static org.apache.http.HttpStatus.SC_OK;

@API
@DB
@RequiresDatabase
@DisplayName("Job title records")
class JobTitleDbTests extends BaseQuest {

   private static final int FIRST_ROW = 0;

   @Test
   @Smoke
   @Regression
   @Description("A deleted job title stays on record, marked as deleted")
   @AuthenticateViaApi(credentials = AdminAuth.class, type = AppAuth.class)
   @Journey(value = JOB_TITLE_API_PRECONDITION, journeyData = {@JourneyData(DataCreator.Data.JOB_TITLE_REQUEST)})
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_JOB_TITLES})
   void jobTitle_delete_keptAsDeleted(Quest quest) {
      CreateJobTitleDto jobTitle = retrieve(PRE_ARGUMENTS, DataCreator.JOB_TITLE_REQUEST, CreateJobTitleDto.class);
      Integer jobTitleId = retrieve(responseBodyExtraction(CREATE_JOB_TITLE, JOB_TITLE_ID.getJsonPath()), Integer.class);
      quest
            .use(RING_OF_API)
            .requestAndValidate(
                  DELETE_JOB_TITLES,
                  IdsDto.of(jobTitleId),
                  Assertion.builder().target(STATUS).type(IS).expected(SC_OK).build())
            .drop()
            .use(RING_OF_DB)
            .queryAndValidate(QUERY_JOB_TITLE_BY_ID.withParam(Params.JOB_TITLE_ID, jobTitleId),
                  Assertion.builder()
                        .target(NUMBER_ROWS).key(NUMBER_OF_ROWS.getJsonPath())
                        .type(IS).expected(1)
                        .build(),
                  Assertion.builder()
                        .target(QUERY_RESULT).key(JOB_TITLE_NAME.getJsonPath(FIRST_ROW))
                        .type(IS).expected(jobTitle.getTitle()).soft(true)
                        .build(),
                  Assertion.builder()
                        .target(QUERY_RESULT).key(JOB_TITLE_DELETED.getJsonPath(FIRST_ROW))
                        .type(IS).expected(true).soft(true)
                        .build())
            .complete();
   }

}
