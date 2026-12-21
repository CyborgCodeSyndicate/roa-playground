package io.cyborgcode.roa.usage.db.hooks;

import io.cyborgcode.roa.db.query.QueryResponse;
import io.cyborgcode.roa.db.service.DatabaseService;
import io.cyborgcode.roa.usage.common.data.test_data.Data;

import java.util.Map;

import static io.cyborgcode.roa.usage.common.data.constants.TestConstants.Db.NAME_COLUMN;
import static io.cyborgcode.roa.usage.db.queries.AppQueries.Params.USERNAME;
import static io.cyborgcode.roa.usage.db.queries.AppQueries.QUERY_ACTIVE_USER_WITH_EMPLOYEE;
import static io.cyborgcode.roa.usage.db.queries.AppQueries.QUERY_JOB_CATEGORIES;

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
