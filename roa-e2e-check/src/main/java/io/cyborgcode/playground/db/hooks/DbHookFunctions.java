package io.cyborgcode.playground.db.hooks;

import io.cyborgcode.roa.db.query.QueryResponse;
import io.cyborgcode.roa.db.service.DatabaseService;
import io.cyborgcode.roa.validator.core.Assertion;
import io.cyborgcode.roa.validator.core.AssertionResult;
import io.cyborgcode.playground.data.test_data.Data;

import java.util.List;
import java.util.Map;

import static io.cyborgcode.playground.data.constants.AssertionMessages.seedUserNotActive;
import static io.cyborgcode.playground.data.constants.TestConstants.Db.ID_COLUMN;
import static io.cyborgcode.playground.data.constants.TestConstants.Db.NAME_COLUMN;
import static io.cyborgcode.playground.db.extractors.DbResponsesJsonPaths.NUMBER_OF_ROWS;
import static io.cyborgcode.playground.db.queries.AppQueries.Params.USERNAME;
import static io.cyborgcode.playground.db.queries.AppQueries.Params.TABLE;
import static io.cyborgcode.playground.db.queries.AppQueries.QUERY_ACTIVE_USER_WITH_EMPLOYEE;
import static io.cyborgcode.playground.db.queries.AppQueries.QUERY_JOB_CATEGORIES;
import static io.cyborgcode.playground.db.queries.AppQueries.QUERY_LATEST_ID;
import static io.cyborgcode.roa.db.validator.DbAssertionTarget.NUMBER_ROWS;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;

/**
 * Implementation functions for the database hooks in {@link DbHookFlows}.
 *
 * <p>Hooks run once per test class, outside any test, so they work with the plain
 * {@link DatabaseService} and hand their results to the tests through the hook storage.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public final class DbHookFunctions {

   private DbHookFunctions() {
   }

   /**
    * Loads the seeded ESS user ({@code seed.user.username}) together with its employee's names and
    * stores the {@link QueryResponse} under {@link DbHookFlows.Data#SEED_USER_KEY}.
    *
    * @param service the database service of the hook
    * @param storage the hook storage shared with the test class
    */
   public static void loadSeedUser(DatabaseService service, Map<Object, Object> storage) {
      QueryResponse seedUser = service.query(
            QUERY_ACTIVE_USER_WITH_EMPLOYEE.withParam(USERNAME, Data.testData().seedUserUsername()));
      storage.put(DbHookFlows.Data.SEED_USER_KEY, seedUser);
   }

   /**
    * Checks, after all tests of a class, that the seeded user is still active and linked to an employee.
    *
    * @param service the database service of the hook
    * @throws IllegalStateException if the seeded user is not found exactly once
    */
   public static void verifySeedUserActive(DatabaseService service) {
      QueryResponse seedUser = service.query(
            QUERY_ACTIVE_USER_WITH_EMPLOYEE.withParam(USERNAME, Data.testData().seedUserUsername()));
      List<AssertionResult<Object>> results = service.validate(seedUser,
            Assertion.builder().target(NUMBER_ROWS).key(NUMBER_OF_ROWS.getJsonPath()).type(IS).expected(1).build());
      results.stream()
            .filter(result -> !result.isPassed())
            .findFirst()
            .ifPresent(result -> {
               throw new IllegalStateException(seedUserNotActive(result.toString()));
            });
   }

   /**
    * Stores the highest {@code id} of a table under the table's name, or 0 when the table is empty.
    * A row inserted later in the test class gets a higher {@code id}.
    *
    * @param service the database service of the hook
    * @param storage the hook storage shared with the test class
    * @param table   the table name, given as the hook's argument
    */
   public static void loadLatestId(DatabaseService service, Map<Object, Object> storage, String table) {
      List<Map<String, Object>> rows = service.query(QUERY_LATEST_ID.withParam(TABLE, table)).getRows();
      storage.put(table, rows.isEmpty() ? 0 : rows.get(0).get(ID_COLUMN));
   }

   /**
    * Stores the names of all job categories as a {@code String[]} under
    * {@link DbHookFlows.Data#JOB_CATEGORIES_KEY}. Job categories are reference data that tests do not change.
    *
    * @param service the database service of the hook
    * @param storage the hook storage shared with the test class
    */
   public static void loadJobCategories(DatabaseService service, Map<Object, Object> storage) {
      String[] names = service.query(QUERY_JOB_CATEGORIES).getRows().stream()
            .map(row -> String.valueOf(row.get(NAME_COLUMN)))
            .toArray(String[]::new);
      storage.put(DbHookFlows.Data.JOB_CATEGORIES_KEY, names);
   }

}
