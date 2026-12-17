package io.cyborgcode.playground.data.cleaner;

import io.cyborgcode.playground.api.AppEndpoints;
import io.cyborgcode.playground.api.authentication.AppAuth;
import io.cyborgcode.playground.api.dto.request.CreateEmployeeDto;
import io.cyborgcode.playground.api.dto.request.CreateJobTitleDto;
import io.cyborgcode.playground.api.dto.request.CreateSystemUserDto;
import io.cyborgcode.playground.api.dto.request.IdsDto;
import io.cyborgcode.playground.api.dto.request.SkillDto;
import io.cyborgcode.playground.data.constants.QueryParams;
import io.cyborgcode.playground.data.creator.DataCreator;
import io.cyborgcode.playground.data.test_data.Data;
import io.cyborgcode.playground.db.queries.AppQueries.Params;
import io.cyborgcode.playground.ui.model.Employee;
import io.cyborgcode.playground.ui.model.EmployeeLogin;
import io.cyborgcode.playground.ui.model.JobTitle;
import io.cyborgcode.roa.api.core.Endpoint;
import io.cyborgcode.roa.framework.quest.SuperQuest;
import io.cyborgcode.roa.validator.core.Assertion;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.apache.http.HttpStatus;

import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Stream;

import static io.cyborgcode.playground.api.AppEndpoints.DELETE_EMPLOYEES;
import static io.cyborgcode.playground.api.AppEndpoints.DELETE_JOB_TITLES;
import static io.cyborgcode.playground.api.AppEndpoints.DELETE_SKILLS;
import static io.cyborgcode.playground.api.AppEndpoints.DELETE_SYSTEM_USERS;
import static io.cyborgcode.playground.api.AppEndpoints.GET_JOB_TITLES;
import static io.cyborgcode.playground.api.AppEndpoints.GET_SKILLS;
import static io.cyborgcode.playground.api.AppEndpoints.SEARCH_EMPLOYEES;
import static io.cyborgcode.playground.api.AppEndpoints.SEARCH_SYSTEM_USERS;
import static io.cyborgcode.playground.base.Rings.RING_OF_API;
import static io.cyborgcode.playground.base.Rings.RING_OF_DB;
import static io.cyborgcode.playground.db.extractors.DbResponsesJsonPaths.NUMBER_OF_ROWS;
import static io.cyborgcode.playground.db.queries.AppQueries.DELETE_EMPLOYEE_BY_EMPLOYEE_ID;
import static io.cyborgcode.playground.db.queries.AppQueries.DELETE_JOB_TITLE_BY_TITLE;
import static io.cyborgcode.playground.db.queries.AppQueries.DELETE_SKILL_BY_NAME;
import static io.cyborgcode.playground.db.queries.AppQueries.QUERY_EMPLOYEE_BY_EMPLOYEE_ID;
import static io.cyborgcode.playground.db.queries.AppQueries.QUERY_SKILL_BY_NAME;
import static io.cyborgcode.roa.api.storage.StorageKeysApi.API;
import static io.cyborgcode.roa.api.validator.RestAssertionTarget.STATUS;
import static io.cyborgcode.roa.db.validator.DbAssertionTarget.NUMBER_ROWS;
import static io.cyborgcode.roa.framework.storage.StorageKeysTest.ARGUMENTS;
import static io.cyborgcode.roa.framework.storage.StorageKeysTest.PRE_ARGUMENTS;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;

/**
 * Provides the cleanup routines invoked by {@link DataCleaner}.
 *
 * <p>Each routine takes the records the test crafted ({@code @Craft} arguments and
 * {@code @JourneyData}), both UI models and API request bodies, looks up the ids the application gave
 * them through the REST API, and deletes them in one call. A record the test did not get to create, or
 * already deleted itself, is simply not found.
 *
 * <p>The routines log in through {@link AppAuth} with the admin credentials before their first
 * request, so they work the same after UI tests (no API session) and API tests (whose session may
 * belong to a user without admin rights). They only log in when the test crafted something to delete.
 *
 * <p>The {@code ...FromDb} routines delete the same records directly in the OrangeHRM database
 * through {@code RING_OF_DB}; the employee and skill cleanups also check that the row is gone.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public final class DataCleanerFunctions {

   private static final String INCLUDE_EMPLOYEES = "includeEmployees";
   private static final String CURRENT_AND_PAST = "currentAndPast";
   private static final String EMPLOYEE_ID = "employeeId";
   private static final String TITLE = "title";
   private static final String USERNAME = "username";
   private static final String NAME = "name";
   private static final String EMPLOYEE_NUMBERS_PATH = "data.findAll { it.employeeId == employeeId }.empNumber";
   private static final String JOB_TITLE_IDS_PATH = "data.findAll { it.title == title }.id";
   private static final String USER_IDS_PATH = "data.findAll { it.userName == username }.id";
   private static final String SKILL_IDS_PATH = "data.findAll { it.name == name }.id";

   private DataCleanerFunctions() {
   }

   public static void deleteCreatedEmployees(SuperQuest quest) {
      deleteFound(quest, createdEmployeeIds(quest), DataCleanerFunctions::findEmployeeNumbers, DELETE_EMPLOYEES);
   }

   public static void deleteCreatedJobTitles(SuperQuest quest) {
      deleteFound(quest, createdJobTitles(quest), DataCleanerFunctions::findJobTitleIds, DELETE_JOB_TITLES);
   }

   public static void deleteCreatedUsers(SuperQuest quest) {
      List<String> usernames = Stream.of(
                  craftedValues(quest, DataCreator.EMPLOYEE_LOGIN, EmployeeLogin.class, EmployeeLogin::getUsername),
                  craftedValues(quest, DataCreator.SYSTEM_USER_REQUEST, CreateSystemUserDto.class,
                        CreateSystemUserDto::getUsername))
            .flatMap(Function.identity())
            .distinct()
            .toList();
      deleteFound(quest, usernames, DataCleanerFunctions::findUserIds, DELETE_SYSTEM_USERS);
   }

   public static void deleteCreatedSkills(SuperQuest quest) {
      deleteFound(quest, createdSkills(quest), DataCleanerFunctions::findSkillIds, DELETE_SKILLS);
   }

   public static void deleteCreatedEmployeesFromDb(SuperQuest quest) {
      createdEmployeeIds(quest).forEach(employeeId ->
            quest
                  .use(RING_OF_DB)
                  .query(DELETE_EMPLOYEE_BY_EMPLOYEE_ID.withParam(Params.EMPLOYEE_ID, employeeId))
                  .queryAndValidate(QUERY_EMPLOYEE_BY_EMPLOYEE_ID.withParam(Params.EMPLOYEE_ID, employeeId),
                        Assertion.builder()
                              .target(NUMBER_ROWS).key(NUMBER_OF_ROWS.getJsonPath())
                              .type(IS).expected(0)
                              .build()));
   }

   public static void deleteCreatedJobTitlesFromDb(SuperQuest quest) {
      createdJobTitles(quest).forEach(title ->
            quest
                  .use(RING_OF_DB)
                  .query(DELETE_JOB_TITLE_BY_TITLE.withParam(Params.TITLE, title)));
   }

   public static void deleteCreatedSkillsFromDb(SuperQuest quest) {
      createdSkills(quest).forEach(name ->
            quest
                  .use(RING_OF_DB)
                  .query(DELETE_SKILL_BY_NAME.withParam(Params.NAME, name))
                  .queryAndValidate(QUERY_SKILL_BY_NAME.withParam(Params.NAME, name),
                        Assertion.builder()
                              .target(NUMBER_ROWS).key(NUMBER_OF_ROWS.getJsonPath())
                              .type(IS).expected(0)
                              .build()));
   }

   private static List<String> createdEmployeeIds(SuperQuest quest) {
      return Stream.of(
                  craftedValues(quest, DataCreator.EMPLOYEE, Employee.class, Employee::getEmployeeId),
                  craftedValues(quest, DataCreator.SECOND_EMPLOYEE, Employee.class, Employee::getEmployeeId),
                  craftedValues(quest, DataCreator.EMPLOYEE_REQUEST, CreateEmployeeDto.class,
                        CreateEmployeeDto::getEmployeeId),
                  craftedValues(quest, DataCreator.EMPLOYEE_REQUEST_WITHOUT_FIRST_NAME, CreateEmployeeDto.class,
                        CreateEmployeeDto::getEmployeeId))
            .flatMap(Function.identity())
            .distinct()
            .toList();
   }

   private static List<String> createdJobTitles(SuperQuest quest) {
      return Stream.of(
                  craftedValues(quest, DataCreator.JOB_TITLE, JobTitle.class, JobTitle::getTitle),
                  craftedValues(quest, DataCreator.SECOND_JOB_TITLE, JobTitle.class, JobTitle::getTitle),
                  craftedValues(quest, DataCreator.JOB_TITLE_REQUEST, CreateJobTitleDto.class, CreateJobTitleDto::getTitle))
            .flatMap(Function.identity())
            .distinct()
            .toList();
   }

   private static List<String> createdSkills(SuperQuest quest) {
      return Stream.of(
                  craftedValues(quest, DataCreator.SKILL_REQUEST, SkillDto.class, SkillDto::getName),
                  craftedValues(quest, DataCreator.SECOND_SKILL_REQUEST, SkillDto.class, SkillDto::getName))
            .flatMap(Function.identity())
            .distinct()
            .toList();
   }

   private static <T> Stream<String> craftedValues(SuperQuest quest, DataCreator model, Class<T> type,
                                                   Function<T, String> value) {
      return Stream.of(ARGUMENTS, PRE_ARGUMENTS)
            .flatMap(key -> quest.getStorage().sub(key).getAllByClass(model, type).stream())
            .map(value);
   }

   private static void deleteFound(SuperQuest quest, List<String> keys,
                                   BiFunction<SuperQuest, String, List<Integer>> finder, AppEndpoints deleteEndpoint) {
      if (keys.isEmpty()) {
         return;
      }
      quest
            .use(RING_OF_API)
            .authenticate(Data.testData().username(), Data.testData().password(), AppAuth.class);
      List<Integer> ids = keys.stream()
            .flatMap(key -> finder.apply(quest, key).stream())
            .toList();
      if (ids.isEmpty()) {
         return;
      }
      quest
            .use(RING_OF_API)
            .requestAndValidate(deleteEndpoint, new IdsDto(ids), statusOk());
   }

   private static List<Integer> findEmployeeNumbers(SuperQuest quest, String employeeId) {
      Response response = requestAndRead(quest, SEARCH_EMPLOYEES.withQueryParam(QueryParams.NAME_OR_ID, employeeId)
            .withQueryParam(INCLUDE_EMPLOYEES, CURRENT_AND_PAST));
      return JsonPath.from(response.asString()).param(EMPLOYEE_ID, employeeId)
            .getList(EMPLOYEE_NUMBERS_PATH, Integer.class);
   }

   private static List<Integer> findJobTitleIds(SuperQuest quest, String title) {
      Response response = requestAndRead(quest, GET_JOB_TITLES.withQueryParam(QueryParams.LIMIT, QueryParams.ALL_RECORDS));
      return JsonPath.from(response.asString()).param(TITLE, title).getList(JOB_TITLE_IDS_PATH, Integer.class);
   }

   private static List<Integer> findUserIds(SuperQuest quest, String username) {
      Response response = requestAndRead(quest, SEARCH_SYSTEM_USERS.withQueryParam(QueryParams.USERNAME, username));
      return JsonPath.from(response.asString()).param(USERNAME, username).getList(USER_IDS_PATH, Integer.class);
   }

   private static List<Integer> findSkillIds(SuperQuest quest, String name) {
      Response response = requestAndRead(quest, GET_SKILLS.withQueryParam(QueryParams.LIMIT, QueryParams.ALL_RECORDS));
      return JsonPath.from(response.asString()).param(NAME, name).getList(SKILL_IDS_PATH, Integer.class);
   }

   private static Response requestAndRead(SuperQuest quest, Endpoint<?> endpoint) {
      quest
            .use(RING_OF_API)
            .requestAndValidate(endpoint, statusOk());
      return quest.getStorage().sub(API).get(endpoint.enumImpl(), Response.class);
   }

   private static Assertion statusOk() {
      return Assertion.builder().target(STATUS).type(IS).expected(HttpStatus.SC_OK).build();
   }

}
