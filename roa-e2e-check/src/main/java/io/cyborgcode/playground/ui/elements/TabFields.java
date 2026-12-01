package io.cyborgcode.playground.ui.elements;

import io.cyborgcode.playground.ui.types.OxdTypes;
import io.cyborgcode.roa.ui.components.base.ComponentType;
import io.cyborgcode.roa.ui.selenium.TabUiElement;
import org.openqa.selenium.By;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import java.util.function.Consumer;

public enum TabFields implements TabUiElement {
    NEWSFEED(By.cssSelector(".oxd-tab-bar .oxd-tab-segment:first-child")),
    ANNIVERSARIES(By.cssSelector(".oxd-tab-bar .oxd-tab-segment:nth-child(2)"));

    private final By locator;

    TabFields(By locator) {
        this.locator = locator;
    }

    @Override public By locator() { return locator; }
    @Override public Enum<?> enumImpl() { return this; }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends ComponentType> T componentType() {
        return (T) OxdTypes.TabType.OXD_TAB;
    }

    @Override
    public Consumer<SmartWebDriver> before() {
        return driver -> driver.getWait().until(ExpectedConditions.visibilityOfElementLocated(locator));
    }
}
