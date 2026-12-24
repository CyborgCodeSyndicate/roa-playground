package io.cyborgcode.roa.usage.ui;

import io.cyborgcode.roa.framework.annotation.Craft;
import io.cyborgcode.roa.framework.annotation.Journey;
import io.cyborgcode.roa.framework.annotation.Regression;
import io.cyborgcode.roa.framework.annotation.Smoke;
import io.cyborgcode.roa.framework.base.BaseQuest;
import io.cyborgcode.roa.framework.quest.Quest;
import io.cyborgcode.roa.ui.annotations.AuthenticateViaUi;
import io.cyborgcode.roa.ui.annotations.UI;
import io.cyborgcode.roa.usage.common.data.creator.DataCreator;
import io.cyborgcode.roa.usage.ui.authentication.AdminCredentials;
import io.cyborgcode.roa.usage.ui.authentication.AppUiLogin;
import io.cyborgcode.roa.usage.ui.elements.AlertFields;
import io.cyborgcode.roa.usage.ui.elements.ButtonFields;
import io.cyborgcode.roa.usage.ui.elements.LinkFields;
import io.cyborgcode.roa.usage.ui.model.LoginUser;
import io.qameta.allure.Description;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.cyborgcode.roa.ui.config.UiConfigHolder.getUiConfig;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_UI;
import static io.cyborgcode.roa.usage.common.data.constants.TestConstants.Login.INVALID_CREDENTIALS;
import static io.cyborgcode.roa.usage.common.data.constants.TestConstants.Pages.EMPLOYEE_LIST_PATH;
import static io.cyborgcode.roa.usage.common.preconditions.Preconditions.Data.LOGIN_PAGE_PRECONDITION;

@UI
@DisplayName("Login and logout")
class LoginUiTests extends BaseQuest {

   @Test
   @Smoke
   @Regression
   @Description("A user who mistypes the password stays on the login page and is told the credentials are invalid")
   @Journey(LOGIN_PAGE_PRECONDITION)
   void login_enterWrongPassword_showsInvalidCredentials(Quest quest,
         @Craft(model = DataCreator.Data.ADMIN_WRONG_PASSWORD) LoginUser user) {
      quest
            .use(RING_OF_UI)
            .insertion().insertData(user)
            .button().click(ButtonFields.LOGIN_BUTTON)
            .alert().validateIsVisible(AlertFields.LOGIN_ERROR_ALERT)
            .alert().validateValue(AlertFields.LOGIN_ERROR_ALERT, INVALID_CREDENTIALS, true)
            .button().validateIsVisible(ButtonFields.LOGIN_BUTTON, true)
            .complete();
   }

   @Test
   @Smoke
   @Regression
   @Description("After logging out, opening the employee list asks the user to log in again")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = AppUiLogin.class)
   void session_logOut_requiresLoginAgain(Quest quest) {
      quest
            .use(RING_OF_UI)
            .button().click(ButtonFields.USER_MENU)
            .link().click(LinkFields.LOGOUT_LINK)
            .browser().navigate(getUiConfig().baseUrl() + EMPLOYEE_LIST_PATH)
            .button().validateIsVisible(ButtonFields.LOGIN_BUTTON)
            .complete();
   }

}
