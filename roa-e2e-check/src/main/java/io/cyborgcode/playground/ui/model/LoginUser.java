package io.cyborgcode.playground.ui.model;

import io.cyborgcode.roa.ui.annotations.InsertionElement;
import io.cyborgcode.playground.ui.elements.InputFields;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import static io.cyborgcode.playground.ui.elements.InputFields.Data.PASSWORD_FIELD;
import static io.cyborgcode.playground.ui.elements.InputFields.Data.USERNAME_FIELD;

/**
 * Domain model of the credentials typed on the OrangeHRM login page.
 *
 * <p>Fields annotated with {@link InsertionElement} are typed into the Username and Password fields
 * by {@code quest.use(RING_OF_UI).insertion().insertData(user)}.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
public class LoginUser {

   @InsertionElement(locatorClass = InputFields.class, elementEnum = USERNAME_FIELD, order = 1)
   private String username;

   @InsertionElement(locatorClass = InputFields.class, elementEnum = PASSWORD_FIELD, order = 2)
   private String password;

}
