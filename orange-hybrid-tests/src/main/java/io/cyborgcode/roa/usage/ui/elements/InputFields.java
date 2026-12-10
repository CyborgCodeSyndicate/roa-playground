package io.cyborgcode.roa.usage.ui.elements;

import io.cyborgcode.roa.ui.components.base.ComponentType;
import io.cyborgcode.roa.ui.selenium.InputUiElement;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.usage.ui.types.InputFieldTypes;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import java.util.function.Consumer;

public enum InputFields implements InputUiElement {

    USERNAME(By.cssSelector("input[name=username]"), InputFieldTypes.OXD_INPUT),
    PASSWORD(By.cssSelector("input[name=password]"), InputFieldTypes.OXD_INPUT),
    SKILL_NAME(By.cssSelector(".oxd-form .oxd-input-group input"), InputFieldTypes.OXD_INPUT,
            driver -> driver.getWait().until(ExpectedConditions.visibilityOfElementLocated(
                    By.cssSelector(".oxd-form .oxd-input-group input"))),
            driver -> {}),
    SKILL_DESCRIPTION(By.cssSelector(".oxd-form textarea"), InputFieldTypes.OXD_INPUT);

    public static final class Data {

        public static final String SKILL_NAME = "SKILL_NAME";
        public static final String SKILL_DESCRIPTION = "SKILL_DESCRIPTION";

        private Data() {
        }
    }

    private final By locator;
    private final InputFieldTypes componentType;
    private final Consumer<SmartWebDriver> before;
    private final Consumer<SmartWebDriver> after;

    InputFields(By locator, InputFieldTypes componentType) {
        this(locator, componentType, driver -> {}, driver -> {});
    }

    InputFields(By locator, InputFieldTypes componentType, 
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
