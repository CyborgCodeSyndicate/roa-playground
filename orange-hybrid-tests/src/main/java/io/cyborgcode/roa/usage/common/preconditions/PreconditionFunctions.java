package io.cyborgcode.roa.usage.common.preconditions;

import io.cyborgcode.roa.framework.quest.SuperQuest;
import io.cyborgcode.roa.usage.api.dto.request.CreateJobTitleDto;
import io.cyborgcode.roa.usage.ui.authentication.SiteAuthentication;
import io.cyborgcode.roa.usage.ui.model.Employee;
import io.cyborgcode.roa.validator.core.Assertion;

import static io.cyborgcode.roa.api.validator.RestAssertionTarget.STATUS;
import static io.cyborgcode.roa.usage.api.AppEndpoints.CREATE_JOB_TITLE;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_API;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_EMPLOYEES;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_UI;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;
import static org.apache.http.HttpStatus.SC_OK;

/**
 * Implementation of the journeys in {@link Preconditions}.
 *
 * <p>Each function sets up state through the rings of the quest that runs the test, so the setup shows
 * in the test report like the test's own steps.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public final class PreconditionFunctions {

   private PreconditionFunctions() {
   }

   /**
    * Opens the login page, with the deployment's HTTP Basic login when it has one.
    *
    * @param quest The active quest.
    */
   public static void openLoginPage(SuperQuest quest) {
      SiteAuthentication.openLoginPage(quest.use(RING_OF_UI).browser()::navigate);
   }

   public static void createEmployee(SuperQuest quest, Employee employee) {
      quest
            .use(RING_OF_EMPLOYEES)
            .addEmployee(employee);
   }

   public static void createJobTitleViaApi(SuperQuest quest, CreateJobTitleDto jobTitle) {
      quest
            .use(RING_OF_API)
            .requestAndValidate(CREATE_JOB_TITLE, jobTitle,
                  Assertion.builder().target(STATUS).type(IS).expected(SC_OK).build());
   }

}
