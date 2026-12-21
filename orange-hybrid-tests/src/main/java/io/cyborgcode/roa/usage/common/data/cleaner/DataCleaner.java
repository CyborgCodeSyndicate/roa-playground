package io.cyborgcode.roa.usage.common.data.cleaner;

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
 * </ul>
 *
 * <p>Both work from the records the test crafted (its {@code @Craft} arguments and {@code @JourneyData}),
 * UI models as well as API request bodies. They log in through the REST API and find the matching
 * application records there, so they need a test class annotated with {@code @API} but no browser.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum DataCleaner implements DataRipper<DataCleaner> {

   DELETE_CREATED_EMPLOYEES(DataCleanerFunctions::deleteCreatedEmployees),
   DELETE_CREATED_JOB_TITLES(DataCleanerFunctions::deleteCreatedJobTitles);

   public static final class Data {

      public static final String DELETE_CREATED_EMPLOYEES = "DELETE_CREATED_EMPLOYEES";
      public static final String DELETE_CREATED_JOB_TITLES = "DELETE_CREATED_JOB_TITLES";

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
