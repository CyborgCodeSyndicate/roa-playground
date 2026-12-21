package io.cyborgcode.roa.usage.ui;

import io.cyborgcode.roa.api.annotations.API;
import io.cyborgcode.roa.framework.annotation.Craft;
import io.cyborgcode.roa.framework.annotation.Regression;
import io.cyborgcode.roa.framework.annotation.Ripper;
import io.cyborgcode.roa.framework.base.BaseQuest;
import io.cyborgcode.roa.framework.quest.Quest;
import io.cyborgcode.roa.ui.annotations.AuthenticateViaUi;
import io.cyborgcode.roa.ui.annotations.UI;
import io.cyborgcode.roa.usage.common.data.cleaner.DataCleaner;
import io.cyborgcode.roa.usage.common.data.creator.DataCreator;
import io.cyborgcode.roa.usage.ui.authentication.AdminCredentials;
import io.cyborgcode.roa.usage.ui.authentication.AppUiLogin;
import io.cyborgcode.roa.usage.ui.model.Employee;
import io.qameta.allure.Description;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_EMPLOYEES;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_UI;
import static io.cyborgcode.roa.usage.ui.elements.InputFields.DETAILS_EMPLOYEE_ID_FIELD;
import static io.cyborgcode.roa.usage.ui.elements.InputFields.FIRST_NAME_FIELD;
import static io.cyborgcode.roa.usage.ui.elements.InputFields.LAST_NAME_FIELD;

@UI
@API
@DisplayName("Adding an employee")
class EmployeeUiTests extends BaseQuest {

   @Test
   @Regression
   @Description("After adding a new employee, HR lands on the employee's profile showing the name and Employee Id entered")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = AppUiLogin.class)
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_EMPLOYEES})
   void employee_add_opensProfileWithEnteredDetails(Quest quest,
         @Craft(model = DataCreator.Data.EMPLOYEE) Employee employee) {
      quest
            .use(RING_OF_EMPLOYEES)
            .addEmployee(employee)
            .drop()
            .use(RING_OF_UI)
            .input().validateValue(DETAILS_EMPLOYEE_ID_FIELD, employee.getEmployeeId(), true)
            .input().validateValue(FIRST_NAME_FIELD, employee.getFirstName(), true)
            .input().validateValue(LAST_NAME_FIELD, employee.getLastName(), true)
            .complete();
   }

}
