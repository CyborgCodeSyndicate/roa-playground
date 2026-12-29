package io.cyborgcode.roa.usage.ui.components.button;

import io.cyborgcode.roa.ui.annotations.ImplementationOfType;
import io.cyborgcode.roa.ui.components.base.BaseComponent;
import io.cyborgcode.roa.ui.components.button.Button;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebElement;
import io.cyborgcode.roa.usage.ui.types.ButtonFieldTypes;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;

/** Drives the buttons of OXD, the UI kit of OrangeHRM. */
@ImplementationOfType(ButtonFieldTypes.Data.OXD_BUTTON)
public class ButtonOxdImpl extends BaseComponent implements Button {

    private static final By BUTTON = By.tagName("button");

    public ButtonOxdImpl(SmartWebDriver driver) {
        super(driver);
    }

    @Override
    public void click(SmartWebElement container, String buttonText) {
        withText(container.findSmartElements(BUTTON), buttonText).click();
    }

    @Override
    public void click(SmartWebElement container) {
        container.findSmartElement(BUTTON).click();
    }

    @Override
    public void click(String buttonText) {
        withText(driver.findSmartElements(BUTTON), buttonText).click();
    }

    @Override
    public void click(By buttonLocator) {
        driver.findSmartElement(buttonLocator).click();
    }

    @Override
    public boolean isEnabled(SmartWebElement container, String buttonText) {
        return withText(container.findSmartElements(BUTTON), buttonText).isEnabled();
    }

    @Override
    public boolean isEnabled(SmartWebElement container) {
        return container.findSmartElement(BUTTON).isEnabled();
    }

    @Override
    public boolean isEnabled(String buttonText) {
        return withText(driver.findSmartElements(BUTTON), buttonText).isEnabled();
    }

    @Override
    public boolean isEnabled(By buttonLocator) {
        return driver.findSmartElement(buttonLocator).isEnabled();
    }

    @Override
    public boolean isVisible(SmartWebElement container, String buttonText) {
        return withText(container.findSmartElements(BUTTON), buttonText).isDisplayed();
    }

    @Override
    public boolean isVisible(SmartWebElement container) {
        return container.findSmartElement(BUTTON).isDisplayed();
    }

    @Override
    public boolean isVisible(String buttonText) {
        return withText(driver.findSmartElements(BUTTON), buttonText).isDisplayed();
    }

    @Override
    public boolean isVisible(By buttonLocator) {
        return driver.findSmartElement(buttonLocator).isDisplayed();
    }

    /** The cell of a table row model is the button itself. */
    @Override
    public void clickElementInCell(SmartWebElement cell) {
        cell.click();
    }

    private static SmartWebElement withText(List<SmartWebElement> buttons, String buttonText) {
        return buttons.stream()
                .filter(button -> buttonText.equals(button.getText().strip()))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("No button with the text: " + buttonText));
    }
}
