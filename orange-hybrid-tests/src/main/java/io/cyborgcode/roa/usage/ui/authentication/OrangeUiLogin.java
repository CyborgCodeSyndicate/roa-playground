package io.cyborgcode.roa.usage.ui.authentication;

import static io.cyborgcode.roa.ui.config.UiConfigHolder.getUiConfig;

import io.cyborgcode.roa.ui.authentication.BaseLoginClient;
import io.cyborgcode.roa.ui.service.fluent.SuperUiServiceFluent;
import io.cyborgcode.roa.ui.service.fluent.UiServiceFluent;
import io.cyborgcode.roa.usage.ui.elements.ButtonFields;
import io.cyborgcode.roa.usage.ui.elements.InputFields;
import io.cyborgcode.roa.usage.ui.elements.Screens;
import org.openqa.selenium.By;

public final class OrangeUiLogin extends BaseLoginClient {

    private static final By DASHBOARD = By.cssSelector(".orangehrm-dashboard-grid");

    @Override
    public void login(SuperUiServiceFluent<?> ui, String user, String password, boolean cache) {
        SiteAuthentication.register(ui);
        super.login(ui, user, password, cache);
    }

    @Override
    protected <T extends UiServiceFluent<?>> void loginImpl(T ui, String username, String password) {
        ui.getNavigation().navigate(getUiConfig().baseUrl() + Screens.LOGIN.path());
        ui.getInputField()
                .insert(InputFields.USERNAME, username)
                .getInputField()
                .insert(InputFields.PASSWORD, password)
                .getButtonField()
                .click(ButtonFields.LOGIN);
    }

    @Override
    protected By successfulLoginElementLocator() {
        return DASHBOARD;
    }
}
