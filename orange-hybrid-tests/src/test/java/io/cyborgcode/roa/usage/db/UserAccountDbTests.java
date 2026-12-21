package io.cyborgcode.roa.usage.db;

import io.cyborgcode.roa.db.annotations.DB;
import io.cyborgcode.roa.db.annotations.DbHook;
import io.cyborgcode.roa.db.query.QueryResponse;
import io.cyborgcode.roa.framework.annotation.Regression;
import io.cyborgcode.roa.framework.annotation.Smoke;
import io.cyborgcode.roa.framework.base.BaseQuest;
import io.cyborgcode.roa.framework.quest.Quest;
import io.cyborgcode.roa.usage.common.base.RequiresDatabase;
import io.cyborgcode.roa.usage.common.data.test_data.Data;
import io.cyborgcode.roa.usage.db.hooks.DbHookFlows;
import io.cyborgcode.roa.validator.core.Assertion;
import io.qameta.allure.Description;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.cyborgcode.roa.db.validator.DbAssertionTarget.NUMBER_ROWS;
import static io.cyborgcode.roa.db.validator.DbAssertionTarget.QUERY_RESULT;
import static io.cyborgcode.roa.framework.hooks.HookExecution.BEFORE;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_DB;
import static io.cyborgcode.roa.usage.db.extractors.DbResponsesJsonPaths.NUMBER_OF_ROWS;
import static io.cyborgcode.roa.usage.db.extractors.DbResponsesJsonPaths.USER_NAME;
import static io.cyborgcode.roa.usage.db.extractors.DbResponsesJsonPaths.USER_STATUS;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;

@DB
@DbHook(when = BEFORE, type = DbHookFlows.Data.LOAD_SEED_USER)
@RequiresDatabase
@DisplayName("User accounts")
class UserAccountDbTests extends BaseQuest {

   private static final int FIRST_ROW = 0;

   @Test
   @Smoke
   @Regression
   @Description("The supervisor's user account is active and belongs to an employee")
   void supervisorAccount_find_isActiveAndBelongsToEmployee(Quest quest) {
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
                        .build(),
                  Assertion.builder()
                        .target(QUERY_RESULT).key(USER_STATUS.getJsonPath(FIRST_ROW))
                        .type(IS).expected(true).soft(true)
                        .build())
            .complete();
   }

}
