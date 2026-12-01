package io.cyborgcode.playground.ui;

import io.cyborgcode.roa.ui.config.UiConfigHolder;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.events.EventFiringDecorator;
import org.openqa.selenium.support.events.WebDriverListener;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Scope;

import java.io.File;
import java.net.URI;

@Configuration
public class ChromeConfiguration {
    public static final Dimension DESKTOP_SIZE = new Dimension(1600, 1100);
    @Bean
    @Primary
    @Lazy
    @Scope("prototype")
    SmartWebDriver orangeChrome() throws Exception {
        var config = UiConfigHolder.getUiConfig();
        var options = new ChromeOptions();
        options.addArguments("--window-size=1600,1100", "--disable-dev-shm-usage", "--no-sandbox");
        if (config.headless()) {
            options.addArguments("--headless=new");
        }
        if (config.remoteDriverUrl() != null && !config.remoteDriverUrl().isBlank()) {
            return wrap(new RemoteWebDriver(URI.create(config.remoteDriverUrl()).toURL(), options));
        }

        String chrome = System.getenv("ORANGEHRM_CHROME_BINARY");
        if (chrome != null && !chrome.isBlank()) {
            options.setBinary(chrome);
        }
        var service = new ChromeDriverService.Builder();
        String chromedriver = System.getenv("ORANGEHRM_CHROMEDRIVER_BINARY");
        if (chromedriver != null && !chromedriver.isBlank()) {
            service.usingDriverExecutable(new File(chromedriver));
        }
        return wrap(new ChromeDriver(service.build(), options));
    }

    private static SmartWebDriver wrap(WebDriver driver) {
        driver.manage().window().setSize(DESKTOP_SIZE);
        // ROA 1.0.0-rc-3 expects an EventFiringDecorator when it unwraps drivers for CDP and reporting.
        return new SmartWebDriver(new EventFiringDecorator<>(new WebDriverListener() { }).decorate(driver));
    }
}
