package io.cyborgcode.playground.preconditions;

import io.cyborgcode.playground.api.dto.request.CreateEmployeeDto;
import io.cyborgcode.playground.api.dto.request.CreateJobTitleDto;
import io.cyborgcode.playground.api.dto.request.CreateSystemUserDto;
import io.cyborgcode.playground.api.dto.request.SkillDto;
import io.cyborgcode.playground.api.extractors.StoredResponses;
import io.cyborgcode.roa.framework.parameters.Late;
import io.cyborgcode.roa.framework.quest.SuperQuest;
import io.cyborgcode.roa.validator.core.Assertion;
import io.cyborgcode.playground.data.creator.DataCreator;
import io.cyborgcode.playground.db.queries.AppQueries.Params;
import io.cyborgcode.playground.ui.elements.Tables;
import io.cyborgcode.playground.ui.model.Employee;
import io.cyborgcode.playground.ui.model.JobTitle;

import java.util.Objects;

import static io.cyborgcode.playground.api.AppEndpoints.CREATE_EMPLOYEE;
import static io.cyborgcode.playground.api.AppEndpoints.CREATE_JOB_TITLE;
import static io.cyborgcode.playground.api.AppEndpoints.CREATE_SKILL;
import static io.cyborgcode.playground.api.AppEndpoints.CREATE_SYSTEM_USER;
import static io.cyborgcode.playground.api.AppEndpoints.UPDATE_SKILL;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.SKILL_ID;
import static io.cyborgcode.playground.base.Rings.RING_OF_ADMIN;
import static io.cyborgcode.playground.base.Rings.RING_OF_API;
import static io.cyborgcode.playground.base.Rings.RING_OF_DB;
import static io.cyborgcode.playground.base.Rings.RING_OF_EMPLOYEES;
import static io.cyborgcode.playground.base.Rings.RING_OF_UI;
import static io.cyborgcode.playground.data.constants.PathVariables.ID;
import static io.cyborgcode.playground.db.extractors.DbResponsesJsonPaths.EMPLOYEE_FIRST_NAME;
import static io.cyborgcode.playground.db.extractors.DbResponsesJsonPaths.EMPLOYEE_LAST_NAME;
import static io.cyborgcode.playground.db.extractors.DbResponsesJsonPaths.NUMBER_OF_ROWS;
import static io.cyborgcode.playground.db.extractors.DbResponsesJsonPaths.UPDATED_ROWS;
import static io.cyborgcode.playground.db.queries.AppQueries.INSERT_SKILL;
import static io.cyborgcode.playground.db.queries.AppQueries.QUERY_EMPLOYEE_BY_EMPLOYEE_ID;
import static io.cyborgcode.playground.ui.model.tables.EmployeeEntry.Columns.EMPLOYEE_ID;
import static io.cyborgcode.playground.ui.model.tables.EmployeeEntry.Columns.FIRST_NAME;
import static io.cyborgcode.playground.ui.model.tables.EmployeeEntry.Columns.LAST_NAME;
import static io.cyborgcode.roa.api.storage.DataExtractorsApi.responseBodyExtraction;
import static io.cyborgcode.roa.api.validator.RestAssertionTarget.STATUS;
import static io.cyborgcode.roa.db.validator.DbAssertionTarget.NUMBER_ROWS;
import static io.cyborgcode.roa.db.validator.DbAssertionTarget.QUERY_RESULT;
import static io.cyborgcode.roa.framework.storage.StorageKeysTest.PRE_ARGUMENTS;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;
import static org.apache.http.HttpStatus.SC_OK;

/**
 * Implementation functions for the preconditions in {@link Preconditions}.
 *
 * <p>Each method prepares application state before the test body runs, delegating to the domain
 * rings so preconditions and tests share the same flows. The {@code ...ViaApi} functions send the
 * request bodies through {@code RING_OF_API} and check the status; database checks go through
 * {@code RING_OF_DB} and need a test class annotated with {@code @DB}.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public final class PreconditionFunctions {

   private static final int FIRST_ROW = 0;

   private PreconditionFunctions() {
   }

   public static void createEmployee(SuperQuest quest, Employee employee) {
      quest
            .use(RING_OF_EMPLOYEES)
            .addEmployee(employee);
   }

   public static void readEmployeeList(SuperQuest quest) {
      quest
            .use(RING_OF_EMPLOYEES)
            .openEmployeeList()
            .drop()
            .use(RING_OF_UI)
            .table().readTable(Tables.EMPLOYEES, EMPLOYEE_ID, FIRST_NAME, LAST_NAME);
   }

   public static void createJobTitle(SuperQuest quest, JobTitle jobTitle) {
      quest
            .use(RING_OF_ADMIN)
            .addJobTitle(jobTitle);
   }

   public static void createEmployeeViaApi(SuperQuest quest, CreateEmployeeDto employee) {
      quest
            .use(RING_OF_API)
            .requestAndValidate(CREATE_EMPLOYEE, employee, statusOk());
   }

   public static void createJobTitleViaApi(SuperQuest quest, CreateJobTitleDto jobTitle) {
      quest
            .use(RING_OF_API)
            .requestAndValidate(CREATE_JOB_TITLE, jobTitle, statusOk());
   }

   public static void createSystemUserViaApi(SuperQuest quest, CreateSystemUserDto user) {
      user.setEmpNumber(StoredResponses.createdEmployee(quest).getEmpNumber());
      quest
            .use(RING_OF_API)
            .requestAndValidate(CREATE_SYSTEM_USER, user, statusOk());
   }

   public static void createSkillViaApi(SuperQuest quest, SkillDto skill) {
      quest
            .use(RING_OF_API)
            .requestAndValidate(CREATE_SKILL, skill, statusOk());
   }

   public static void createAndUpdateSkillViaApi(SuperQuest quest, SkillDto skill, Late<?> update) {
      createSkillViaApi(quest, skill);
      SkillDto updated = (SkillDto) update.create();
      quest.getStorage().sub(PRE_ARGUMENTS).put(DataCreator.SKILL_UPDATE_REQUEST, updated);
      Integer skillId = quest.getStorage().get(responseBodyExtraction(CREATE_SKILL, SKILL_ID.getJsonPath()), Integer.class);
      quest
            .use(RING_OF_API)
            .requestAndValidate(UPDATE_SKILL.withPathParam(ID, skillId), updated, statusOk());
   }

   public static void insertSkillInDatabase(SuperQuest quest, SkillDto skill) {
      quest
            .use(RING_OF_DB)
            .queryAndValidate(INSERT_SKILL.withParam(Params.NAME, skill.getName())
                        .withParam(Params.DESCRIPTION, skill.getDescription()),
                  Assertion.builder()
                        .target(QUERY_RESULT).key(UPDATED_ROWS.getJsonPath())
                        .type(IS).expected(1)
                        .build());
   }

   public static void validateEmployeeInDatabase(SuperQuest quest) {
      Employee employee = Objects.requireNonNull(
            quest.getStorage().sub(PRE_ARGUMENTS).get(DataCreator.EMPLOYEE, Employee.class),
            "EMPLOYEE_IN_DB_PRECONDITION needs an employee created by EMPLOYEE_PRECONDITION");
      quest
            .use(RING_OF_DB)
            .queryAndValidate(QUERY_EMPLOYEE_BY_EMPLOYEE_ID.withParam(Params.EMPLOYEE_ID, employee.getEmployeeId()),
                  Assertion.builder()
                        .target(NUMBER_ROWS).key(NUMBER_OF_ROWS.getJsonPath())
                        .type(IS).expected(1)
                        .build(),
                  Assertion.builder()
                        .target(QUERY_RESULT).key(EMPLOYEE_FIRST_NAME.getJsonPath(FIRST_ROW))
                        .type(IS).expected(employee.getFirstName()).soft(true)
                        .build(),
                  Assertion.builder()
                        .target(QUERY_RESULT).key(EMPLOYEE_LAST_NAME.getJsonPath(FIRST_ROW))
                        .type(IS).expected(employee.getLastName()).soft(true)
                        .build());
   }

   private static Assertion statusOk() {
      return Assertion.builder().target(STATUS).type(IS).expected(SC_OK).build();
   }

}
