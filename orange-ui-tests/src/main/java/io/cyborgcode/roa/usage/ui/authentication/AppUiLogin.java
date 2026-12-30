package io.cyborgcode.roa.usage.ui.authentication;

import static io.cyborgcode.roa.ui.config.UiConfigHolder.getUiConfig;

import io.cyborgcode.roa.ui.authentication.BaseLoginClient;
import io.cyborgcode.roa.ui.service.fluent.UiServiceFluent;
import io.cyborgcode.roa.usage.ui.elements.ButtonFields;
import io.cyborgcode.roa.usage.ui.elements.InputFields;
import io.cyborgcode.roa.usage.ui.elements.Pages;
import org.openqa.selenium.By;

/** Logs in through the login page of OrangeHRM. */
public class AppUiLogin extends BaseLoginClient {

    @Override
    protected <T extends UiServiceFluent<?>> void loginImpl(T uiService, String username, String password) {
        uiService.getNavigation().navigate(getUiConfig().baseUrl() + Pages.LOGIN.path());
        uiService.getInputField().insert(InputFields.USERNAME_FIELD, username);
        uiService.getInputField().insert(InputFields.PASSWORD_FIELD, password);
        uiService.getButtonField().click(ButtonFields.LOGIN_BUTTON);
    }

    @Override
    protected By successfulLoginElementLocator() {
        return ButtonFields.USER_MENU_BUTTON.locator();
    }
}
