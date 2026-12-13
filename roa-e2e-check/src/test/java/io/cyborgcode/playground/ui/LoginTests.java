package io.cyborgcode.playground.ui;

import io.cyborgcode.roa.framework.annotation.Craft;
import io.cyborgcode.roa.framework.annotation.Regression;
import io.cyborgcode.roa.framework.annotation.Smoke;
import io.cyborgcode.roa.framework.base.BaseQuest;
import io.cyborgcode.roa.framework.quest.Quest;
import io.cyborgcode.roa.ui.annotations.AuthenticateViaUi;
import io.cyborgcode.roa.ui.annotations.UI;
import io.cyborgcode.playground.data.creator.DataCreator;
import io.cyborgcode.playground.ui.authentication.AdminCredentials;
import io.cyborgcode.playground.ui.authentication.AppUiLogin;
import io.cyborgcode.playground.ui.elements.AlertFields;
import io.cyborgcode.playground.ui.elements.ButtonFields;
import io.cyborgcode.playground.ui.elements.InputFields;
import io.cyborgcode.playground.ui.model.LoginUser;
import io.qameta.allure.Description;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static io.cyborgcode.playground.base.Rings.RING_OF_LOGIN;
import static io.cyborgcode.playground.base.Rings.RING_OF_UI;
import static io.cyborgcode.playground.data.constants.TestConstants.Login.INVALID_CREDENTIALS;
import static io.cyborgcode.playground.data.constants.TestConstants.Login.REQUIRED;
import static io.cyborgcode.playground.data.constants.TestConstants.Pages.EMPLOYEE_LIST_PATH;
import static io.cyborgcode.playground.data.constants.TestConstants.Tags.SHARED;

/**
 * Authentication tests: refused logins and logout.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@UI
@DisplayName("Login and logout tests")
class LoginTests extends BaseQuest {

   @Test
   @Tag(SHARED)
   @Smoke
   @Regression
   @Description("A wrong password keeps the user on the login page with 'Invalid credentials'")
   void login_wrongPassword_showsInvalidCredentials(Quest quest,
         @Craft(model = DataCreator.Data.ADMIN_WRONG_PASSWORD) LoginUser user) {
      quest
            .use(RING_OF_LOGIN)
            .login(user)
            .drop()
            .use(RING_OF_UI)
            .alert().validateIsVisible(AlertFields.LOGIN_ERROR_ALERT)
            .alert().validateValue(AlertFields.LOGIN_ERROR_ALERT, INVALID_CREDENTIALS)
            .button().validateIsVisible(ButtonFields.LOGIN_BUTTON)
            .complete();
   }

   @Test
   @Regression
   @Description("Submitting the login form empty marks Username and Password as required without the "
         + "invalid credentials alert")
   void login_emptyCredentials_marksFieldsRequired(Quest quest) {
      quest
            .use(RING_OF_LOGIN)
            .submitEmptyLogin()
            .drop()
            .use(RING_OF_UI)
            .input().validateErrorMessage(InputFields.USERNAME_FIELD, REQUIRED, true)
            .input().validateErrorMessage(InputFields.PASSWORD_FIELD, REQUIRED, true)
            .alert().validateIsHidden(AlertFields.LOGIN_ERROR_PRESENCE)
            .complete();
   }

   @Test
   @Tag(SHARED)
   @Smoke
   @Regression
   @Description("The user menu offers Logout; after logout the employee list is no longer reachable "
         + "without logging in again")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = AppUiLogin.class)
   void logout_adminSession_requiresLoginAgain(Quest quest) {
      quest
            .use(RING_OF_LOGIN)
            .openUserMenu()
            .validateLogoutOffered()
            .logout()
            .validateLoginRequiredFor(EMPLOYEE_LIST_PATH)
            .complete();
   }

}
