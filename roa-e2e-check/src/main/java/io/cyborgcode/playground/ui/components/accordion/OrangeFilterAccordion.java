package io.cyborgcode.playground.ui.components.accordion;

import io.cyborgcode.playground.ui.components.OrangeChoices;
import io.cyborgcode.playground.ui.components.OxdElements;
import io.cyborgcode.playground.ui.types.AccordionType;
import io.cyborgcode.roa.ui.annotations.ImplementationOfType;
import io.cyborgcode.roa.ui.components.accordion.Accordion;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebElement;
import io.cyborgcode.roa.ui.util.strategy.Strategy;
import java.util.List;
import org.openqa.selenium.By;

@ImplementationOfType(AccordionType.Data.OXD_ACCORDION)
public final class OrangeFilterAccordion extends OxdElements implements Accordion {
   private static final By ROOT = By.cssSelector(".oxd-table-filter");
   private static final By CONTENT = By.cssSelector(".oxd-table-filter-area");
   private static final By BUTTON = By.cssSelector(".oxd-table-filter-header button");
   private static final By TITLE = By.cssSelector(".oxd-table-filter-header-title");

   public OrangeFilterAccordion(SmartWebDriver driver) {
      super(driver);
   }

   private boolean isExpanded(SmartWebElement panel) {
      return find(panel, CONTENT).isDisplayed();
   }

   private void set(SmartWebElement panel, boolean expanded) {
      if (isExpanded(panel) != expanded) {
         find(panel, BUTTON).click();
         driver.getWait().until(ignored -> isExpanded(panel) == expanded);
      }
   }

   private String title(SmartWebElement panel) {
      return find(panel, TITLE).getText().strip();
   }

   private List<SmartWebElement> panels(SmartWebElement parent, String... titles) {
      List<SmartWebElement> panels = findAll(parent, ROOT);
      return titles.length == 0
            ? panels
            : panels.stream().filter(panel -> List.of(titles).contains(title(panel))).toList();
   }

   private String setBy(SmartWebElement parent, Strategy strategy, boolean expanded) {
      var panel = OrangeChoices.choose(panels(parent), strategy);
      set(panel, expanded);
      return title(panel);
   }

   @Override
   public void expand(SmartWebElement parent, String... titles) {
      panels(parent, titles).forEach(panel -> set(panel, true));
   }

   @Override
   public String expand(SmartWebElement parent, Strategy strategy) {
      return setBy(parent, strategy, true);
   }

   @Override
   public void expand(String... titles) {
      expand(null, titles);
   }

   @Override
   public void expand(By... locators) {
      located(locators).forEach(panel -> set(panel, true));
   }

   @Override
   public void collapse(SmartWebElement parent, String... titles) {
      panels(parent, titles).forEach(panel -> set(panel, false));
   }

   @Override
   public String collapse(SmartWebElement parent, Strategy strategy) {
      return setBy(parent, strategy, false);
   }

   @Override
   public void collapse(String... titles) {
      collapse(null, titles);
   }

   @Override
   public void collapse(By... locators) {
      located(locators).forEach(panel -> set(panel, false));
   }

   @Override
   public boolean areEnabled(SmartWebElement parent, String... titles) {
      return panels(parent, titles).stream().allMatch(panel -> find(panel, BUTTON).isEnabled());
   }

   @Override
   public boolean areEnabled(String... titles) {
      return areEnabled(null, titles);
   }

   @Override
   public boolean areEnabled(By... locators) {
      return located(locators).stream().allMatch(panel -> find(panel, BUTTON).isEnabled());
   }

   @Override
   public List<String> getExpanded(SmartWebElement parent) {
      return panels(parent).stream().filter(this::isExpanded).map(this::title).toList();
   }

   @Override
   public List<String> getExpanded(By locator) {
      var panel = find(null, locator);
      return isExpanded(panel) ? List.of(title(panel)) : List.of();
   }

   @Override
   public List<String> getCollapsed(SmartWebElement parent) {
      return panels(parent).stream().filter(panel -> !isExpanded(panel)).map(this::title).toList();
   }

   @Override
   public List<String> getCollapsed(By locator) {
      var panel = find(null, locator);
      return isExpanded(panel) ? List.of() : List.of(title(panel));
   }

   @Override
   public List<String> getAll(SmartWebElement parent) {
      return panels(parent).stream().map(this::title).toList();
   }

   @Override
   public List<String> getAll(By locator) {
      return List.of(getTitle(locator));
   }

   @Override
   public String getTitle(By locator) {
      return title(find(null, locator));
   }

   @Override
   public String getText(By locator) {
      return find(find(null, locator), CONTENT).getText();
   }
}
