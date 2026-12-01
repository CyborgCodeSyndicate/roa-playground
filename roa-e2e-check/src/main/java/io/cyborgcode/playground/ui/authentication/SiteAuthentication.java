package io.cyborgcode.playground.ui.authentication;

import static io.cyborgcode.roa.ui.config.UiConfigHolder.getUiConfig;

import io.cyborgcode.playground.data.test_data.Data;
import io.cyborgcode.roa.ui.service.fluent.SuperUiServiceFluent;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Optional;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.openqa.selenium.HasAuthentication;
import org.openqa.selenium.UsernameAndPassword;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.devtools.HasDevTools;
import org.openqa.selenium.remote.Augmenter;
import org.openqa.selenium.support.decorators.Decorated;

/** HTTP authentication required by the deployed OrangeHRM reverse proxy. */
public final class SiteAuthentication {
   private SiteAuthentication() {}

   public static void register(SuperUiServiceFluent<?> ui) {
      SiteAuthentication.siteCredentials()
            .ifPresent(credentials -> {
               WebDriver driver =
                     (WebDriver) ((Decorated<?>) ui.getDriver().getOriginal()).getOriginal();
               var authentication =
                     UsernameAndPassword.of(credentials.getUser(), credentials.getPassword());
               if (driver instanceof HasAuthentication auth) {
                  auth.register(SiteAuthentication::isSharedOrigin, authentication);
               } else if (new Augmenter().augment(driver) instanceof HasDevTools browser) {
                  var devTools = browser.getDevTools();
                  devTools.createSessionIfThereIsNotOne();
                  devTools
                        .getDomains()
                        .network()
                        .addAuthHandler(SiteAuthentication::isSharedOrigin, authentication);
               } else {
                  throw new IllegalStateException(
                        "The browser session does not support HTTP authentication.");
               }
            });
   }

   public static Optional<SiteCredentials> siteCredentials() {
      if (Data.testData().siteUsername().isBlank()) {
         return Optional.empty();
      }
      return Optional.of(
            new SiteCredentials(Data.testData().siteUsername(), Data.testData().sitePassword()));
   }

   public static boolean isSharedOrigin(URI uri) {
      URI configured = URI.create(getUiConfig().baseUrl());
      return configured.getScheme().equalsIgnoreCase(uri.getScheme())
            && configured.getHost().equalsIgnoreCase(uri.getHost())
            && configured.getPort() == uri.getPort();
   }

   @Getter
   @AllArgsConstructor
   public static class SiteCredentials {
      private final String user;
      private final String password;

      public String basicHeader() {
         return "Basic "
               + Base64.getEncoder()
                     .encodeToString((user + ":" + password).getBytes(StandardCharsets.UTF_8));
      }
   }
}
