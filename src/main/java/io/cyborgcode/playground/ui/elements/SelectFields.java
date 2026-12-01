package io.cyborgcode.playground.ui.elements;

import io.cyborgcode.playground.ui.types.OxdTypes;
import io.cyborgcode.roa.ui.components.base.ComponentType;
import io.cyborgcode.roa.ui.selenium.SelectUiElement;
import org.openqa.selenium.By;

public enum SelectFields implements SelectUiElement {
    COUNTRY(By.cssSelector(".oxd-form .oxd-select-wrapper"), OxdTypes.SelectType.OXD_SELECT),
    WORK_SHIFT_EMPLOYEES(By.cssSelector(".oxd-autocomplete-wrapper"), OxdTypes.SelectType.OXD_EMPLOYEE_SELECT);

    private final By locator;
    private final OxdTypes.SelectType type;

    SelectFields(By locator, OxdTypes.SelectType type) {
        this.locator = locator;
        this.type = type;
    }

    @Override public By locator() { return locator; }
    @Override public Enum<?> enumImpl() { return this; }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends ComponentType> T componentType() {
        return (T) type;
    }
}
