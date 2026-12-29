package io.cyborgcode.roa.usage.ui.elements;

import io.cyborgcode.roa.usage.ui.functions.SharedUiFunctions;
import io.cyborgcode.roa.ui.components.base.ComponentType;
import io.cyborgcode.roa.ui.selenium.ButtonUiElement;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.usage.ui.types.ButtonFieldTypes;
import org.openqa.selenium.By;
import java.util.function.Consumer;

public enum ButtonFields implements ButtonUiElement {

    LOGIN_BUTTON(By.cssSelector(".orangehrm-login-button"), ButtonFieldTypes.OXD_BUTTON_TYPE),
    USER_MENU_BUTTON(By.cssSelector(".oxd-userdropdown-tab"), ButtonFieldTypes.OXD_BUTTON_TYPE),
    ADD_JOB_CATEGORY_BUTTON(By.cssSelector(".orangehrm-header-container button"), ButtonFieldTypes.OXD_BUTTON_TYPE,
            SharedUiFunctions::waitForLoadingToFinish, driver -> {}),
    SAVE_JOB_CATEGORY_BUTTON(By.cssSelector(".oxd-form button[type='submit']"), ButtonFieldTypes.OXD_BUTTON_TYPE,
            SharedUiFunctions::waitForLoadingToFinish, driver -> {}),
    CONFIRM_DELETE_BUTTON(By.cssSelector(".orangehrm-dialog-popup .oxd-button--label-danger"),
            ButtonFieldTypes.OXD_BUTTON_TYPE, driver -> {}, SharedUiFunctions::waitForSuccessMessage);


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
