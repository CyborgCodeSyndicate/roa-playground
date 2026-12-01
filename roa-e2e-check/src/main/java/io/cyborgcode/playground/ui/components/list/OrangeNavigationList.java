package io.cyborgcode.playground.ui.components.list;

import io.cyborgcode.playground.ui.components.OrangeChoices;
import io.cyborgcode.playground.ui.components.OxdElements;
import io.cyborgcode.playground.ui.types.ItemListType;
import io.cyborgcode.roa.ui.annotations.ImplementationOfType;
import io.cyborgcode.roa.ui.components.list.ItemList;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebElement;
import io.cyborgcode.roa.ui.util.strategy.Strategy;
import java.util.Arrays;
import java.util.List;
import org.openqa.selenium.By;

@ImplementationOfType(ItemListType.Data.OXD_LIST)
public final class OrangeNavigationList extends OxdElements implements ItemList {
   private static final By LINKS = By.cssSelector(".oxd-main-menu-item");

   public OrangeNavigationList(SmartWebDriver driver) {
      super(driver);
   }

   private List<SmartWebElement> search(SmartWebElement parent, String... values) {
      return Arrays.stream(values)
            .map(value ->
                  driver
                        .getWait()
                        .until(ignored ->
                              findAll(parent, LINKS).stream()
                                    .filter(link -> link.isDisplayed() && matches(link, value))
                                    .findFirst()
                                    .orElse(null)))
            .toList();
   }

   private static boolean matches(SmartWebElement link, String value) {
      return value.equals(link.getText().strip())
            || (value.startsWith("/") && link.getDomProperty("href").endsWith(value));
   }

   private SmartWebElement visibleList(By locator) {
      return driver
            .getWait()
            .until(ignored ->
                  findAll(null, locator).stream()
                        .filter(SmartWebElement::isDisplayed)
                        .findFirst()
                        .orElse(null));
   }

   private static boolean selected(SmartWebElement link) {
      return link.getDomAttribute("class").contains("active");
   }

   @Override
   public void select(SmartWebElement container, String... values) {
      search(container, values).forEach(SmartWebElement::click);
   }

   @Override
   public void select(By locator, String... values) {
      select(visibleList(locator), values);
   }

   @Override
   public String select(SmartWebElement container, Strategy strategy) {
      var selected = OrangeChoices.choose(findAll(container, LINKS), strategy);
      String value = selected.getText().strip();
      selected.click();
      return value;
   }

   @Override
   public String select(By locator, Strategy strategy) {
      return select(find(null, locator), strategy);
   }

   @Override
   public void select(String... values) {
      select((SmartWebElement) null, values);
   }

   @Override
   public void select(By... locators) {
      located(locators).forEach(SmartWebElement::click);
   }

   @Override
   public void deSelect(SmartWebElement container, String... values) {
      throw selectionRequired();
   }

   @Override
   public void deSelect(By locator, String... values) {
      throw selectionRequired();
   }

   @Override
   public String deSelect(SmartWebElement container, Strategy strategy) {
      throw selectionRequired();
   }

   @Override
   public String deSelect(By locator, Strategy strategy) {
      throw selectionRequired();
   }

   @Override
   public void deSelect(String... values) {
      throw selectionRequired();
   }

   @Override
   public void deSelect(By... locators) {
      throw selectionRequired();
   }

   @Override
   public boolean areSelected(SmartWebElement container, String... values) {
      return search(container, values).stream().allMatch(OrangeNavigationList::selected);
   }

   @Override
   public boolean areSelected(By locator, String... values) {
      return areSelected(visibleList(locator), values);
   }

   @Override
   public boolean areSelected(String... values) {
      return areSelected((SmartWebElement) null, values);
   }

   @Override
   public boolean areSelected(By... locators) {
      return located(locators).stream().allMatch(OrangeNavigationList::selected);
   }

   @Override
   public boolean areEnabled(SmartWebElement container, String... values) {
      return search(container, values).stream().allMatch(SmartWebElement::isEnabled);
   }

   @Override
   public boolean areEnabled(By locator, String... values) {
      return areEnabled(find(null, locator), values);
   }

   @Override
   public boolean areEnabled(String... values) {
      return areEnabled((SmartWebElement) null, values);
   }

   @Override
   public boolean areEnabled(By... locators) {
      return located(locators).stream().allMatch(SmartWebElement::isEnabled);
   }

   @Override
   public boolean areVisible(SmartWebElement container, String... values) {
      List<String> labels =
            findAll(container, LINKS).stream()
                  .filter(SmartWebElement::isDisplayed)
                  .map(link -> link.getText().strip())
                  .toList();
      return labels.containsAll(List.of(values));
   }

   @Override
   public boolean areVisible(By locator, String... values) {
      return areVisible(find(null, locator), values);
   }

   @Override
   public boolean areVisible(String... values) {
      return areVisible((SmartWebElement) null, values);
   }

   @Override
   public boolean areVisible(By... locators) {
      return located(locators).stream().allMatch(SmartWebElement::isDisplayed);
   }

   @Override
   public List<String> getSelected(SmartWebElement container) {
      return findAll(container, LINKS).stream()
            .filter(OrangeNavigationList::selected)
            .map(link -> link.getText().strip())
            .toList();
   }

   @Override
   public List<String> getSelected(By locator) {
      return getSelected(find(null, locator));
   }

   @Override
   public List<String> getAll(SmartWebElement container) {
      return findAll(container, LINKS).stream().map(link -> link.getText().strip()).toList();
   }

   @Override
   public List<String> getAll(By locator) {
      return getAll(find(null, locator));
   }

   private static UnsupportedOperationException selectionRequired() {
      return new UnsupportedOperationException(
            "Select a different OrangeHRM navigation entry to change the active page.");
   }
}
