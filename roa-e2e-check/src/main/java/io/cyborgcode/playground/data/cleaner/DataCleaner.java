package io.cyborgcode.playground.data.cleaner;

import io.cyborgcode.roa.framework.parameters.DataRipper;
import io.cyborgcode.roa.framework.quest.SuperQuest;

import java.util.function.Consumer;

/**
 * Defines reusable cleanup (data ripping) operations for the OrangeHRM test suite.
 *
 * <p>This enum integrates with ROA {@code @Ripper} mechanism via {@link DataRipper}: each constant
 * maps to a function that runs after the test, also when the test failed.
 *
 * <ul>
 *   <li>{@link #DELETE_CREATED_EMPLOYEES} — deletes the employees the test created
 *   <li>{@link #DELETE_CREATED_JOB_TITLES} — deletes the job titles the test created
 *   <li>{@link #DELETE_CREATED_USERS} — deletes the system users created from crafted login details
 *   <li>{@link #DELETE_CREATED_EMPLOYEES_FROM_DB} — deletes the created employees' rows in the database
 *   <li>{@link #DELETE_CREATED_JOB_TITLES_FROM_DB} — deletes the created job titles' rows in the database,
 *       including job titles the UI only marked as deleted
 *   <li>{@link #DELETE_CREATED_SKILLS} — deletes the skills the test created
 *   <li>{@link #DELETE_CREATED_SKILLS_FROM_DB} — deletes the created skills' rows in the database and
 *       checks they are gone
 * </ul>
 *
 * <p>All of them work from the records the test crafted (its {@code @Craft} arguments and
 * {@code @JourneyData}), UI models as well as API request bodies. The API cleaners log in through the
 * REST API and find the matching application records there, so they need a test class annotated with
 * {@code @API} but no browser; the {@code _FROM_DB} cleaners delete them with SQL and need a test class
 * annotated with {@code @DB}.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum DataCleaner implements DataRipper<DataCleaner> {

   DELETE_CREATED_EMPLOYEES(DataCleanerFunctions::deleteCreatedEmployees),
   DELETE_CREATED_JOB_TITLES(DataCleanerFunctions::deleteCreatedJobTitles),
   DELETE_CREATED_USERS(DataCleanerFunctions::deleteCreatedUsers),
   DELETE_CREATED_EMPLOYEES_FROM_DB(DataCleanerFunctions::deleteCreatedEmployeesFromDb),
   DELETE_CREATED_JOB_TITLES_FROM_DB(DataCleanerFunctions::deleteCreatedJobTitlesFromDb),
   DELETE_CREATED_SKILLS(DataCleanerFunctions::deleteCreatedSkills),
   DELETE_CREATED_SKILLS_FROM_DB(DataCleanerFunctions::deleteCreatedSkillsFromDb);

   public static final class Data {

      public static final String DELETE_CREATED_EMPLOYEES = "DELETE_CREATED_EMPLOYEES";
      public static final String DELETE_CREATED_JOB_TITLES = "DELETE_CREATED_JOB_TITLES";
      public static final String DELETE_CREATED_USERS = "DELETE_CREATED_USERS";
      public static final String DELETE_CREATED_EMPLOYEES_FROM_DB = "DELETE_CREATED_EMPLOYEES_FROM_DB";
      public static final String DELETE_CREATED_JOB_TITLES_FROM_DB = "DELETE_CREATED_JOB_TITLES_FROM_DB";
      public static final String DELETE_CREATED_SKILLS = "DELETE_CREATED_SKILLS";
      public static final String DELETE_CREATED_SKILLS_FROM_DB = "DELETE_CREATED_SKILLS_FROM_DB";

      private Data() {
      }

   }

   private final Consumer<SuperQuest> cleanUpFunction;

   DataCleaner(final Consumer<SuperQuest> cleanUpFunction) {
      this.cleanUpFunction = cleanUpFunction;
   }

   @Override
   public Consumer<SuperQuest> eliminate() {
      return cleanUpFunction;
   }

   @Override
   public DataCleaner enumImpl() {
      return this;
   }

}
