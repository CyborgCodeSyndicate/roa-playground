package io.cyborgcode.roa.usage.ui.components.input;

import io.cyborgcode.roa.ui.annotations.ImplementationOfType;
import io.cyborgcode.roa.ui.components.base.BaseComponent;
import io.cyborgcode.roa.ui.components.input.Input;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebElement;
import io.cyborgcode.roa.usage.ui.types.InputFieldTypes;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.NoSuchElementException;

/** Drives the text fields of OXD, the UI kit of OrangeHRM; a locator names the input group around the field. */
@ImplementationOfType(InputFieldTypes.Data.OXD_INPUT)
public class InputOxdImpl extends BaseComponent implements Input {

    private static final By INPUT = By.cssSelector("input.oxd-input");
    private static final By GROUP = By.cssSelector(".oxd-input-group");
    private static final By LABEL = By.cssSelector(".oxd-label");
    private static final By ERROR_MESSAGE = By.cssSelector(".oxd-input-field-error-message");

    public InputOxdImpl(SmartWebDriver driver) {
        super(driver);
    }

    @Override
    public void insert(SmartWebElement container, String value) {
        replaceValue(inputIn(container), value);
    }

    @Override
    public void insert(SmartWebElement container, String inputFieldLabel, String value) {
        replaceValue(inputIn(labelled(container.findSmartElements(GROUP), inputFieldLabel)), value);
    }

    @Override
    public void insert(String inputFieldLabel, String value) {
        replaceValue(inputIn(labelled(driver.findSmartElements(GROUP), inputFieldLabel)), value);
    }

    @Override
    public void insert(By inputFieldContainerLocator, String value) {
        replaceValue(inputIn(driver.findSmartElement(inputFieldContainerLocator)), value);
    }

    @Override
    public void clear(SmartWebElement container) {
        replaceValue(inputIn(container), "");
    }

    @Override
    public void clear(SmartWebElement container, String inputFieldLabel) {
        replaceValue(inputIn(labelled(container.findSmartElements(GROUP), inputFieldLabel)), "");
    }

    @Override
    public void clear(String inputFieldLabel) {
        replaceValue(inputIn(labelled(driver.findSmartElements(GROUP), inputFieldLabel)), "");
    }

    @Override
    public void clear(By inputFieldContainerLocator) {
        replaceValue(inputIn(driver.findSmartElement(inputFieldContainerLocator)), "");
    }

    @Override
    public String getValue(SmartWebElement container) {
        return inputIn(container).getDomProperty("value");
    }

    @Override
    public String getValue(SmartWebElement container, String inputFieldLabel) {
        return inputIn(labelled(container.findSmartElements(GROUP), inputFieldLabel)).getDomProperty("value");
    }

    @Override
    public String getValue(String inputFieldLabel) {
        return inputIn(labelled(driver.findSmartElements(GROUP), inputFieldLabel)).getDomProperty("value");
    }

    @Override
    public String getValue(By inputFieldContainerLocator) {
        return inputIn(driver.findSmartElement(inputFieldContainerLocator)).getDomProperty("value");
    }

    @Override
    public boolean isEnabled(SmartWebElement container) {
        return inputIn(container).isEnabled();
    }

    @Override
    public boolean isEnabled(SmartWebElement container, String inputFieldLabel) {
        return inputIn(labelled(container.findSmartElements(GROUP), inputFieldLabel)).isEnabled();
    }

    @Override
    public boolean isEnabled(String inputFieldLabel) {
        return inputIn(labelled(driver.findSmartElements(GROUP), inputFieldLabel)).isEnabled();
    }

    @Override
    public boolean isEnabled(By inputFieldContainerLocator) {
        return inputIn(driver.findSmartElement(inputFieldContainerLocator)).isEnabled();
    }

    @Override
    public String getErrorMessage(SmartWebElement container) {
        return errorMessageIn(container);
    }

    @Override
    public String getErrorMessage(SmartWebElement container, String inputFieldLabel) {
        return errorMessageIn(labelled(container.findSmartElements(GROUP), inputFieldLabel));
    }

    @Override
    public String getErrorMessage(String inputFieldLabel) {
        return errorMessageIn(labelled(driver.findSmartElements(GROUP), inputFieldLabel));
    }

    @Override
    public String getErrorMessage(By inputFieldContainerLocator) {
        return errorMessageIn(driver.findSmartElement(inputFieldContainerLocator));
    }

    private static SmartWebElement inputIn(SmartWebElement container) {
        return container.findSmartElement(INPUT);
    }

    private static SmartWebElement labelled(List<SmartWebElement> groups, String inputFieldLabel) {
        return groups.stream()
                .filter(group -> inputFieldLabel.equals(group.findSmartElement(LABEL).getText().strip()))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("No input with the label: " + inputFieldLabel));
    }

    private static void replaceValue(SmartWebElement input, String value) {
        input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        input.sendKeys(value);
    }

    private static String errorMessageIn(SmartWebElement container) {
        return container.findSmartElement(ERROR_MESSAGE).getText();
    }
}
