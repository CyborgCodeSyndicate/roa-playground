package io.cyborgcode.roa.usage.common.data.cleaner;

import io.cyborgcode.roa.api.core.Endpoint;
import io.cyborgcode.roa.framework.quest.SuperQuest;
import io.cyborgcode.roa.framework.storage.Storage;
import io.cyborgcode.roa.framework.storage.StorageKeysTest;
import io.cyborgcode.roa.usage.api.AppEndpoints;
import io.cyborgcode.roa.usage.api.authentication.AppAuth;
import io.cyborgcode.roa.usage.api.dto.request.CreateEmployeeDto;
import io.cyborgcode.roa.usage.api.dto.request.CreateJobTitleDto;
import io.cyborgcode.roa.usage.api.dto.request.IdsDto;
import io.cyborgcode.roa.usage.common.data.creator.DataCreator;
import io.cyborgcode.roa.usage.common.data.test_data.Data;
import io.cyborgcode.roa.usage.ui.model.Employee;
import io.cyborgcode.roa.usage.ui.model.JobTitle;
import io.cyborgcode.roa.validator.core.Assertion;
import io.restassured.response.Response;

import java.util.ArrayList;
import java.util.List;

import static io.cyborgcode.roa.api.storage.StorageKeysApi.API;
import static io.cyborgcode.roa.api.validator.RestAssertionTarget.STATUS;
import static io.cyborgcode.roa.framework.storage.StorageKeysTest.ARGUMENTS;
import static io.cyborgcode.roa.framework.storage.StorageKeysTest.PRE_ARGUMENTS;
import static io.cyborgcode.roa.usage.api.AppEndpoints.DELETE_EMPLOYEES;
import static io.cyborgcode.roa.usage.api.AppEndpoints.DELETE_JOB_TITLES;
import static io.cyborgcode.roa.usage.api.AppEndpoints.GET_JOB_TITLES;
import static io.cyborgcode.roa.usage.api.AppEndpoints.SEARCH_EMPLOYEES;
import static io.cyborgcode.roa.usage.api.extractors.ApiResponsesJsonPaths.EMPLOYEE_NUMBERS_BY_EMPLOYEE_ID;
import static io.cyborgcode.roa.usage.api.extractors.ApiResponsesJsonPaths.JOB_TITLE_IDS_BY_TITLE;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_API;
import static io.cyborgcode.roa.usage.common.data.constants.QueryParams.ALL_RECORDS;
import static io.cyborgcode.roa.usage.common.data.constants.QueryParams.LIMIT;
import static io.cyborgcode.roa.usage.common.data.constants.QueryParams.NAME_OR_ID;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;
import static org.apache.http.HttpStatus.SC_OK;

/**
 * Provides the cleanup routines invoked by {@link DataCleaner}.
 *
 * <p>Each routine collects the records the test crafted ({@code @Craft} arguments and {@code @JourneyData}),
 * looks up the ids the application gave them through the REST API, and deletes them in one call. Records
 * added through the UI have no create response to take an id from, so the lookup searches by the crafted
 * Employee Id or title. A record the test did not get to create, or already deleted, is simply not found.
 *
 * <p>A new {@link DataCreator} model whose records a test creates is added to the list of its cleaner
 * ({@code createdEmployeeIds} or {@code createdJobTitles}); otherwise its records are never deleted.
 *
 * <p>The routines log in as admin through {@link AppAuth} before their first request, so they work the same
 * after UI tests (no API session) and API tests. They only log in when the test crafted something.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public final class DataCleanerFunctions {

   private static final List<StorageKeysTest> CRAFTED_DATA = List.of(ARGUMENTS, PRE_ARGUMENTS);
   private static final String INCLUDE_EMPLOYEES = "includeEmployees";
   private static final String CURRENT_AND_PAST = "currentAndPast";

   private DataCleanerFunctions() {
   }

   public static void deleteCreatedEmployees(SuperQuest quest) {
      List<String> employeeIds = createdEmployeeIds(quest);
      if (employeeIds.isEmpty()) {
         return;
      }
      loginAsAdmin(quest);
      List<Integer> employeeNumbers = new ArrayList<>();
      for (String employeeId : employeeIds) {
         employeeNumbers.addAll(findEmployeeNumbers(quest, employeeId));
      }
      deleteAll(quest, DELETE_EMPLOYEES, employeeNumbers);
   }

   public static void deleteCreatedJobTitles(SuperQuest quest) {
      List<String> titles = createdJobTitles(quest);
      if (titles.isEmpty()) {
         return;
      }
      loginAsAdmin(quest);
      List<Integer> jobTitleIds = new ArrayList<>();
      for (String title : titles) {
         jobTitleIds.addAll(findJobTitleIds(quest, title));
      }
      deleteAll(quest, DELETE_JOB_TITLES, jobTitleIds);
   }

   private static List<String> createdEmployeeIds(SuperQuest quest) {
      List<String> employeeIds = new ArrayList<>();
      for (StorageKeysTest key : CRAFTED_DATA) {
         Storage crafted = quest.getStorage().sub(key);
         crafted.getAllByClass(DataCreator.EMPLOYEE, Employee.class)
               .forEach(employee -> employeeIds.add(employee.getEmployeeId()));
         crafted.getAllByClass(DataCreator.EMPLOYEE_REQUEST, CreateEmployeeDto.class)
               .forEach(employee -> employeeIds.add(employee.getEmployeeId()));
         crafted.getAllByClass(DataCreator.EMPLOYEE_REQUEST_WITHOUT_FIRST_NAME, CreateEmployeeDto.class)
               .forEach(employee -> employeeIds.add(employee.getEmployeeId()));
         crafted.getAllByClass(DataCreator.DUPLICATE_EMPLOYEE_REQUEST, CreateEmployeeDto.class)
               .forEach(employee -> employeeIds.add(employee.getEmployeeId()));
      }
      return employeeIds.stream().distinct().toList();
   }

   private static List<String> createdJobTitles(SuperQuest quest) {
      List<String> titles = new ArrayList<>();
      for (StorageKeysTest key : CRAFTED_DATA) {
         Storage crafted = quest.getStorage().sub(key);
         crafted.getAllByClass(DataCreator.JOB_TITLE, JobTitle.class)
               .forEach(jobTitle -> titles.add(jobTitle.getTitle()));
         crafted.getAllByClass(DataCreator.JOB_TITLE_REQUEST, CreateJobTitleDto.class)
               .forEach(jobTitle -> titles.add(jobTitle.getTitle()));
      }
      return titles.stream().distinct().toList();
   }

   private static List<Integer> findEmployeeNumbers(SuperQuest quest, String employeeId) {
      Response found = requestAndRead(quest, SEARCH_EMPLOYEES
            .withQueryParam(NAME_OR_ID, employeeId)
            .withQueryParam(INCLUDE_EMPLOYEES, CURRENT_AND_PAST));
      return found.jsonPath().getList(EMPLOYEE_NUMBERS_BY_EMPLOYEE_ID.getJsonPath(employeeId), Integer.class);
   }

   private static List<Integer> findJobTitleIds(SuperQuest quest, String title) {
      Response found = requestAndRead(quest, GET_JOB_TITLES.withQueryParam(LIMIT, ALL_RECORDS));
      return found.jsonPath().getList(JOB_TITLE_IDS_BY_TITLE.getJsonPath(title), Integer.class);
   }

   private static void loginAsAdmin(SuperQuest quest) {
      quest
            .use(RING_OF_API)
            .authenticate(Data.testData().username(), Data.testData().password(), AppAuth.class);
   }

   private static Response requestAndRead(SuperQuest quest, Endpoint<?> endpoint) {
      quest
            .use(RING_OF_API)
            .requestAndValidate(endpoint, statusOk());
      return quest.getStorage().sub(API).get(endpoint.enumImpl(), Response.class);
   }

   private static void deleteAll(SuperQuest quest, AppEndpoints deleteEndpoint, List<Integer> ids) {
      if (ids.isEmpty()) {
         return;
      }
      quest
            .use(RING_OF_API)
            .requestAndValidate(deleteEndpoint, new IdsDto(ids), statusOk());
   }

   private static Assertion statusOk() {
      return Assertion.builder().target(STATUS).type(IS).expected(SC_OK).build();
   }

}
