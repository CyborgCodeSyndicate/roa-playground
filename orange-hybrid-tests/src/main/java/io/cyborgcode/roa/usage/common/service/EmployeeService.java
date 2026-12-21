package io.cyborgcode.roa.usage.common.service;

import io.cyborgcode.roa.framework.annotation.Ring;
import io.cyborgcode.roa.framework.chain.FluentService;
import io.cyborgcode.roa.usage.ui.model.Employee;

import static io.cyborgcode.roa.ui.config.UiConfigHolder.getUiConfig;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_UI;
import static io.cyborgcode.roa.usage.common.data.constants.TestConstants.Pages.ADD_EMPLOYEE_PATH;
import static io.cyborgcode.roa.usage.ui.elements.ButtonFields.SAVE_EMPLOYEE_BUTTON;

/**
 * Domain service for employee flows in the PIM module.
 *
 * <p>Registered as the "Employees" ring via {@code @Ring} and accessed with
 * {@code quest.use(RING_OF_EMPLOYEES)}. It delegates element interaction to the UI ring
 * ({@code RING_OF_UI}). A flow is added here only when a second test or journey needs it.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@Ring("Employees")
public class EmployeeService extends FluentService {

   /**
    * Adds the employee through the Add Employee form and waits for its Personal Details page.
    *
    * @param employee The employee to add.
    * @return this service for chaining
    */
   public EmployeeService addEmployee(Employee employee) {
      quest
            .use(RING_OF_UI)
            .browser().navigate(getUiConfig().baseUrl() + ADD_EMPLOYEE_PATH)
            .insertion().insertData(employee)
            .button().click(SAVE_EMPLOYEE_BUTTON);
      return this;
   }

}
