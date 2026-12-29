package io.cyborgcode.roa.usage.ui.functions;

import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** What elements and pages share: readiness waits, which fail the step when they time out, and the page itself. */
public final class SharedUiFunctions {

    private static final By LOADING_SPINNER = By.cssSelector(".oxd-loading-spinner");
    private static final By SUCCESS_MESSAGE = By.cssSelector(".oxd-toast--success");
    private static final By HEADING = By.cssSelector(".orangehrm-main-title");
    private static final Dimension DESKTOP_SIZE = new Dimension(1600, 1100);

    private SharedUiFunctions() {
    }

    public static void waitForLoadingToFinish(SmartWebDriver driver) {
        driver.getWait().until(ExpectedConditions.invisibilityOfElementLocated(LOADING_SPINNER));
    }

    public static void waitForSuccessMessage(SmartWebDriver driver) {
        driver.getWait().until(ExpectedConditions.visibilityOfElementLocated(SUCCESS_MESSAGE));
    }

    /** Call it after navigating, which maximizes: to a headless browser that means 800x600, where lists turn into cards. */
    public static void useDesktopWindow(SmartWebDriver driver) {
        driver.manage().window().setSize(DESKTOP_SIZE);
    }

    public static String headingOf(SmartWebDriver driver) {
        return driver.findSmartElement(HEADING).getText();
    }
}
