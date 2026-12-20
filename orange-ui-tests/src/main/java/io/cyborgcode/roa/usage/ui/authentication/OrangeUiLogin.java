package io.cyborgcode.roa.usage.ui.authentication;

import io.cyborgcode.roa.ui.authentication.BaseLoginClient;
import io.cyborgcode.roa.ui.components.input.SensitiveData;
import io.cyborgcode.roa.ui.service.fluent.SuperUiServiceFluent;
import io.cyborgcode.roa.ui.service.fluent.UiServiceFluent;
import io.cyborgcode.roa.usage.common.data.test_data.Data;
import io.cyborgcode.roa.usage.ui.elements.ButtonFields;
import io.cyborgcode.roa.usage.ui.elements.InputFields;
import io.cyborgcode.roa.usage.ui.model.Screens;
import java.net.URI;
import java.util.List;
import java.util.Optional;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.devtools.HasDevTools;
import org.openqa.selenium.devtools.v158.fetch.Fetch;
import org.openqa.selenium.devtools.v158.fetch.model.AuthChallengeResponse;
import org.openqa.selenium.devtools.v158.fetch.model.RequestPattern;
import org.openqa.selenium.devtools.v158.fetch.model.RequestStage;
import org.openqa.selenium.remote.Augmenter;
import org.openqa.selenium.support.decorators.Decorated;

import static io.cyborgcode.roa.ui.config.UiConfigHolder.getUiConfig;

/**
 * Origin-scoped site authentication followed by the OrangeHRM login form.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public final class OrangeUiLogin extends BaseLoginClient {
   @Override
   public void login(SuperUiServiceFluent<?> ui, String user, String password, boolean cache) {
      WebDriver browser = (WebDriver) ((Decorated<?>) ui.getDriver().getOriginal()).getOriginal();
      if (new Augmenter().augment(browser) instanceof HasDevTools authentication) {
         var tools = authentication.getDevTools();
         tools.createSessionIfThereIsNotOne();
         // Authenticate at request stage only; response pausing conflicts with body capture under load.
         tools.addListener(Fetch.requestPaused(), request -> tools.send(Fetch.continueRequest(
               request.getRequestId(), Optional.empty(), Optional.empty(), Optional.empty(),
               Optional.empty(), Optional.empty())));
         tools.addListener(Fetch.authRequired(), request -> {
            boolean allowed = sameOrigin(URI.create(request.getRequest().getUrl()));
            tools.send(Fetch.continueWithAuth(request.getRequestId(), new AuthChallengeResponse(
                  allowed ? AuthChallengeResponse.Response.PROVIDECREDENTIALS :
                        AuthChallengeResponse.Response.CANCELAUTH,
                  allowed ? Optional.of(Data.testData().siteUsername()) : Optional.empty(),
                  allowed ? Optional.of(Data.testData().sitePassword()) : Optional.empty())));
         });
         tools.send(Fetch.enable(Optional.of(List.of(new RequestPattern(Optional.empty(), Optional.empty(),
               Optional.of(RequestStage.REQUEST)))), Optional.of(true)));
      } else {

         throw new IllegalStateException("The selected browser does not support site HTTP authentication.");
      }
      super.login(ui, user, password, cache);
   }

   private static boolean sameOrigin(URI uri) {
      var configured = URI.create(getUiConfig().baseUrl());
      return configured.getScheme().equalsIgnoreCase(uri.getScheme())
            && configured.getHost().equalsIgnoreCase(uri.getHost()) && configured.getPort() == uri.getPort();
   }

   @Override
   protected <T extends UiServiceFluent<?>> void loginImpl(T ui, String username, String password) {
      ui
            .getNavigation().navigate(getUiConfig().baseUrl() + Screens.LOGIN.path());
      ui
            .getInputField().insertSensitive(InputFields.USERNAME, SensitiveData.of(username))
            .getInputField().insertSensitive(InputFields.PASSWORD, SensitiveData.of(password))
            .getButtonField().click(ButtonFields.LOGIN);
   }

   @Override
   protected By successfulLoginElementLocator() {
      return By.cssSelector(".orangehrm-dashboard-grid");
   }
}
