package io.cyborgcode.roa.usage.ui.authentication;

import io.cyborgcode.roa.usage.common.data.test_data.Data;

import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.function.Consumer;

import static io.cyborgcode.roa.usage.common.data.constants.TestConstants.Pages.LOGIN_PATH;
import static io.cyborgcode.roa.ui.config.UiConfigHolder.getUiConfig;

/**
 * HTTP Basic Authentication that the web server asks for before it serves OrangeHRM.
 *
 * <p>Every request needs the site credentials from {@code test_data} ({@code site.username},
 * {@code site.password}) before the OrangeHRM login is reached:
 *
 * <ul>
 *   <li>each new browser opens the login page once with {@link #openLoginPage(Consumer)}; the browser then
 *       answers later challenges of the same host itself, so every other URL stays free of credentials,
 *   <li>API calls send the {@link #authorizationHeader()} value as the {@code Authorization} header.
 * </ul>
 *
 * <p>Leave {@code site.username} empty for an OrangeHRM without it; no site credentials are then sent.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public final class SiteAuthentication {

   private static final String BASIC_SCHEME = "Basic ";

   private SiteAuthentication() {
   }

   /**
    * Tells whether site credentials are configured.
    *
    * @return false when {@code site.username} is missing or empty
    */
   public static boolean isProtected() {
      String username = Data.testData().siteUsername();
      return username != null && !username.isBlank();
   }

   /**
    * Opens the login page with the site credentials in the URL.
    *
    * <p>Do not open the login page again afterwards: on a second load OrangeHRM can show raw translation keys
    * such as {@code general.required}. The URL keeps the credentials until the login is submitted.
    *
    * <p>A browser error contains the URL and with it the password. It is therefore replaced by an error that
    * names only its type.
    *
    * @param browser opens a URL in the browser, such as {@code driver::get}
    */
   public static void openLoginPage(Consumer<String> browser) {
      String loginPage = getUiConfig().baseUrl() + LOGIN_PATH;
      if (!isProtected()) {
         browser.accept(loginPage);
         return;
      }
      URI page = URI.create(loginPage);
      String pageWithCredentials = withCredentials(page);
      try {
         browser.accept(pageWithCredentials);
      } catch (RuntimeException e) {
         throw new IllegalStateException(
               "Cannot open the login page of " + page.getHost() + ": " + e.getClass().getSimpleName());
      }
   }

   /**
    * Returns the {@code Authorization} header value for the site.
    *
    * @return {@code Basic <base64(user:password)>}
    */
   public static String authorizationHeader() {
      return BASIC_SCHEME + Base64.getEncoder().encodeToString(credentials().getBytes(StandardCharsets.UTF_8));
   }

   private static String withCredentials(URI page) {
      try {
         return new URI(page.getScheme(), credentials(), page.getHost(), page.getPort(), page.getPath(), null, null)
               .toString();
      } catch (URISyntaxException e) {
         throw new IllegalStateException("Cannot add the site credentials to the login page URL of " + page.getHost());
      }
   }

   private static String credentials() {
      return Data.testData().siteUsername() + ":" + Data.testData().sitePassword();
   }

}
