package io.cyborgcode.playground.service;

import io.cyborgcode.roa.framework.annotation.Ring;
import io.cyborgcode.roa.framework.chain.FluentService;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.playground.ui.authentication.SiteGate;
import io.cyborgcode.playground.ui.model.LoginUser;

import static io.cyborgcode.playground.base.Rings.RING_OF_UI;
import static io.cyborgcode.playground.data.constants.AssertionMessages.LOGIN_LEAVES_LOGIN_PAGE;
import static io.cyborgcode.playground.data.constants.AssertionMessages.loginRequiredFor;
import static io.cyborgcode.playground.data.constants.TestConstants.Pages.LOGIN_PATH;
import static io.cyborgcode.playground.ui.elements.ButtonFields.LOGIN_BUTTON;
import static io.cyborgcode.playground.ui.elements.ButtonFields.USER_MENU;
import static io.cyborgcode.playground.ui.elements.LinkFields.LOGOUT_LINK;
import static io.cyborgcode.roa.ui.config.UiConfigHolder.getUiConfig;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Domain service for signing in to and out of OrangeHRM.
 *
 * <p>Registered as the "Login" ring via {@code @Ring} and accessed with
 * {@code quest.use(RING_OF_LOGIN)}. It drives the login page through the site gate and the user
 * menu, delegating element interaction to the UI ring ({@code RING_OF_UI}).
 *
 * <p>Tests that only need an authenticated session should use {@code @AuthenticateViaUi}; this ring
 * is for scenarios where signing in or out is the behaviour under test.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@Ring("Login")
public class LoginService extends FluentService {

   public LoginService login(LoginUser user) {
      openLoginPage();
      quest
            .use(RING_OF_UI)
            .insertion().insertData(user)
            .button().click(LOGIN_BUTTON);
      return this;
   }

   public LoginService submitEmptyLogin() {
      openLoginPage();
      quest
            .use(RING_OF_UI)
            .button().click(LOGIN_BUTTON);
      return this;
   }

   public LoginService openUserMenu() {
      quest
            .use(RING_OF_UI)
            .button().click(USER_MENU);
      return this;
   }

   public LoginService validateLogoutOffered() {
      quest
            .use(RING_OF_UI)
            .link().validateIsVisible(LOGOUT_LINK);
      return this;
   }

   /**
    * Clicks Logout in the user menu, which {@link #openUserMenu()} opened.
    *
    * @return this service for chaining
    */
   public LoginService logout() {
      quest
            .use(RING_OF_UI)
            .link().click(LOGOUT_LINK);
      return this;
   }

   public LoginService validateSignedIn() {
      quest
            .use(RING_OF_UI)
            .button().validateIsVisible(USER_MENU)
            .validate(() -> assertFalse(currentUrl().contains(LOGIN_PATH),
                  LOGIN_LEAVES_LOGIN_PAGE));
      return this;
   }

   public LoginService validateLoginRequiredFor(String pagePath) {
      quest
            .use(RING_OF_UI)
            .browser().navigate(getUiConfig().baseUrl() + pagePath)
            .button().validateIsVisible(LOGIN_BUTTON)
            .validate(() -> assertTrue(currentUrl().contains(LOGIN_PATH),
                  loginRequiredFor(pagePath)));
      return this;
   }

   private void openLoginPage() {
      quest
            .use(RING_OF_UI)
            .browser().navigate(SiteGate.withCredentials(getUiConfig().baseUrl() + LOGIN_PATH));
   }

   private String currentUrl() {
      return quest.artifact(RING_OF_UI, SmartWebDriver.class).getCurrentUrl();
   }

}
