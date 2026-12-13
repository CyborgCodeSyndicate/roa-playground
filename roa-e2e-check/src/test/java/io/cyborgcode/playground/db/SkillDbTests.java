package io.cyborgcode.playground.db;

import io.cyborgcode.playground.api.authentication.AdminAuth;
import io.cyborgcode.playground.api.authentication.AppAuth;
import io.cyborgcode.playground.api.dto.request.SkillDto;
import io.cyborgcode.playground.base.RequiresDatabase;
import io.cyborgcode.playground.data.cleaner.DataCleaner;
import io.cyborgcode.playground.data.creator.DataCreator;
import io.cyborgcode.playground.data.test_data.Data;
import io.cyborgcode.playground.db.hooks.DbHookFlows;
import io.cyborgcode.playground.db.queries.AppQueries.Params;
import io.cyborgcode.roa.api.annotations.API;
import io.cyborgcode.roa.api.annotations.AuthenticateViaApi;
import io.cyborgcode.roa.db.annotations.DB;
import io.cyborgcode.roa.db.annotations.DbHook;
import io.cyborgcode.roa.framework.annotation.Craft;
import io.cyborgcode.roa.framework.annotation.Journey;
import io.cyborgcode.roa.framework.annotation.JourneyData;
import io.cyborgcode.roa.framework.annotation.Regression;
import io.cyborgcode.roa.framework.annotation.Ripper;
import io.cyborgcode.roa.framework.base.BaseQuest;
import io.cyborgcode.roa.framework.quest.Quest;
import io.cyborgcode.roa.validator.core.Assertion;
import io.qameta.allure.Description;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static io.cyborgcode.playground.api.AppEndpoints.GET_SKILLS;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.SKILL_COUNT_BY_NAME;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.SKILL_DESCRIPTION_BY_NAME;
import static io.cyborgcode.playground.base.Rings.RING_OF_API;
import static io.cyborgcode.playground.base.Rings.RING_OF_DB;
import static io.cyborgcode.playground.data.constants.QueryParams.ALL_RECORDS;
import static io.cyborgcode.playground.data.constants.QueryParams.LIMIT;
import static io.cyborgcode.playground.data.constants.TestConstants.Db.SKILL_COLUMNS;
import static io.cyborgcode.playground.data.constants.TestConstants.Db.SKILL_TABLE;
import static io.cyborgcode.playground.data.constants.TestConstants.Retry.RETRY_INTERVAL;
import static io.cyborgcode.playground.data.constants.TestConstants.Retry.RETRY_TIMEOUT;
import static io.cyborgcode.playground.data.constants.TestConstants.Tags.SHARED;
import static io.cyborgcode.playground.db.extractors.DbResponsesJsonPaths.COLUMN_NAMES;
import static io.cyborgcode.playground.db.extractors.DbResponsesJsonPaths.NUMBER_OF_ROWS;
import static io.cyborgcode.playground.db.extractors.DbResponsesJsonPaths.ROW_ID;
import static io.cyborgcode.playground.db.extractors.DbResponsesJsonPaths.SKILL_DESCRIPTION;
import static io.cyborgcode.playground.db.extractors.DbResponsesJsonPaths.UPDATED_ROWS;
import static io.cyborgcode.playground.db.queries.AppQueries.INSERT_SKILL;
import static io.cyborgcode.playground.db.queries.AppQueries.QUERY_SKILL_BY_NAME;
import static io.cyborgcode.playground.db.queries.AppQueries.UPDATE_SKILL_DESCRIPTION;
import static io.cyborgcode.playground.preconditions.Preconditions.Data.SKILL_IN_DB_PRECONDITION;
import static io.cyborgcode.roa.api.validator.RestAssertionTarget.BODY;
import static io.cyborgcode.roa.api.validator.RestAssertionTarget.STATUS;
import static io.cyborgcode.roa.db.retry.RetryConditionDb.queryReturnsValueForField;
import static io.cyborgcode.roa.db.validator.DbAssertionTarget.COLUMNS;
import static io.cyborgcode.roa.db.validator.DbAssertionTarget.NUMBER_ROWS;
import static io.cyborgcode.roa.db.validator.DbAssertionTarget.QUERY_RESULT;
import static io.cyborgcode.roa.framework.hooks.HookExecution.BEFORE;
import static io.cyborgcode.roa.framework.storage.StorageKeysTest.PRE_ARGUMENTS;
import static io.cyborgcode.roa.validator.core.AssertionTypes.CONTAINS_ALL;
import static io.cyborgcode.roa.validator.core.AssertionTypes.GREATER_THAN;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;
import static org.apache.http.HttpStatus.SC_OK;

/**
 * Skills written with SQL: inserted, updated and read back in {@code ohrm_skill}, and seen by the REST API.
 *
 * <p>These tests write to the shared database, so they only touch rows they created themselves, each with
 * a unique name. The {@code DELETE_CREATED_SKILLS_FROM_DB} ripper deletes those rows after the test, also
 * when it fails, and checks they are gone; updating only the test's own row means deleting it restores
 * the database as it was.
 *
 * <p>A class-level {@code @DbHook} with an argument loads the highest {@code id} in {@code ohrm_skill}
 * before the tests, stored under the table name; a row the test inserts must get a higher {@code id}.
 * The update is awaited with {@code RetryConditionDb.queryReturnsValueForField}.
 *
 * <p>{@code @API} comes before {@code @DB} on purpose: ROA's API and database hook extensions each replace
 * the class's hook storage before the tests, so only the values of the extension that runs last, here the
 * database one, reach {@code hookData}.
 *
 * <p>The database is reached through an SSH tunnel; see {@link RequiresDatabase}.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@API
@DB
@DbHook(when = BEFORE, type = DbHookFlows.Data.LOAD_LATEST_ID, arguments = SKILL_TABLE)
@RequiresDatabase
@DisplayName("Skills in the database")
class SkillDbTests extends BaseQuest {

   private static final int FIRST_ROW = 0;

   @Test
   @Tag(SHARED)
   @Regression
   @Description("A skill inserted with SQL gets a new id, and its description updated with SQL is read back")
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_SKILLS_FROM_DB})
   void skillRow_insertedAndUpdated_readBack(Quest quest,
         @Craft(model = DataCreator.Data.SKILL_REQUEST) SkillDto skill) {
      String updated = Data.testData().skillUpdatedDescription();
      quest
            .use(RING_OF_DB)
            .queryAndValidate(INSERT_SKILL.withParam(Params.NAME, skill.getName())
                        .withParam(Params.DESCRIPTION, skill.getDescription()),
                  rowsChanged())
            .queryAndValidate(UPDATE_SKILL_DESCRIPTION.withParam(Params.NAME, skill.getName())
                        .withParam(Params.DESCRIPTION, updated),
                  rowsChanged())
            .retryUntil(queryReturnsValueForField(QUERY_SKILL_BY_NAME.withParam(Params.NAME, skill.getName()),
                  SKILL_DESCRIPTION.getJsonPath(FIRST_ROW), updated), RETRY_TIMEOUT, RETRY_INTERVAL)
            .queryAndValidate(QUERY_SKILL_BY_NAME.withParam(Params.NAME, skill.getName()),
                  Assertion.builder()
                        .target(NUMBER_ROWS).key(NUMBER_OF_ROWS.getJsonPath())
                        .type(IS).expected(1)
                        .build(),
                  Assertion.builder()
                        .target(COLUMNS).key(COLUMN_NAMES.getJsonPath())
                        .type(CONTAINS_ALL).expected(SKILL_COLUMNS).soft(true)
                        .build(),
                  Assertion.builder()
                        .target(QUERY_RESULT).key(ROW_ID.getJsonPath(FIRST_ROW))
                        .type(GREATER_THAN).expected(hookData(SKILL_TABLE, Integer.class)).soft(true)
                        .build())
            .complete();
   }

   @Test
   @Regression
   @Description("A skill a journey inserted with SQL is listed once by GET /admin/skills with its description")
   @AuthenticateViaApi(credentials = AdminAuth.class, type = AppAuth.class)
   @Journey(value = SKILL_IN_DB_PRECONDITION, journeyData = {@JourneyData(DataCreator.Data.SKILL_REQUEST)})
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_SKILLS_FROM_DB})
   void skillRow_insertedByJourney_listedByApi(Quest quest) {
      SkillDto skill = retrieve(PRE_ARGUMENTS, DataCreator.SKILL_REQUEST, SkillDto.class);
      quest
            .use(RING_OF_API)
            .requestAndValidate(
                  GET_SKILLS.withQueryParam(LIMIT, ALL_RECORDS),
                  Assertion.builder().target(STATUS).type(IS).expected(SC_OK).build(),
                  Assertion.builder().target(BODY).key(SKILL_COUNT_BY_NAME.getJsonPath(skill.getName()))
                        .type(IS).expected(1).build(),
                  Assertion.builder().target(BODY).key(SKILL_DESCRIPTION_BY_NAME.getJsonPath(skill.getName()))
                        .type(IS).expected(skill.getDescription()).soft(true).build())
            .complete();
   }

   private static Assertion rowsChanged() {
      return Assertion.builder()
            .target(QUERY_RESULT).key(UPDATED_ROWS.getJsonPath())
            .type(IS).expected(1)
            .build();
   }

}
