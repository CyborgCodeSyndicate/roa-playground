package io.cyborgcode.playground.ui.components.list;

import io.cyborgcode.roa.ui.annotations.ImplementationOfType;
import io.cyborgcode.roa.ui.components.base.BaseComponent;
import io.cyborgcode.roa.ui.components.list.ItemList;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebElement;
import io.cyborgcode.roa.ui.util.strategy.Strategy;
import io.cyborgcode.roa.ui.util.strategy.StrategyGenerator;
import io.cyborgcode.playground.ui.types.ListFieldTypes;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;

import java.util.Arrays;
import java.util.List;

/**
 * OrangeHRM "oxd" implementation of the {@link ItemList} component interface, for the side menu.
 *
 * <p>The side menu ({@code aside ul.oxd-main-menu}) holds one link ({@code a.oxd-main-menu-item}) per
 * module; the link of the open module carries the {@code active} class. An item is matched by its text,
 * or, when the value starts with {@code /}, by the path its link opens (for example
 * {@code /pim/viewPimModule}). Selecting an item opens its module. A navigation menu always has the open
 * module selected, so items cannot be deselected.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@ImplementationOfType(ListFieldTypes.Data.OXD_LIST)
public class ListOxdImpl extends BaseComponent implements ItemList {

   private static final By MENU = By.cssSelector("aside ul.oxd-main-menu");
   private static final By ITEM = By.cssSelector("a.oxd-main-menu-item");
   private static final String CLASS_ATTRIBUTE = "class";
   private static final String HREF_ATTRIBUTE = "href";
   private static final String ACTIVE_CLASS = "active";
   private static final String PATH_PREFIX = "/";

   public ListOxdImpl(SmartWebDriver driver) {
      super(driver);
   }

   @Override
   public void select(final SmartWebElement container, final String... itemText) {
      findItems(container, itemText).forEach(SmartWebElement::click);
   }

   @Override
   public void select(final By containerLocator, final String... itemText) {
      select(driver.findSmartElement(containerLocator), itemText);
   }

   @Override
   public String select(final SmartWebElement container, final Strategy strategy) {
      SmartWebElement item = pickByStrategy(container.findSmartElements(ITEM), strategy);
      String text = item.getText().trim();
      item.click();
      return text;
   }

   @Override
   public String select(final By containerLocator, final Strategy strategy) {
      return select(driver.findSmartElement(containerLocator), strategy);
   }

   @Override
   public void select(final String... itemText) {
      select(MENU, itemText);
   }

   @Override
   public void select(final By... itemListLocator) {
      located(itemListLocator).forEach(SmartWebElement::click);
   }

   @Override
   public void deSelect(final SmartWebElement container, final String... itemText) {
      throw deselectNotSupported();
   }

   @Override
   public void deSelect(final By containerLocator, final String... itemText) {
      throw deselectNotSupported();
   }

   @Override
   public String deSelect(final SmartWebElement container, final Strategy strategy) {
      throw deselectNotSupported();
   }

   @Override
   public String deSelect(final By containerLocator, final Strategy strategy) {
      throw deselectNotSupported();
   }

   @Override
   public void deSelect(final String... itemText) {
      throw deselectNotSupported();
   }

   @Override
   public void deSelect(final By... itemListLocator) {
      throw deselectNotSupported();
   }

   @Override
   public boolean areSelected(final SmartWebElement container, final String... itemText) {
      return findItems(container, itemText).stream().allMatch(this::isActive);
   }

   @Override
   public boolean areSelected(final By containerLocator, final String... itemText) {
      return areSelected(driver.findSmartElement(containerLocator), itemText);
   }

   @Override
   public boolean areSelected(final String... itemText) {
      return areSelected(MENU, itemText);
   }

   @Override
   public boolean areSelected(final By... itemListLocator) {
      return located(itemListLocator).stream().allMatch(this::isActive);
   }

   @Override
   public boolean areEnabled(final SmartWebElement container, final String... itemText) {
      return findItems(container, itemText).stream().allMatch(SmartWebElement::isEnabled);
   }

   @Override
   public boolean areEnabled(final By containerLocator, final String... itemText) {
      return areEnabled(driver.findSmartElement(containerLocator), itemText);
   }

   @Override
   public boolean areEnabled(final String... itemText) {
      return areEnabled(MENU, itemText);
   }

   @Override
   public boolean areEnabled(final By... itemLocator) {
      return located(itemLocator).stream().allMatch(SmartWebElement::isEnabled);
   }

   @Override
   public boolean areVisible(final SmartWebElement container, final String... itemText) {
      return findItems(container, itemText).stream().allMatch(SmartWebElement::isDisplayed);
   }

   @Override
   public boolean areVisible(final By containerLocator, final String... itemText) {
      return areVisible(driver.findSmartElement(containerLocator), itemText);
   }

   @Override
   public boolean areVisible(final String... itemText) {
      return areVisible(MENU, itemText);
   }

   @Override
   public boolean areVisible(final By... itemLocator) {
      return located(itemLocator).stream().allMatch(SmartWebElement::isDisplayed);
   }

   @Override
   public List<String> getSelected(final SmartWebElement container) {
      return container.findSmartElements(ITEM).stream()
            .filter(this::isActive)
            .map(item -> item.getText().trim())
            .toList();
   }

   @Override
   public List<String> getSelected(final By containerLocator) {
      return getSelected(driver.findSmartElement(containerLocator));
   }

   @Override
   public List<String> getAll(final SmartWebElement container) {
      return container.findSmartElements(ITEM).stream().map(item -> item.getText().trim()).toList();
   }

   @Override
   public List<String> getAll(final By containerLocator) {
      return getAll(driver.findSmartElement(containerLocator));
   }

   private boolean isActive(SmartWebElement item) {
      String classes = item.getDomAttribute(CLASS_ATTRIBUTE);
      return classes != null && Arrays.asList(classes.split("\\s+")).contains(ACTIVE_CLASS);
   }

   private List<SmartWebElement> findItems(SmartWebElement container, String... values) {
      List<SmartWebElement> items = container.findSmartElements(ITEM);
      return Arrays.stream(values)
            .map(value -> items.stream()
                  .filter(item -> matches(item, value))
                  .findFirst()
                  .orElseThrow(() -> new NoSuchElementException(String.format("Menu item %s not found", value))))
            .toList();
   }

   private static boolean matches(SmartWebElement item, String value) {
      if (value.startsWith(PATH_PREFIX)) {
         String href = item.getDomAttribute(HREF_ATTRIBUTE);
         return href != null && href.endsWith(value);
      }
      return item.getText().trim().equals(value);
   }

   private List<SmartWebElement> located(By... itemLocators) {
      return Arrays.stream(itemLocators).map(driver::findSmartElement).toList();
   }

   private SmartWebElement pickByStrategy(List<SmartWebElement> items, Strategy strategy) {
      return switch (strategy) {
         case FIRST -> StrategyGenerator.getFirstElementFromElements(items);
         case LAST -> StrategyGenerator.getLastElementFromElements(items);
         case RANDOM -> StrategyGenerator.getRandomElementFromElements(items);
         case ALL -> throw new IllegalArgumentException("Only one menu item can be open; Strategy.ALL is not supported");
      };
   }

   private static UnsupportedOperationException deselectNotSupported() {
      return new UnsupportedOperationException(
            "The side menu always has the open module selected; open another module instead of deselecting");
   }

}
