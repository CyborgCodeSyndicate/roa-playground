package io.cyborgcode.playground.ui.authentication;

import io.cyborgcode.playground.data.test_data.Environment;
import io.cyborgcode.playground.ui.ChromeConfiguration;
import io.cyborgcode.playground.ui.elements.ButtonFields;
import io.cyborgcode.playground.ui.elements.InputFields;
import io.cyborgcode.playground.ui.elements.Screens;
import io.cyborgcode.roa.ui.authentication.BaseLoginClient;
import io.cyborgcode.roa.ui.service.fluent.SuperUiServiceFluent;
import io.cyborgcode.roa.ui.service.fluent.UiServiceFluent;
import org.openqa.selenium.By;
import org.openqa.selenium.HasAuthentication;
import org.openqa.selenium.UsernameAndPassword;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.decorators.Decorated;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static io.cyborgcode.roa.ui.config.UiConfigHolder.getUiConfig;

public final class OrangeUiLogin extends BaseLoginClient {
    public static final By DASHBOARD = By.cssSelector(".orangehrm-dashboard-grid");

    @Override
    public void login(SuperUiServiceFluent<?> ui, String user, String password, boolean cache) {
        Environment.siteCredentials().ifPresent(credentials -> {
            WebDriver driver = undecorated(ui);
            if (!(driver instanceof HasAuthentication auth)) {
                throw new IllegalStateException("The shared deployment needs native Chrome HTTP authentication.");
            }
            auth.register(Environment::isSharedOrigin,
                    UsernameAndPassword.of(credentials.user(), credentials.password()));
        });
        super.login(ui, user, password, cache);
    }

    @Override
    protected <T extends UiServiceFluent<?>> void loginImpl(T ui, String username, String password) {
        ui.getNavigation().navigate(getUiConfig().baseUrl() + Screens.LOGIN.path());
        WebDriver driver = undecorated((SuperUiServiceFluent<?>) ui);
        driver.manage().window().setSize(ChromeConfiguration.DESKTOP_SIZE);
        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.visibilityOfElementLocated(InputFields.USERNAME.locator()))
                .sendKeys(username);
        driver.findElement(InputFields.PASSWORD.locator()).sendKeys(password);
        ui.getButtonField().click(ButtonFields.LOGIN);
    }

    @Override
    protected By successfulLoginElementLocator() {
        return DASHBOARD;
    }

    private static WebDriver undecorated(SuperUiServiceFluent<?> ui) {
        return (WebDriver) ((Decorated<?>) ui.getDriver().getOriginal()).getOriginal();
    }
}
