package io.cyborgcode.playground.ui.model;

import io.cyborgcode.roa.ui.annotations.InsertionElement;
import io.cyborgcode.playground.ui.elements.InputFields;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import static io.cyborgcode.playground.ui.elements.InputFields.Data.EMPLOYEE_ID_FIELD;
import static io.cyborgcode.playground.ui.elements.InputFields.Data.FIRST_NAME_FIELD;
import static io.cyborgcode.playground.ui.elements.InputFields.Data.LAST_NAME_FIELD;

/**
 * Domain model of an employee as entered on the PIM "Add Employee" page.
 *
 * <p>Fields annotated with {@link InsertionElement} enable automatic form filling:
 * {@code quest.use(RING_OF_UI).insertion().insertData(employee)} types the first name, last name
 * and Employee Id in that order. {@link #getFullName()} is the name lists show for the employee,
 * for example in the Admin users table.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
public class Employee {

   @InsertionElement(locatorClass = InputFields.class, elementEnum = FIRST_NAME_FIELD, order = 1)
   private String firstName;

   @InsertionElement(locatorClass = InputFields.class, elementEnum = LAST_NAME_FIELD, order = 2)
   private String lastName;

   @InsertionElement(locatorClass = InputFields.class, elementEnum = EMPLOYEE_ID_FIELD, order = 3)
   private String employeeId;

   public String getFullName() {
      return firstName + " " + lastName;
   }

}
