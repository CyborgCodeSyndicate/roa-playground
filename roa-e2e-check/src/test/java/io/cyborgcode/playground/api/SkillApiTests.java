package io.cyborgcode.playground.api;

import io.cyborgcode.playground.api.authentication.AdminAuth;
import io.cyborgcode.playground.api.authentication.AppAuth;
import io.cyborgcode.playground.api.dto.request.SkillDto;
import io.cyborgcode.playground.data.cleaner.DataCleaner;
import io.cyborgcode.playground.data.creator.DataCreator;
import io.cyborgcode.roa.api.annotations.API;
import io.cyborgcode.roa.api.annotations.AuthenticateViaApi;
import io.cyborgcode.roa.api.core.Endpoint;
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
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static io.cyborgcode.playground.api.AppEndpoints.CREATE_SKILL;
import static io.cyborgcode.playground.api.AppEndpoints.GET_SKILL;
import static io.cyborgcode.playground.api.AppEndpoints.GET_SKILLS;
import static io.cyborgcode.playground.api.AppEndpoints.UPDATE_SKILL;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.SKILL_COUNT_BY_NAME;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.SKILL_DESCRIPTION;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.SKILL_ID;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.SKILL_NAME;
import static io.cyborgcode.playground.base.Rings.RING_OF_API;
import static io.cyborgcode.playground.data.constants.PathVariables.ID;
import static io.cyborgcode.playground.data.constants.QueryParams.ALL_RECORDS;
import static io.cyborgcode.playground.data.constants.QueryParams.LIMIT;
import static io.cyborgcode.playground.data.constants.TestConstants.Retry.RETRY_INTERVAL;
import static io.cyborgcode.playground.data.constants.TestConstants.Retry.RETRY_TIMEOUT;
import static io.cyborgcode.playground.data.constants.TestConstants.Tags.SHARED;
import static io.cyborgcode.playground.preconditions.Preconditions.Data.SKILL_API_PRECONDITION;
import static io.cyborgcode.playground.preconditions.Preconditions.Data.UPDATED_SKILL_API_PRECONDITION;
import static io.cyborgcode.roa.api.retry.RetryConditionApi.responseFieldEqualsTo;
import static io.cyborgcode.roa.api.retry.RetryConditionApi.statusEquals;
import static io.cyborgcode.roa.api.storage.DataExtractorsApi.responseBodyExtraction;
import static io.cyborgcode.roa.api.storage.StorageKeysApi.API;
import static io.cyborgcode.roa.api.validator.RestAssertionTarget.BODY;
import static io.cyborgcode.roa.api.validator.RestAssertionTarget.STATUS;
import static io.cyborgcode.roa.framework.storage.StorageKeysTest.PRE_ARGUMENTS;
import static io.cyborgcode.roa.validator.core.AssertionTypes.GREATER_THAN;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;
import static org.apache.http.HttpStatus.SC_OK;

/**
 * Admin skill REST API tests, without a browser.
 *
 * <p>Every skill is created by the test or by a journey and removed by the {@code DELETE_CREATED_SKILLS}
 * ripper, which finds it by its unique name. The tests show:
 *
 * <ul>
 *   <li>{@code @JourneyData(late = true)}: the journey receives a {@code Late} and builds the update only
 *       after it has created the skill the update needs
 *   <li>{@code validateResponse}: validating a response stored earlier, here by the journey, without
 *       sending the request again
 *   <li>{@code retrieve(extractor, index, type)}: reading an earlier response of the same endpoint (index
 *       1 is the latest, 2 the one before)
 *   <li>the {@code RetryConditionApi} overloads that send a request body, on an update that can safely be
 *       sent again
 *   <li>{@code @AuthenticateViaApi(cacheCredentials = true)}: the tests reuse the admin session an earlier
 *       test opened in the same test JVM instead of logging in again
 * </ul>
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@API
@DisplayName("Admin skill API")
class SkillApiTests extends BaseQuest {

   private static final int LATEST = 1;
   private static final int EARLIER = 2;

   @Test
   @Tag(SHARED)
   @Smoke
   @Regression
   @Description("A journey adds a skill and updates it with late journey data built from the created skill; "
         + "the stored update response and a new read hold the new description")
   @AuthenticateViaApi(credentials = AdminAuth.class, type = AppAuth.class, cacheCredentials = true)
   @Journey(value = UPDATED_SKILL_API_PRECONDITION, journeyData = {
         @JourneyData(DataCreator.Data.SKILL_REQUEST),
         @JourneyData(value = DataCreator.Data.SKILL_UPDATE_REQUEST, late = true)})
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_SKILLS})
   void updateSkill_lateJourneyData_storedAndReadBack(Quest quest) {
      SkillDto update = retrieve(PRE_ARGUMENTS, DataCreator.SKILL_UPDATE_REQUEST, SkillDto.class);
      Integer skillId = createdSkillId(LATEST);
      quest
            .use(RING_OF_API)
            .validateResponse(
                  retrieve(API, UPDATE_SKILL, Response.class),
                  Assertion.builder().target(STATUS).type(IS).expected(SC_OK).build(),
                  Assertion.builder().target(BODY).key(SKILL_NAME.getJsonPath())
                        .type(IS).expected(update.getName()).soft(true).build(),
                  Assertion.builder().target(BODY).key(SKILL_DESCRIPTION.getJsonPath())
                        .type(IS).expected(update.getDescription()).soft(true).build())
            .requestAndValidate(
                  GET_SKILL.withPathParam(ID, skillId),
                  Assertion.builder().target(STATUS).type(IS).expected(SC_OK).build(),
                  Assertion.builder().target(BODY).key(SKILL_ID.getJsonPath())
                        .type(IS).expected(skillId).soft(true).build(),
                  Assertion.builder().target(BODY).key(SKILL_DESCRIPTION.getJsonPath())
                        .type(IS).expected(update.getDescription()).soft(true).build())
            .complete();
   }

   @Test
   @Regression
   @Description("Sending the same PUT /admin/skills/{id} again keeps answering 200 with the new description "
         + "and leaves a single skill with that name")
   @AuthenticateViaApi(credentials = AdminAuth.class, type = AppAuth.class, cacheCredentials = true)
   @Journey(value = SKILL_API_PRECONDITION, journeyData = {@JourneyData(DataCreator.Data.SKILL_REQUEST)})
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_SKILLS})
   void updateSkill_requestSentAgain_staysOneSkill(Quest quest,
         @Craft(model = DataCreator.Data.SKILL_UPDATE_REQUEST) Late<SkillDto> update) {
      SkillDto changes = update.create();
      Endpoint<AppEndpoints> updateSkill = UPDATE_SKILL.withPathParam(ID, createdSkillId(LATEST));
      quest
            .use(RING_OF_API)
            .retryUntil(statusEquals(updateSkill, changes, SC_OK), RETRY_TIMEOUT, RETRY_INTERVAL)
            .retryUntil(responseFieldEqualsTo(updateSkill, changes, SKILL_DESCRIPTION.getJsonPath(),
                  changes.getDescription()), RETRY_TIMEOUT, RETRY_INTERVAL)
            .requestAndValidate(
                  GET_SKILLS.withQueryParam(LIMIT, ALL_RECORDS),
                  Assertion.builder().target(STATUS).type(IS).expected(SC_OK).build(),
                  Assertion.builder().target(BODY).key(SKILL_COUNT_BY_NAME.getJsonPath(changes.getName()))
                        .type(IS).expected(1).build())
            .complete();
   }

   @Test
   @Tag(SHARED)
   @Regression
   @Description("Two skills added by ordered journeys are each found through their own stored create response")
   @AuthenticateViaApi(credentials = AdminAuth.class, type = AppAuth.class, cacheCredentials = true)
   @Journey(value = SKILL_API_PRECONDITION, journeyData = {@JourneyData(DataCreator.Data.SKILL_REQUEST)}, order = 1)
   @Journey(value = SKILL_API_PRECONDITION, journeyData = {@JourneyData(DataCreator.Data.SECOND_SKILL_REQUEST)},
         order = 2)
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_SKILLS})
   void createSkills_twoInOrder_eachReadByResponseIndex(Quest quest) {
      SkillDto first = retrieve(PRE_ARGUMENTS, DataCreator.SKILL_REQUEST, SkillDto.class);
      SkillDto second = retrieve(PRE_ARGUMENTS, DataCreator.SECOND_SKILL_REQUEST, SkillDto.class);
      Integer firstId = createdSkillId(EARLIER);
      quest
            .use(RING_OF_API)
            .requestAndValidate(
                  GET_SKILL.withPathParam(ID, firstId),
                  Assertion.builder().target(STATUS).type(IS).expected(SC_OK).build(),
                  Assertion.builder().target(BODY).key(SKILL_NAME.getJsonPath())
                        .type(IS).expected(first.getName()).soft(true).build())
            .requestAndValidate(
                  GET_SKILL.withPathParam(ID, createdSkillId(LATEST)),
                  Assertion.builder().target(STATUS).type(IS).expected(SC_OK).build(),
                  Assertion.builder().target(BODY).key(SKILL_NAME.getJsonPath())
                        .type(IS).expected(second.getName()).soft(true).build(),
                  Assertion.builder().target(BODY).key(SKILL_ID.getJsonPath())
                        .type(GREATER_THAN).expected(firstId).soft(true).build())
            .complete();
   }

   private Integer createdSkillId(int index) {
      return retrieve(responseBodyExtraction(CREATE_SKILL, SKILL_ID.getJsonPath()), index, Integer.class);
   }

}
