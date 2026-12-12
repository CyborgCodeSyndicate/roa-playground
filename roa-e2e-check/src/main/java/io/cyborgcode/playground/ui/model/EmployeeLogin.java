package io.cyborgcode.playground.ui.model;

import io.cyborgcode.roa.ui.annotations.InsertionElement;
import io.cyborgcode.playground.ui.elements.InputFields;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import static io.cyborgcode.playground.ui.elements.InputFields.Data.LOGIN_CONFIRM_PASSWORD_FIELD;
import static io.cyborgcode.playground.ui.elements.InputFields.Data.LOGIN_PASSWORD_FIELD;
import static io.cyborgcode.playground.ui.elements.InputFields.Data.LOGIN_USERNAME_FIELD;

/**
 * Login details entered on the PIM "Add Employee" page after switching on "Create Login Details".
 *
 * <p>Fields annotated with {@link InsertionElement} enable automatic form filling:
 * {@code quest.use(RING_OF_UI).insertion().insertData(login)} types the username, the password and
 * its confirmation in that order. The account keeps the default status (enabled).
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
public class EmployeeLogin {

   @InsertionElement(locatorClass = InputFields.class, elementEnum = LOGIN_USERNAME_FIELD, order = 1)
   private String username;

   @InsertionElement(locatorClass = InputFields.class, elementEnum = LOGIN_PASSWORD_FIELD, order = 2)
   private String password;

   @InsertionElement(locatorClass = InputFields.class, elementEnum = LOGIN_CONFIRM_PASSWORD_FIELD, order = 3)
   private String confirmPassword;

}
