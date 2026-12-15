package io.cyborgcode.playground.api;

import static io.cyborgcode.playground.api.ApiAssertions.body;
import static io.cyborgcode.playground.api.ApiAssertions.header;
import static io.cyborgcode.playground.api.ApiAssertions.status;
import static io.cyborgcode.playground.api.AppEndpoints.ACCEPT_LANGUAGE;
import static io.cyborgcode.playground.api.AppEndpoints.CONTENT_TYPE;
import static io.cyborgcode.playground.api.AppEndpoints.CREATE_SKILL;
import static io.cyborgcode.playground.api.AppEndpoints.DELETE_SKILLS;
import static io.cyborgcode.playground.api.AppEndpoints.EMPLOYEE_COUNT;
import static io.cyborgcode.playground.api.AppEndpoints.GET_SKILL;
import static io.cyborgcode.playground.api.AppEndpoints.LIMIT;
import static io.cyborgcode.playground.api.AppEndpoints.LIST_SKILLS;
import static io.cyborgcode.playground.api.AppEndpoints.NAME_FILTER;
import static io.cyborgcode.playground.api.AppEndpoints.OFFSET;
import static io.cyborgcode.playground.api.AppEndpoints.UPDATE_SKILL;
import static io.cyborgcode.playground.api.AppEndpoints.VALIDATE_PASSWORD;
import static io.cyborgcode.playground.api.SkillAssertionTypes.MATCHES_CREATED_NAME;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.DESCRIPTION;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.ERROR_MESSAGE;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.ITEMS;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.ITEM_DESCRIPTIONS;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.ITEM_IDS;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.ITEM_NAMES;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.NAME;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.PASSWORD_STRENGTH;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.TOTAL;
import static io.cyborgcode.playground.base.Rings.RING_OF_API;
import static io.cyborgcode.playground.base.Rings.RING_OF_SKILLS;
import static io.cyborgcode.roa.api.storage.DataExtractorsApi.responseBodyExtraction;
import static io.cyborgcode.roa.api.storage.DataExtractorsApi.statusExtraction;
import static io.cyborgcode.roa.framework.storage.DataExtractorsTest.staticTestData;
import static io.cyborgcode.roa.validator.core.AssertionTypes.ALL_NOT_NULL;
import static io.cyborgcode.roa.validator.core.AssertionTypes.ALL_NULL;
import static io.cyborgcode.roa.validator.core.AssertionTypes.BETWEEN;
import static io.cyborgcode.roa.validator.core.AssertionTypes.CONTAINS;
import static io.cyborgcode.roa.validator.core.AssertionTypes.CONTAINS_ALL;
import static io.cyborgcode.roa.validator.core.AssertionTypes.CONTAINS_ANY;
import static io.cyborgcode.roa.validator.core.AssertionTypes.EMPTY;
import static io.cyborgcode.roa.validator.core.AssertionTypes.ENDS_WITH;
import static io.cyborgcode.roa.validator.core.AssertionTypes.EQUALS_IGNORE_CASE;
import static io.cyborgcode.roa.validator.core.AssertionTypes.GREATER_THAN;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS_NULL;
import static io.cyborgcode.roa.validator.core.AssertionTypes.LENGTH;
import static io.cyborgcode.roa.validator.core.AssertionTypes.LESS_THAN;
import static io.cyborgcode.roa.validator.core.AssertionTypes.MATCHES_REGEX;
import static io.cyborgcode.roa.validator.core.AssertionTypes.NOT;
import static io.cyborgcode.roa.validator.core.AssertionTypes.NOT_EMPTY;
import static io.cyborgcode.roa.validator.core.AssertionTypes.NOT_NULL;
import static io.cyborgcode.roa.validator.core.AssertionTypes.STARTS_WITH;
import static io.cyborgcode.roa.validator.registry.AssertionRegistry.getValidator;
import static org.apache.http.HttpStatus.SC_OK;
import static org.apache.http.HttpStatus.SC_UNPROCESSABLE_ENTITY;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.cyborgcode.playground.api.authentication.OrangeApiLogin;
import io.cyborgcode.playground.api.dto.request.SkillIds;
import io.cyborgcode.playground.api.dto.response.SkillResponse;
import io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths;
import io.cyborgcode.playground.data.cleaner.DataCleaner;
import io.cyborgcode.playground.data.creator.DataCreator;
import io.cyborgcode.playground.data.test_data.Data;
import io.cyborgcode.playground.data.test_data.SkillData;
import io.cyborgcode.playground.preconditions.Preconditions;
import io.cyborgcode.playground.ui.authentication.AdminCredentials;
import io.cyborgcode.playground.ui.model.SkillDraft;
import io.cyborgcode.roa.api.annotations.API;
import io.cyborgcode.roa.api.annotations.AuthenticateViaApi;
import io.cyborgcode.roa.api.retry.RetryConditionApi;
import io.cyborgcode.roa.api.storage.StorageKeysApi;
import io.cyborgcode.roa.framework.annotation.Craft;
import io.cyborgcode.roa.framework.annotation.Journey;
import io.cyborgcode.roa.framework.annotation.JourneyData;
import io.cyborgcode.roa.framework.annotation.Regression;
import io.cyborgcode.roa.framework.annotation.Ripper;
import io.cyborgcode.roa.framework.annotation.Smoke;
import io.cyborgcode.roa.framework.annotation.StaticTestData;
import io.cyborgcode.roa.framework.base.BaseQuest;
import io.cyborgcode.roa.framework.parameters.Late;
import io.cyborgcode.roa.framework.quest.Quest;
import io.qameta.allure.Description;
import io.restassured.response.Response;
import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@API
class SkillsApiTest extends BaseQuest {
   @Test
   @Tag("shared")
   @Smoke
   @Description("Create, retrieve, update and delete one skill owned by this test.")
   @StaticTestData(SkillData.class)
   @AuthenticateViaApi(
         credentials = AdminCredentials.class,
         type = OrangeApiLogin.class,
         cacheCredentials = true)
   @Ripper(targets = DataCleaner.Data.OWNED_SKILLS)
   void skillLifecycle_updatesAndRemovesOwnedSkill(
         Quest quest,
         @Craft(model = DataCreator.Data.SKILL) SkillDraft skill,
         @Craft(model = DataCreator.Data.LATE_SKILL_DESCRIPTION) Late<String> description) {
      var api =
            quest
                  .use(RING_OF_SKILLS)
                  .create(skill)
                  .drop()
                  .use(RING_OF_API)
                  .request(GET_SKILL.withPathParam(AppEndpoints.ID, createdId(1)))
                  .validate(
                        () -> assertEquals(SC_OK, retrieve(statusExtraction(GET_SKILL), Integer.class)))
                  .validate(soft -> {
                     var response =
                           retrieve(StorageKeysApi.API, GET_SKILL, Response.class).as(SkillResponse.class);
                     soft.assertThat(response.getData().getName()).isEqualTo(skill.getName());
                     soft.assertThat(response.getData().getDescription())
                           .isEqualTo(retrieve(staticTestData(SkillData.DESCRIPTION), String.class));
                  });
      String expectedDescription = description.create();
      api.request(
                  UPDATE_SKILL.withPathParam(AppEndpoints.ID, createdId(1)),
                  skill.withDescription(expectedDescription))
            .validateResponse(
                  retrieve(StorageKeysApi.API, UPDATE_SKILL, Response.class),
                  status(SC_OK),
                  body(NAME, MATCHES_CREATED_NAME, skill.getName()),
                  body(DESCRIPTION, IS, expectedDescription))
            .retryUntil(
                  RetryConditionApi.responseFieldEqualsTo(
                        GET_SKILL.withPathParam(AppEndpoints.ID, createdId(1)),
                        DESCRIPTION.getJsonPath(),
                        expectedDescription),
                  Duration.ofSeconds(8),
                  Duration.ofMillis(250))
            .requestAndValidate(DELETE_SKILLS, new SkillIds(createdId(1)), status(SC_OK))
            .requestAndValidate(
                  LIST_SKILLS.withQueryParam(NAME_FILTER, skill.getName()),
                  status(SC_OK),
                  body(ITEMS, EMPTY, true),
                  body(TOTAL, IS, 0))
            .drop()
            .complete();
   }

   @Test
   @Tag("shared")
   @Regression
   @Description(
         "An exact skill search returns the owned skill, and offset one retains the count with no"
               + " remaining row.")
   @AuthenticateViaApi(
         credentials = AdminCredentials.class,
         type = OrangeApiLogin.class,
         cacheCredentials = true)
   @Journey(
         value = Preconditions.Data.CREATE_SKILL,
         journeyData = @JourneyData(DataCreator.Data.SKILL),
         order = 1)
   @Journey(
         value = Preconditions.Data.CREATE_SKILL,
         journeyData = @JourneyData(DataCreator.Data.SECOND_SKILL),
         order = 2)
   @Ripper(targets = DataCleaner.Data.OWNED_SKILLS)
   void skillSearch_respectsFiltersPaginationAndResponseHistory(Quest quest) {
      String first = createdName(2);
      String second = createdName(1);
      quest
            .use(RING_OF_API)
            .requestAndValidate(
                  LIST_SKILLS
                        .withQueryParam(NAME_FILTER, first)
                        .withQueryParam(LIMIT, 1)
                        .withQueryParam(OFFSET, 0)
                        .withHeader(ACCEPT_LANGUAGE, "en"),
                  status(SC_OK),
                  header(CONTENT_TYPE, CONTAINS, "application/json"),
                  body(TOTAL, NOT, 0),
                  body(TOTAL, GREATER_THAN, 0),
                  body(TOTAL, LESS_THAN, 2),
                  body(ITEM_IDS, ALL_NOT_NULL, true),
                  body(ITEMS, NOT_EMPTY, true),
                  body(ITEMS, LENGTH, 1),
                  body(ITEM_NAMES, CONTAINS_ALL, List.of(first)),
                  body(ITEM_NAMES, CONTAINS_ANY, List.of(first, second)))
            .requestAndValidate(
                  GET_SKILL.withPathParam(AppEndpoints.ID, createdId(2)),
                  status(SC_OK),
                  body(NAME, STARTS_WITH, "ROA-"),
                  body(NAME, ENDS_WITH, first.substring(28)),
                  body(NAME, MATCHES_REGEX, "ROA-[0-9a-f-]{36}"),
                  body(NAME, EQUALS_IGNORE_CASE, first.toUpperCase(Locale.ROOT)),
                  body(NAME, LENGTH, 40),
                  body(ApiResponsesJsonPaths.ID, NOT_NULL, true),
                  body(ApiResponsesJsonPaths.ID, BETWEEN, List.of(createdId(2) - 1, createdId(2) + 1)))
            .requestAndValidate(
                  LIST_SKILLS
                        .withQueryParam(NAME_FILTER, first)
                        .withQueryParam(LIMIT, 1)
                        .withQueryParam(OFFSET, 1),
                  status(SC_OK),
                  body(ITEMS, EMPTY, true),
                  body(TOTAL, IS, 1))
            .validate(() ->
                  assertEquals(
                        List.of(first),
                        retrieve(
                              responseBodyExtraction(LIST_SKILLS, ITEM_NAMES.getJsonPath()), 2, List.class)))
            .drop()
            .complete();
   }

   @Test
   @Tag("shared")
   @Regression
   @Description(
         "OrangeHRM rejects a skill with a missing name and preserves the independently-created"
               + " fixture.")
   @AuthenticateViaApi(credentials = AdminCredentials.class, type = OrangeApiLogin.class)
   @Journey(Preconditions.Data.CREATE_UNNAMED_FIXTURE)
   @Ripper(targets = DataCleaner.Data.OWNED_SKILLS)
   void skillValidation_rejectsMissingName(Quest quest) {
      int fixture = createdId(1);
      quest
            .use(RING_OF_API)
            .requestAndValidate(
                  CREATE_SKILL,
                  new SkillDraft("", Data.testData().description()),
                  status(SC_UNPROCESSABLE_ENTITY),
                  body(ERROR_MESSAGE, CONTAINS, "Invalid Parameter"))
            .requestAndValidate(
                  GET_SKILL.withPathParam(AppEndpoints.ID, fixture),
                  status(SC_OK),
                  body(ApiResponsesJsonPaths.ID, IS, fixture))
            .drop()
            .complete();
   }

   private int createdId(int index) {
      return retrieve(
            responseBodyExtraction(CREATE_SKILL, ApiResponsesJsonPaths.ID.getJsonPath()),
            index,
            Integer.class);
   }

   @Test
   @Tag("shared")
   @Regression
   @Description(
         "ROA polls the original description, then polls again to observe an edit to the owned skill.")
   @AuthenticateViaApi(
         credentials = AdminCredentials.class,
         type = OrangeApiLogin.class,
         cacheCredentials = true)
   @Ripper(targets = DataCleaner.Data.OWNED_SKILLS)
   void skillDescriptionRetry_observesChangeAcrossProbes(
         Quest quest, @Craft(model = DataCreator.Data.SKILL) SkillDraft skill) {
      quest
            .use(RING_OF_SKILLS)
            .create(skill)
            .waitForDescriptionEdit(createdId(1), skill, Data.testData().updatedDescription())
            .drop()
            .complete();
   }

   @Test
   @Tag("shared")
   @Regression
   @Description(
         "An omitted optional description is null for the owned skill in both item and list"
               + " responses.")
   @AuthenticateViaApi(
         credentials = AdminCredentials.class,
         type = OrangeApiLogin.class,
         cacheCredentials = true)
   @Ripper(targets = DataCleaner.Data.OWNED_SKILLS)
   void skillDescription_canBeAbsent(
         Quest quest, @Craft(model = DataCreator.Data.SKILL) SkillDraft skill) {
      quest
            .use(RING_OF_SKILLS)
            .create(skill.withDescription(null))
            .drop()
            .use(RING_OF_API)
            .requestAndValidate(
                  LIST_SKILLS.withQueryParam(NAME_FILTER, skill.getName()),
                  status(SC_OK),
                  body(TOTAL, IS, 1),
                  body(ITEM_DESCRIPTIONS, ALL_NULL, true))
            .requestAndValidate(
                  GET_SKILL.withPathParam(AppEndpoints.ID, createdId(1)),
                  status(SC_OK),
                  body(NAME, IS, skill.getName()))
            .validate(() ->
                  assertTrue(
                        getValidator(IS_NULL)
                              .test(
                                    retrieve(
                                          responseBodyExtraction(GET_SKILL, DESCRIPTION.getJsonPath()),
                                          String.class),
                                    true)))
            .drop()
            .complete();
   }

   private String createdName(int index) {
      return retrieve(responseBodyExtraction(CREATE_SKILL, NAME.getJsonPath()), index, String.class);
   }

   @Test
   @Tag("shared")
   @Regression
   @Description(
         "Poll OrangeHRM's password validation for a non-secret sample and compare the returned"
               + " strength.")
   @AuthenticateViaApi(
         credentials = AdminCredentials.class,
         type = OrangeApiLogin.class,
         cacheCredentials = true)
   void passwordValidation_canBePolledWithARequestBody(Quest quest) {
      var sample = Map.of("password", "a");
      var endpoint = VALIDATE_PASSWORD.withHeader(ACCEPT_LANGUAGE, List.of("en-US", "en;q=0.8"));
      var wait = Duration.ofSeconds(5);
      var interval = Duration.ofMillis(250);
      quest
            .use(RING_OF_API)
            .retryUntil(RetryConditionApi.statusEquals(EMPLOYEE_COUNT, SC_OK), wait, interval)
            .retryUntil(RetryConditionApi.responseFieldNonNull(EMPLOYEE_COUNT, "data"), wait, interval)
            .retryUntil(RetryConditionApi.statusEquals(endpoint, sample, SC_OK), wait, interval)
            .retryUntil(
                  RetryConditionApi.responseFieldNonNull(endpoint, sample, "data.messages"),
                  wait,
                  interval)
            .retryUntil(
                  RetryConditionApi.responseFieldEqualsTo(endpoint, sample, "meta.strength", 0),
                  wait,
                  interval)
            .request(endpoint, sample)
            .validateResponse(
                  retrieve(StorageKeysApi.API, VALIDATE_PASSWORD, Response.class),
                  status(SC_OK),
                  body(PASSWORD_STRENGTH, IS, 0))
            .drop()
            .complete();
   }
}
