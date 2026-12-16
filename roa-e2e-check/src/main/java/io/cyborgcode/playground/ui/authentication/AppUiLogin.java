package io.cyborgcode.playground.ui.authentication;

import io.cyborgcode.roa.ui.authentication.BaseLoginClient;
import io.cyborgcode.roa.ui.service.fluent.SuperUiServiceFluent;
import io.cyborgcode.roa.ui.service.fluent.UiServiceFluent;
import io.cyborgcode.playground.ui.elements.ButtonFields;
import io.cyborgcode.playground.ui.elements.InputFields;
import org.openqa.selenium.By;

/**
 * OrangeHRM login implementation used by ROA {@code @AuthenticateViaUi}.
 *
 * <p>Opens the login page through the {@link SiteAuthentication}, submits the username and password and treats the user
 * menu in the top bar as proof of a successful login.
 *
 * <p>With {@code cacheCredentials = true} ROA restores a cached session instead: it opens the page the
 * user landed on after logging in and adds the session cookies there. A new browser would be refused
 * by the site on that page, so {@link #login} opens the login page before ROA logs in or restores the session.
 *
 * <pre>{@code
 * @Test
 * @AuthenticateViaUi(credentials = AdminCredentials.class, type = AppUiLogin.class)
 * void myTest(Quest quest) {
 *     // Test begins with user authenticated
 * }
 * }</pre>
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public class AppUiLogin extends BaseLoginClient {

   @Override
   public void login(SuperUiServiceFluent<?> uiService, String username, String password, boolean cache) {
      SiteAuthentication.openLoginPage(uiService.getNavigation()::navigate);
      super.login(uiService, username, password, cache);
   }

   @Override
   protected <T extends UiServiceFluent<?>> void loginImpl(T uiService, String username, String password) {
      uiService
            .getInputField().insert(InputFields.USERNAME_FIELD, username)
            .getInputField().insert(InputFields.PASSWORD_FIELD, password)
            .getButtonField().click(ButtonFields.LOGIN_BUTTON);
   }

   @Override
   protected By successfulLoginElementLocator() {
      return By.cssSelector(".oxd-userdropdown-tab");
   }

}
