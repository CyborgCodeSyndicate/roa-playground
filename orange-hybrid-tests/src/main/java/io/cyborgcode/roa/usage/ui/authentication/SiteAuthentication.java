package io.cyborgcode.roa.usage.ui.authentication;

import static io.cyborgcode.roa.ui.config.UiConfigHolder.getUiConfig;

import io.cyborgcode.roa.ui.service.fluent.SuperUiServiceFluent;
import io.cyborgcode.roa.usage.common.data.test_data.Data;
import java.net.URI;
import org.openqa.selenium.HasAuthentication;
import org.openqa.selenium.UsernameAndPassword;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.devtools.HasDevTools;
import org.openqa.selenium.remote.Augmenter;
import org.openqa.selenium.support.decorators.Decorated;

/** HTTP authentication required by the deployed OrangeHRM reverse proxy. */
public final class SiteAuthentication {

    private SiteAuthentication() {
    }

    /** Registers the proxy credentials for the configured UI origin; does nothing when none are set. */
    public static void register(SuperUiServiceFluent<?> ui) {
        if (Data.testData().siteUsername().isBlank()) {
            return;
        }
        WebDriver driver = (WebDriver) ((Decorated<?>) ui.getDriver().getOriginal()).getOriginal();
        var authentication =
                UsernameAndPassword.of(Data.testData().siteUsername(), Data.testData().sitePassword());
        if (driver instanceof HasAuthentication auth) {
            auth.register(SiteAuthentication::isConfiguredOrigin, authentication);
        } else if (new Augmenter().augment(driver) instanceof HasDevTools browser) {
            var devTools = browser.getDevTools();
            devTools.createSessionIfThereIsNotOne();
            devTools.getDomains().network()
                    .addAuthHandler(SiteAuthentication::isConfiguredOrigin, authentication);
        } else {
            throw new IllegalStateException("The browser session does not support HTTP authentication.");
        }
    }

    private static boolean isConfiguredOrigin(URI uri) {
        URI configured = URI.create(getUiConfig().baseUrl());
        return configured.getScheme().equalsIgnoreCase(uri.getScheme())
                && configured.getHost().equalsIgnoreCase(uri.getHost())
                && configured.getPort() == uri.getPort();
    }
}
