package io.cyborgcode.playground.db;

import io.cyborgcode.playground.base.RequiresDatabase;
import io.cyborgcode.playground.data.test_data.Data;
import io.cyborgcode.playground.db.hooks.DbHookFlows;
import io.cyborgcode.playground.db.queries.AppQueries.Params;
import io.cyborgcode.roa.db.annotations.DB;
import io.cyborgcode.roa.db.annotations.DbHook;
import io.cyborgcode.roa.db.query.QueryResponse;
import io.cyborgcode.roa.db.storage.StorageKeysDb;
import io.cyborgcode.roa.framework.annotation.Regression;
import io.cyborgcode.roa.framework.annotation.Smoke;
import io.cyborgcode.roa.framework.base.BaseQuest;
import io.cyborgcode.roa.framework.quest.Quest;
import io.cyborgcode.roa.validator.core.Assertion;
import io.qameta.allure.Description;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static io.cyborgcode.playground.base.Rings.RING_OF_DB;
import static io.cyborgcode.playground.data.constants.TestConstants.Db.EMPLOYEE_NAME_COLUMNS;
import static io.cyborgcode.playground.data.constants.TestConstants.Roles.ADMIN;
import static io.cyborgcode.playground.data.constants.TestConstants.Tags.SHARED;
import static io.cyborgcode.playground.db.extractors.DbResponsesJsonPaths.COLUMN_NAMES;
import static io.cyborgcode.playground.db.extractors.DbResponsesJsonPaths.EMPLOYEE_FIRST_NAME;
import static io.cyborgcode.playground.db.extractors.DbResponsesJsonPaths.EMPLOYEE_LAST_NAME;
import static io.cyborgcode.playground.db.extractors.DbResponsesJsonPaths.NUMBER_OF_ROWS;
import static io.cyborgcode.playground.db.extractors.DbResponsesJsonPaths.USER_DELETED;
import static io.cyborgcode.playground.db.extractors.DbResponsesJsonPaths.USER_NAME;
import static io.cyborgcode.playground.db.extractors.DbResponsesJsonPaths.USER_ROLE_NAME;
import static io.cyborgcode.playground.db.extractors.DbResponsesJsonPaths.USER_STATUS;
import static io.cyborgcode.playground.db.queries.AppQueries.QUERY_ACTIVE_USERS_WITHOUT_EMPLOYEE;
import static io.cyborgcode.playground.db.queries.AppQueries.QUERY_DUPLICATE_EMPLOYEE_IDS;
import static io.cyborgcode.playground.db.queries.AppQueries.QUERY_EMPLOYEE_BY_EMPLOYEE_ID;
import static io.cyborgcode.playground.db.queries.AppQueries.QUERY_USER_WITH_ROLE;
import static io.cyborgcode.roa.db.validator.DbAssertionTarget.COLUMNS;
import static io.cyborgcode.roa.db.validator.DbAssertionTarget.NUMBER_ROWS;
import static io.cyborgcode.roa.db.validator.DbAssertionTarget.QUERY_RESULT;
import static io.cyborgcode.roa.framework.hooks.HookExecution.AFTER;
import static io.cyborgcode.roa.framework.hooks.HookExecution.BEFORE;
import static io.cyborgcode.roa.validator.core.AssertionTypes.CONTAINS_ALL;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;

/**
 * Database-only checks of the seeded data and of data integrity.
 *
 * <p>The tests only read, so they are safe on the shared environment. They show
 * {@code queryAndValidate}, {@code query} followed by {@code validate} on the stored result, and a
 * class-level {@code @DbHook} whose result the test reads with {@code hookData}, an {@code AFTER} hook
 * that checks the seeded user is still active, and a {@code COLUMNS} assertion on the column names a
 * query returns. The integrity queries
 * return the rows that break a rule, so the expected row count is 0.
 *
 * <p>The database is reached through an SSH tunnel; see {@link RequiresDatabase}.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@DB
@DbHook(when = BEFORE, type = DbHookFlows.Data.LOAD_SEED_USER)
@DbHook(when = AFTER, type = DbHookFlows.Data.VERIFY_SEED_USER_ACTIVE)
@RequiresDatabase
@DisplayName("Seed data and integrity in the database")
class SeedDataDbTests extends BaseQuest {

   private static final int FIRST_ROW = 0;

   @Test
   @Regression
   @Description("The seeded employee is stored once in hs_hr_employee with its names")
   void seedEmployee_storedOnceWithNames(Quest quest) {
      quest
            .use(RING_OF_DB)
            .queryAndValidate(QUERY_EMPLOYEE_BY_EMPLOYEE_ID.withParam(Params.EMPLOYEE_ID, Data.testData().seedEmployeeId()),
                  Assertion.builder()
                        .target(NUMBER_ROWS).key(NUMBER_OF_ROWS.getJsonPath())
                        .type(IS).expected(1)
                        .build(),
                  Assertion.builder()
                        .target(QUERY_RESULT).key(EMPLOYEE_FIRST_NAME.getJsonPath(FIRST_ROW))
                        .type(IS).expected(Data.testData().seedEmployeeFirstName()).soft(true)
                        .build(),
                  Assertion.builder()
                        .target(QUERY_RESULT).key(EMPLOYEE_LAST_NAME.getJsonPath(FIRST_ROW))
                        .type(IS).expected(Data.testData().seedEmployeeLastName()).soft(true)
                        .build(),
                  Assertion.builder()
                        .target(COLUMNS).key(COLUMN_NAMES.getJsonPath())
                        .type(CONTAINS_ALL).expected(EMPLOYEE_NAME_COLUMNS).soft(true)
                        .build())
            .complete();
   }

   @Test
   @Regression
   @Description("The admin user is enabled, not deleted and has the Admin role")
   void adminUser_enabledWithAdminRole(Quest quest) {
      quest
            .use(RING_OF_DB)
            .query(QUERY_USER_WITH_ROLE.withParam(Params.USERNAME, Data.testData().username()))
            .validate(retrieve(StorageKeysDb.DB, QUERY_USER_WITH_ROLE, QueryResponse.class),
                  Assertion.builder()
                        .target(NUMBER_ROWS).key(NUMBER_OF_ROWS.getJsonPath())
                        .type(IS).expected(1)
                        .build(),
                  Assertion.builder()
                        .target(QUERY_RESULT).key(USER_ROLE_NAME.getJsonPath(FIRST_ROW))
                        .type(IS).expected(ADMIN).soft(true)
                        .build(),
                  Assertion.builder()
                        .target(QUERY_RESULT).key(USER_STATUS.getJsonPath(FIRST_ROW))
                        .type(IS).expected(true).soft(true)
                        .build(),
                  Assertion.builder()
                        .target(QUERY_RESULT).key(USER_DELETED.getJsonPath(FIRST_ROW))
                        .type(IS).expected(false).soft(true)
                        .build())
            .complete();
   }

   @Test
   @Tag(SHARED)
   @Smoke
   @Regression
   @Description("The seeded user loaded once by the class's database hook is active and linked to an employee")
   void seedUser_loadedByHook_linkedToEmployee(Quest quest) {
      QueryResponse seedUser = hookData(DbHookFlows.Data.SEED_USER_KEY, QueryResponse.class);
      quest
            .use(RING_OF_DB)
            .validate(seedUser,
                  Assertion.builder()
                        .target(NUMBER_ROWS).key(NUMBER_OF_ROWS.getJsonPath())
                        .type(IS).expected(1)
                        .build(),
                  Assertion.builder()
                        .target(QUERY_RESULT).key(USER_NAME.getJsonPath(FIRST_ROW))
                        .type(IS).expected(Data.testData().seedUserUsername()).soft(true)
                        .build())
            .complete();
   }

   @Test
   @Regression
   @Description("No Employee Id is used by more than one employee")
   void employeeIds_haveNoDuplicates(Quest quest) {
      quest
            .use(RING_OF_DB)
            .queryAndValidate(QUERY_DUPLICATE_EMPLOYEE_IDS,
                  Assertion.builder()
                        .target(NUMBER_ROWS).key(NUMBER_OF_ROWS.getJsonPath())
                        .type(IS).expected(0)
                        .build())
            .complete();
   }

   @Test
   @Regression
   @Description("Every active system user belongs to an existing employee")
   void activeUsers_allLinkedToEmployees(Quest quest) {
      quest
            .use(RING_OF_DB)
            .queryAndValidate(QUERY_ACTIVE_USERS_WITHOUT_EMPLOYEE,
                  Assertion.builder()
                        .target(NUMBER_ROWS).key(NUMBER_OF_ROWS.getJsonPath())
                        .type(IS).expected(0)
                        .build())
            .complete();
   }

}
