package io.cyborgcode.playground.ui.authentication;

import static io.cyborgcode.roa.ui.config.UiConfigHolder.getUiConfig;

import io.cyborgcode.playground.ui.elements.ButtonFields;
import io.cyborgcode.playground.ui.elements.InputFields;
import io.cyborgcode.playground.ui.elements.Screens;
import io.cyborgcode.roa.ui.authentication.BaseLoginClient;
import io.cyborgcode.roa.ui.components.input.SensitiveData;
import io.cyborgcode.roa.ui.service.fluent.SuperUiServiceFluent;
import io.cyborgcode.roa.ui.service.fluent.UiServiceFluent;
import org.openqa.selenium.By;

public final class OrangeUiLogin extends BaseLoginClient {
   public static final By DASHBOARD = By.cssSelector(".orangehrm-dashboard-grid");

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
            .insertSensitive(InputFields.PASSWORD, SensitiveData.of(password))
            .getButtonField()
            .click(ButtonFields.LOGIN);
   }

   @Override
   protected By successfulLoginElementLocator() {
      return DASHBOARD;
   }
}
