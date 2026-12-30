package io.cyborgcode.playground.ui.components.select;

import io.cyborgcode.playground.ui.components.OrangeChoices;
import io.cyborgcode.playground.ui.components.OxdElements;
import io.cyborgcode.playground.ui.types.SelectType;
import io.cyborgcode.roa.ui.annotations.ImplementationOfType;
import io.cyborgcode.roa.ui.components.select.Select;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebElement;
import io.cyborgcode.roa.ui.util.strategy.Strategy;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;

@ImplementationOfType(SelectType.Data.OXD_EMPLOYEE_SELECT)
public final class OrangeEmployeeSelect extends OxdElements implements Select {
   private static final By INPUT = By.cssSelector("input");
   private static final By OPTIONS = By.cssSelector("[role=option]");
   private static final By SELECTED = By.cssSelector(".oxd-chip");

   public OrangeEmployeeSelect(SmartWebDriver driver) {
      super(driver);
   }

   @Override
   public void selectOptions(SmartWebElement container, String... values) {
      for (String value : values) {
         type(container, value);
         waitForOption(container, value).click();
      }
   }

   @Override
   public void selectOptions(By locator, String... values) {
      selectOptions(find(null, locator), values);
   }

   @Override
   public List<String> selectOptions(SmartWebElement container, Strategy strategy) {
      List<SmartWebElement> options = findAll(container, OPTIONS);
      var chosen = OrangeChoices.choose(options, strategy);
      String name = label(chosen);
      chosen.click();
      return List.of(name);
   }

   @Override
   public List<String> selectOptions(By locator, Strategy strategy) {
      return selectOptions(find(null, locator), strategy);
   }

   @Override
   public List<String> getAvailableOptions(SmartWebElement container) {
      return findAll(container, OPTIONS).stream().map(OrangeEmployeeSelect::label).toList();
   }

   @Override
   public List<String> getAvailableOptions(By locator) {
      return getAvailableOptions(find(null, locator));
   }

   @Override
   public List<String> getSelectedOptions(SmartWebElement container) {
      return findAll(container, SELECTED).stream().map(OrangeEmployeeSelect::label).toList();
   }

   @Override
   public List<String> getSelectedOptions(By locator) {
      return getSelectedOptions(find(null, locator));
   }

   @Override
   public boolean isOptionVisible(SmartWebElement container, String name) {
      return findAll(container, OPTIONS).stream()
            .anyMatch(option -> label(option).equals(name) && option.isDisplayed());
   }

   @Override
   public boolean isOptionVisible(By locator, String name) {
      return isOptionVisible(find(null, locator), name);
   }

   @Override
   public boolean isOptionEnabled(SmartWebElement container, String name) {
      return waitForOption(container, name).isEnabled();
   }

   @Override
   public boolean isOptionEnabled(By locator, String name) {
      return isOptionEnabled(find(null, locator), name);
   }

   private SmartWebElement waitForOption(SmartWebElement container, String name) {
      return driver
            .getWait()
            .until(ignored ->
                  findAll(container, OPTIONS).stream()
                        .filter(option -> label(option).equals(name))
                        .findFirst()
                        .orElse(null));
   }

   private void type(SmartWebElement container, String value) {
      driver
            .getWait()
            .until(ignored ->
                  findAll(container, INPUT).stream()
                        .filter(SmartWebElement::isDisplayed)
                        .findFirst()
                        .orElse(null))
            .sendKeys(Keys.CONTROL, "a", Keys.NULL, value);
   }

   private static String label(SmartWebElement element) {
      return element.getText().strip().replaceAll("\\s+", " ");
   }
}
