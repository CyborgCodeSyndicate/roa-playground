package io.cyborgcode.playground.ui;

import io.cyborgcode.playground.data.creator.DataCreator;
import io.cyborgcode.playground.ui.authentication.AdminCredentials;
import io.cyborgcode.playground.ui.authentication.AppUiLogin;
import io.cyborgcode.playground.ui.model.Employee;
import io.cyborgcode.roa.framework.annotation.Craft;
import io.cyborgcode.roa.framework.annotation.Regression;
import io.cyborgcode.roa.framework.annotation.Smoke;
import io.cyborgcode.roa.framework.base.BaseQuest;
import io.cyborgcode.roa.framework.quest.Quest;
import io.cyborgcode.roa.ui.annotations.AuthenticateViaUi;
import io.cyborgcode.roa.ui.annotations.UI;
import io.qameta.allure.Description;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static io.cyborgcode.playground.base.Rings.RING_OF_ADD_EMPLOYEE_FORM;
import static io.cyborgcode.playground.data.constants.TestConstants.Tags.SHARED;

/**
 * Add Employee form tests: how its fields behave while being filled in, without saving an employee.
 *
 * <p>Nothing is saved, so the tests need no cleaner. Saving employees is covered by {@code EmployeeTests}.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@UI
@DisplayName("Add Employee form tests")
class AddEmployeeFormTests extends BaseQuest {

   @Test
   @Regression
   @Description("A typed first name is read back from the enabled field; once cleared, Save stays enabled "
         + "and saving flags the field with an error")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = AppUiLogin.class)
   void addEmployeeForm_clearFirstName_flagsItRequired(Quest quest,
         @Craft(model = DataCreator.Data.EMPLOYEE) Employee employee) {
      quest
            .use(RING_OF_ADD_EMPLOYEE_FORM)
            .openForm()
            .typeFirstName(employee.getFirstName())
            .validateFirstNameHolds(employee.getFirstName())
            .clearFirstName()
            .validateSaveEnabled()
            .submit()
            .validateFirstNameRequired()
            .complete();
   }

   @Test
   @Tag(SHARED)
   @Smoke
   @Regression
   @Description("Create Login Details can be switched on, which enables the username field, and switched off again")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = AppUiLogin.class)
   void addEmployeeForm_switchLoginDetails_onAndOff(Quest quest) {
      quest
            .use(RING_OF_ADD_EMPLOYEE_FORM)
            .openForm()
            .validateLoginDetailsStartOff()
            .switchLoginDetailsOn()
            .validateLoginDetailsOn()
            .switchLoginDetailsOff()
            .validateLoginDetailsOff()
            .complete();
   }

}
