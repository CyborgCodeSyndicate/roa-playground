package io.cyborgcode.playground.ui.components;

import io.cyborgcode.playground.ui.types.OxdTypes;
import io.cyborgcode.roa.ui.annotations.ImplementationOfType;
import io.cyborgcode.roa.ui.components.tab.Tab;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebElement;
import org.openqa.selenium.By;

@ImplementationOfType(OxdTypes.Data.TAB)
public final class OrangeTab extends OrangeButton implements Tab {
    public OrangeTab(SmartWebDriver driver) {
        super(driver, By.cssSelector(".oxd-tab-segment"));
    }

    private boolean selected(SmartWebElement tab) {
        return tab.getDomAttribute("class").contains("oxd-tab-segment--active");
    }

    @Override public boolean isSelected(SmartWebElement container, String text) { return selected(control(container, text)); }
    @Override public boolean isSelected(SmartWebElement container) { return selected(control(container, null)); }
    @Override public boolean isSelected(String text) { return selected(control(null, text)); }
    @Override public boolean isSelected(By locator) { return selected(find(null, locator)); }
}
