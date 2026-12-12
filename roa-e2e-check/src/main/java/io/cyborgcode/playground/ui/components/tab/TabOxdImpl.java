package io.cyborgcode.playground.ui.components.tab;

import io.cyborgcode.roa.ui.annotations.ImplementationOfType;
import io.cyborgcode.roa.ui.components.base.BaseComponent;
import io.cyborgcode.roa.ui.components.tab.Tab;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebElement;
import io.cyborgcode.playground.ui.types.TabFieldTypes;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;

import java.util.Arrays;
import java.util.List;

/**
 * OrangeHRM implementation of the {@link Tab} component interface, for the tabs of an employee's details.
 *
 * <p>The tabs are links ({@code a.orangehrm-tabs-item}) inside {@code [role=tablist] > [role=tab]}; the
 * link of the open page carries the {@code --active} class. Element locators point at the link; a
 * container is the tab list, or a tab link itself. Text-based lookups match the tab text.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@ImplementationOfType(TabFieldTypes.Data.OXD_TAB)
public class TabOxdImpl extends BaseComponent implements Tab {

   private static final By TAB_LINK = By.cssSelector("[role=tab] a");
   private static final String CLASS_ATTRIBUTE = "class";
   private static final String ACTIVE_CLASS = "--active";

   public TabOxdImpl(SmartWebDriver driver) {
      super(driver);
   }

   @Override
   public void click(final SmartWebElement container, final String buttonText) {
      findByText(container.findSmartElements(TAB_LINK), buttonText).click();
   }

   @Override
   public void click(final SmartWebElement container) {
      container.click();
   }

   @Override
   public void click(final String buttonText) {
      findByText(driver.findSmartElements(TAB_LINK), buttonText).click();
   }

   @Override
   public void click(final By buttonLocator) {
      driver.findSmartElement(buttonLocator).click();
   }

   @Override
   public boolean isEnabled(final SmartWebElement container, final String buttonText) {
      return findByText(container.findSmartElements(TAB_LINK), buttonText).isEnabled();
   }

   @Override
   public boolean isEnabled(final SmartWebElement container) {
      return container.isEnabled();
   }

   @Override
   public boolean isEnabled(final String buttonText) {
      return findByText(driver.findSmartElements(TAB_LINK), buttonText).isEnabled();
   }

   @Override
   public boolean isEnabled(final By buttonLocator) {
      return driver.findSmartElement(buttonLocator).isEnabled();
   }

   @Override
   public boolean isVisible(final SmartWebElement container, final String buttonText) {
      return findByText(container.findSmartElements(TAB_LINK), buttonText).isDisplayed();
   }

   @Override
   public boolean isVisible(final SmartWebElement container) {
      return container.isDisplayed();
   }

   @Override
   public boolean isVisible(final String buttonText) {
      return findByText(driver.findSmartElements(TAB_LINK), buttonText).isDisplayed();
   }

   @Override
   public boolean isVisible(final By buttonLocator) {
      return driver.findSmartElement(buttonLocator).isDisplayed();
   }

   @Override
   public boolean isSelected(final SmartWebElement container, final String buttonText) {
      return isActive(findByText(container.findSmartElements(TAB_LINK), buttonText));
   }

   @Override
   public boolean isSelected(final SmartWebElement container) {
      return isActive(container);
   }

   @Override
   public boolean isSelected(final String buttonText) {
      return isActive(findByText(driver.findSmartElements(TAB_LINK), buttonText));
   }

   @Override
   public boolean isSelected(final By buttonLocator) {
      return isActive(driver.findSmartElement(buttonLocator));
   }

   private boolean isActive(SmartWebElement tabLink) {
      String classes = tabLink.getDomAttribute(CLASS_ATTRIBUTE);
      return classes != null && Arrays.asList(classes.split("\\s+")).contains(ACTIVE_CLASS);
   }

   private SmartWebElement findByText(List<SmartWebElement> tabLinks, String tabText) {
      return tabLinks.stream()
            .filter(tabLink -> tabLink.getText().trim().equals(tabText))
            .findFirst()
            .orElseThrow(() -> new NoSuchElementException(String.format("Tab with text %s not found", tabText)));
   }

}
