package io.cyborgcode.playground.preconditions;

import io.cyborgcode.playground.api.dto.request.CreateEmployeeDto;
import io.cyborgcode.playground.api.dto.request.CreateJobTitleDto;
import io.cyborgcode.playground.api.dto.request.CreateSystemUserDto;
import io.cyborgcode.playground.api.dto.request.SkillDto;
import io.cyborgcode.roa.framework.annotation.Journey;
import io.cyborgcode.roa.framework.parameters.Late;
import io.cyborgcode.roa.framework.parameters.PreQuestJourney;
import io.cyborgcode.roa.framework.quest.SuperQuest;
import io.cyborgcode.playground.ui.model.Employee;
import io.cyborgcode.playground.ui.model.JobTitle;

import java.util.Arrays;
import java.util.function.BiConsumer;

import static io.cyborgcode.playground.preconditions.PreconditionFunctions.createEmployee;
import static io.cyborgcode.playground.preconditions.PreconditionFunctions.createEmployeeViaApi;
import static io.cyborgcode.playground.preconditions.PreconditionFunctions.createJobTitle;
import static io.cyborgcode.playground.preconditions.PreconditionFunctions.createJobTitleViaApi;
import static io.cyborgcode.playground.preconditions.PreconditionFunctions.createSkillViaApi;
import static io.cyborgcode.playground.preconditions.PreconditionFunctions.createAndUpdateSkillViaApi;
import static io.cyborgcode.playground.preconditions.PreconditionFunctions.createSystemUserViaApi;
import static io.cyborgcode.playground.preconditions.PreconditionFunctions.insertSkillInDatabase;
import static io.cyborgcode.playground.preconditions.PreconditionFunctions.readEmployeeList;
import static io.cyborgcode.playground.preconditions.PreconditionFunctions.validateEmployeeInDatabase;

/**
 * Registry of reusable pre-test journeys for the OrangeHRM test suite.
 *
 * <p>Each enum constant represents a named precondition that can be referenced from {@link Journey}
 * annotations to set up required state before the test body runs. The underlying
 * {@link BiConsumer} receives the active {@link SuperQuest} and the journey data.
 *
 * <ul>
 *   <li>{@link #EMPLOYEE_PRECONDITION} — adds the given employee and leaves the browser on its
 *       Personal Details page
 *   <li>{@link #JOB_TITLE_PRECONDITION} — adds each given job title, in the order given, and leaves the
 *       browser on the Job Titles list
 *   <li>{@link #EMPLOYEE_LIST_PRECONDITION} — opens the Employee List and reads the Employee Id and names of
 *       its open page into the table storage, so a test can compare later reads of the same page with it.
 *       It takes no journey data and leaves the browser on the list
 *   <li>{@link #EMPLOYEE_IN_DB_PRECONDITION} — checks that the employee created by an earlier
 *       {@code EMPLOYEE_PRECONDITION} journey is stored in the database with its names. It takes no
 *       journey data (new data would be a different employee), is ordered after that journey, and
 *       needs a test class annotated with {@code @DB}
 *   <li>{@link #EMPLOYEE_API_PRECONDITION} — adds the given employee ({@code EMPLOYEE_REQUEST}) through the
 *       REST API; its {@code empNumber} is then available from {@code StoredResponses.createdEmployee()}
 *   <li>{@link #JOB_TITLE_API_PRECONDITION} — adds the given job title ({@code JOB_TITLE_REQUEST}) through
 *       the REST API
 *   <li>{@link #SYSTEM_USER_API_PRECONDITION} — adds the given system user ({@code SYSTEM_USER_REQUEST})
 *       for the employee created by an earlier {@code EMPLOYEE_API_PRECONDITION}, so it is ordered after it
 *   <li>{@link #SKILL_API_PRECONDITION} — adds the given skill ({@code SKILL_REQUEST}) through the REST API
 *   <li>{@link #UPDATED_SKILL_API_PRECONDITION} — adds a skill ({@code SKILL_REQUEST}), then builds the late
 *       {@code SKILL_UPDATE_REQUEST}, which needs the created skill, and updates the skill with it. The
 *       built update replaces the {@code Late} in the journey data, so the test reads it like any other
 *   <li>{@link #SKILL_IN_DB_PRECONDITION} — inserts the given skill ({@code SKILL_REQUEST}) with SQL; needs a
 *       test class annotated with {@code @DB}
 * </ul>
 *
 * <p>The API preconditions need a session: annotate the test with
 * {@code @AuthenticateViaApi(credentials = AdminAuth.class, type = AppAuth.class)}.
 *
 * <p>The nested {@link Data} class provides string constants for annotation-based references.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum Preconditions implements PreQuestJourney<Preconditions> {

   EMPLOYEE_PRECONDITION((quest, objects) -> createEmployee(quest, (Employee) objects[0])),
   JOB_TITLE_PRECONDITION((quest, objects) -> Arrays.stream(objects)
         .forEach(jobTitle -> createJobTitle(quest, (JobTitle) jobTitle))),
   EMPLOYEE_LIST_PRECONDITION((quest, objects) -> readEmployeeList(quest)),
   EMPLOYEE_IN_DB_PRECONDITION((quest, objects) -> validateEmployeeInDatabase(quest)),
   EMPLOYEE_API_PRECONDITION((quest, objects) -> createEmployeeViaApi(quest, (CreateEmployeeDto) objects[0])),
   JOB_TITLE_API_PRECONDITION((quest, objects) -> createJobTitleViaApi(quest, (CreateJobTitleDto) objects[0])),
   SYSTEM_USER_API_PRECONDITION((quest, objects) -> createSystemUserViaApi(quest, (CreateSystemUserDto) objects[0])),
   SKILL_API_PRECONDITION((quest, objects) -> createSkillViaApi(quest, (SkillDto) objects[0])),
   UPDATED_SKILL_API_PRECONDITION((quest, objects) ->
         createAndUpdateSkillViaApi(quest, (SkillDto) objects[0], (Late<?>) objects[1])),
   SKILL_IN_DB_PRECONDITION((quest, objects) -> insertSkillInDatabase(quest, (SkillDto) objects[0]));

   public static final class Data {

      public static final String EMPLOYEE_PRECONDITION = "EMPLOYEE_PRECONDITION";
      public static final String JOB_TITLE_PRECONDITION = "JOB_TITLE_PRECONDITION";
      public static final String EMPLOYEE_LIST_PRECONDITION = "EMPLOYEE_LIST_PRECONDITION";
      public static final String EMPLOYEE_IN_DB_PRECONDITION = "EMPLOYEE_IN_DB_PRECONDITION";
      public static final String EMPLOYEE_API_PRECONDITION = "EMPLOYEE_API_PRECONDITION";
      public static final String JOB_TITLE_API_PRECONDITION = "JOB_TITLE_API_PRECONDITION";
      public static final String SYSTEM_USER_API_PRECONDITION = "SYSTEM_USER_API_PRECONDITION";
      public static final String SKILL_API_PRECONDITION = "SKILL_API_PRECONDITION";
      public static final String UPDATED_SKILL_API_PRECONDITION = "UPDATED_SKILL_API_PRECONDITION";
      public static final String SKILL_IN_DB_PRECONDITION = "SKILL_IN_DB_PRECONDITION";

      private Data() {
      }

   }

   private final BiConsumer<SuperQuest, Object[]> function;

   Preconditions(final BiConsumer<SuperQuest, Object[]> function) {
      this.function = function;
   }

   @Override
   public BiConsumer<SuperQuest, Object[]> journey() {
      return function;
   }

   @Override
   public Preconditions enumImpl() {
      return this;
   }

}
