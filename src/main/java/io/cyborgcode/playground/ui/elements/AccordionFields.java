package io.cyborgcode.playground.ui.elements;

import io.cyborgcode.playground.ui.types.OxdTypes;
import io.cyborgcode.roa.ui.components.base.ComponentType;
import io.cyborgcode.roa.ui.selenium.AccordionUiElement;
import org.openqa.selenium.By;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import java.util.function.Consumer;

public enum AccordionFields implements AccordionUiElement {
    LEAVE_FILTER(By.cssSelector(".oxd-table-filter"));

    private final By locator;

    AccordionFields(By locator) {
        this.locator = locator;
    }

    @Override public By locator() { return locator; }
    @Override public Enum<?> enumImpl() { return this; }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends ComponentType> T componentType() {
        return (T) OxdTypes.AccordionType.OXD_ACCORDION;
    }

    @Override
    public Consumer<SmartWebDriver> before() {
        return driver -> driver.getWait().until(ExpectedConditions.visibilityOfElementLocated(locator));
    }
}
