package io.cyborgcode.roa.usage.ui.elements;

import io.cyborgcode.roa.ui.components.base.ComponentType;
import io.cyborgcode.roa.ui.selenium.ButtonUiElement;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.usage.ui.types.ButtonFieldTypes;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import java.util.function.Consumer;

public enum ButtonFields implements ButtonUiElement {

    LOGIN(By.cssSelector("button[type=submit]"), ButtonFieldTypes.OXD_BUTTON),
    ADD_SKILL(By.cssSelector(".orangehrm-header-container button"), ButtonFieldTypes.OXD_BUTTON),
    SAVE_SKILL(By.cssSelector("button[type=submit]"), ButtonFieldTypes.OXD_BUTTON,
            driver -> {},
            driver -> driver.getWait().until(ExpectedConditions.urlContains(Screens.SKILLS.path())));

    private final By locator;
    private final ButtonFieldTypes componentType;
    private final Consumer<SmartWebDriver> before;
    private final Consumer<SmartWebDriver> after;

    ButtonFields(By locator, ButtonFieldTypes componentType) {
        this(locator, componentType, driver -> {}, driver -> {});
    }

    ButtonFields(By locator, ButtonFieldTypes componentType, 
                   Consumer<SmartWebDriver> before, Consumer<SmartWebDriver> after) {
        this.locator = locator;
        this.componentType = componentType;
        this.before = before;
        this.after = after;
    }

    @Override
    public By locator() { return locator; }

    @Override
    public <T extends ComponentType> T componentType() {
        return (T) componentType;
    }

    @Override
    public Enum<?> enumImpl() { return this; }
    
    @Override
    public Consumer<SmartWebDriver> before() { return before; }
    
    @Override
    public Consumer<SmartWebDriver> after() { return after; }
}
