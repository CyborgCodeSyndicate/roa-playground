package io.cyborgcode.playground.ui.elements;

import io.cyborgcode.playground.ui.types.OxdTypes;
import io.cyborgcode.roa.ui.components.base.ComponentType;
import io.cyborgcode.roa.ui.selenium.SelectUiElement;
import org.openqa.selenium.By;

public enum SelectFields implements SelectUiElement {
    COUNTRY(By.cssSelector(".oxd-form .oxd-select-wrapper"));

    private final By locator;

    SelectFields(By locator) {
        this.locator = locator;
    }

    @Override public By locator() { return locator; }
    @Override public Enum<?> enumImpl() { return this; }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends ComponentType> T componentType() {
        return (T) OxdTypes.SelectType.OXD_SELECT;
    }
}
