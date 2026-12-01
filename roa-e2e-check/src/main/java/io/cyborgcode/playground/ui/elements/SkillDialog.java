package io.cyborgcode.playground.ui.elements;

import io.cyborgcode.playground.ui.types.OxdTypes;
import io.cyborgcode.roa.ui.components.base.ComponentType;
import io.cyborgcode.roa.ui.selenium.ModalUiElement;
import org.openqa.selenium.By;

public enum SkillDialog implements ModalUiElement {
    DELETE_CONFIRMATION;

    public static final By DIALOG = By.cssSelector(".orangehrm-dialog-popup");
    public static final By TITLE = By.cssSelector(".orangehrm-modal-header");
    public static final By BODY = By.cssSelector(".orangehrm-text-center-align");
    public static final By CANCEL = By.cssSelector(".orangehrm-modal-footer .oxd-button--ghost");

    @Override
    public By locator() {
        return DIALOG;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends ComponentType> T componentType() {
        return (T) OxdTypes.ModalType.OXD_MODAL;
    }

    @Override
    public Enum<?> enumImpl() {
        return this;
    }
}
