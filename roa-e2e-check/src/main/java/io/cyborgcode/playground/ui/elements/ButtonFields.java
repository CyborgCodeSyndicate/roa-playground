package io.cyborgcode.playground.ui.elements;

import io.cyborgcode.playground.ui.types.OxdTypes;
import io.cyborgcode.roa.ui.components.base.ComponentType;
import io.cyborgcode.roa.ui.selenium.ButtonUiElement;
import org.openqa.selenium.By;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import java.util.function.Consumer;

public enum ButtonFields implements ButtonUiElement {
    LOGIN(By.cssSelector("button[type=submit]")),
    SAVE(By.cssSelector("button[type=submit]")),
    CANCEL(By.cssSelector(".oxd-form button[type=button].oxd-button--ghost")),
    ADD(By.cssSelector(".orangehrm-header-container button")),
    ROW_EDIT(By.cssSelector(".oxd-table-card button:has(.bi-pencil-fill)")),
    ROW_DELETE(By.cssSelector(".oxd-table-card button:has(.bi-trash)")),
    CONFIRM_DELETE(By.cssSelector(".orangehrm-dialog-popup button.oxd-button--label-danger")),
    LEAVE_SEARCH(By.cssSelector(".oxd-table-filter-area button[type=submit]"));

    private final By locator;

    ButtonFields(By locator) {
        this.locator = locator;
    }

    @Override
    public By locator() {
        return locator;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends ComponentType> T componentType() {
        return (T) OxdTypes.ButtonType.OXD_BUTTON;
    }

    @Override
    public Enum<?> enumImpl() {
        return this;
    }

    @Override
    public Consumer<SmartWebDriver> after() {
        return driver -> {
            if (this == ADD) {
                driver.waitUntilElementIsShown(InputFields.NAME.locator(), 15);
            }
        };
    }
}
