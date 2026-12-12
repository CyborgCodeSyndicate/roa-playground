package io.cyborgcode.playground.ui.components.accordion;

import io.cyborgcode.roa.ui.annotations.ImplementationOfType;
import io.cyborgcode.roa.ui.components.accordion.Accordion;
import io.cyborgcode.roa.ui.components.base.BaseComponent;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebElement;
import io.cyborgcode.roa.ui.util.strategy.Strategy;
import io.cyborgcode.roa.ui.util.strategy.StrategyGenerator;
import io.cyborgcode.playground.ui.types.AccordionFieldTypes;
import org.openqa.selenium.By;

import java.util.Arrays;
import java.util.List;

/**
 * OrangeHRM "oxd" implementation of the {@link Accordion} component interface, for the collapsible
 * filter panel above list tables.
 *
 * <p>A panel ({@code .oxd-table-filter}) has a header with its title and a caret button, and a filter
 * area ({@code .oxd-table-filter-area}). The caret button hides the area ({@code display: none}) and
 * shows it again; the area stays in the page, so its visibility tells whether the panel is expanded.
 * Element locators point at the panel; a container may hold several panels or be a panel itself.
 * Text-based lookups match the panel title.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@ImplementationOfType(AccordionFieldTypes.Data.OXD_ACCORDION)
public class AccordionOxdImpl extends BaseComponent implements Accordion {

   private static final String PANEL_CLASS = "oxd-table-filter";
   private static final String CLASS_ATTRIBUTE = "class";
   private static final By PANEL = By.cssSelector("." + PANEL_CLASS);
   private static final By TITLE = By.cssSelector(".oxd-table-filter-header-title");
   private static final By TOGGLE_BUTTON = By.cssSelector(".oxd-table-filter-header button");
   private static final By CONTENT = By.cssSelector(".oxd-table-filter-area");

   public AccordionOxdImpl(SmartWebDriver driver) {
      super(driver);
   }

   @Override
   public void expand(final SmartWebElement container, final String... accordionText) {
      findByTitles(panels(container), accordionText).forEach(panel -> setExpanded(panel, true));
   }

   @Override
   public String expand(final SmartWebElement container, final Strategy strategy) {
      return setByStrategy(panels(container), strategy, true);
   }

   @Override
   public void expand(final String... accordionText) {
      findByTitles(driver.findSmartElements(PANEL), accordionText).forEach(panel -> setExpanded(panel, true));
   }

   @Override
   public void expand(final By... accordionLocator) {
      located(accordionLocator).forEach(panel -> setExpanded(panel, true));
   }

   @Override
   public void collapse(final SmartWebElement container, final String... accordionText) {
      findByTitles(panels(container), accordionText).forEach(panel -> setExpanded(panel, false));
   }

   @Override
   public String collapse(final SmartWebElement container, final Strategy strategy) {
      return setByStrategy(panels(container), strategy, false);
   }

   @Override
   public void collapse(final String... accordionText) {
      findByTitles(driver.findSmartElements(PANEL), accordionText).forEach(panel -> setExpanded(panel, false));
   }

   @Override
   public void collapse(final By... accordionLocator) {
      located(accordionLocator).forEach(panel -> setExpanded(panel, false));
   }

   @Override
   public boolean areEnabled(final SmartWebElement container, final String... accordionText) {
      return findByTitles(panels(container), accordionText).stream().allMatch(this::isToggleEnabled);
   }

   @Override
   public boolean areEnabled(final String... accordionText) {
      return findByTitles(driver.findSmartElements(PANEL), accordionText).stream().allMatch(this::isToggleEnabled);
   }

   @Override
   public boolean areEnabled(final By... accordionLocator) {
      return located(accordionLocator).stream().allMatch(this::isToggleEnabled);
   }

   @Override
   public List<String> getExpanded(final SmartWebElement container) {
      return panels(container).stream().filter(this::isExpanded).map(this::title).toList();
   }

   @Override
   public List<String> getExpanded(final By containerLocator) {
      return getExpanded(driver.findSmartElement(containerLocator));
   }

   @Override
   public List<String> getCollapsed(final SmartWebElement container) {
      return panels(container).stream().filter(panel -> !isExpanded(panel)).map(this::title).toList();
   }

   @Override
   public List<String> getCollapsed(final By containerLocator) {
      return getCollapsed(driver.findSmartElement(containerLocator));
   }

   @Override
   public List<String> getAll(final SmartWebElement container) {
      return panels(container).stream().map(this::title).toList();
   }

   @Override
   public List<String> getAll(final By containerLocator) {
      return getAll(driver.findSmartElement(containerLocator));
   }

   @Override
   public String getTitle(final By accordionLocator) {
      return title(driver.findSmartElement(accordionLocator));
   }

   @Override
   public String getText(final By accordionLocator) {
      return driver.findSmartElement(accordionLocator).findSmartElement(CONTENT).getText().trim();
   }

   private void setExpanded(SmartWebElement panel, boolean expanded) {
      if (isExpanded(panel) != expanded) {
         panel.findSmartElement(TOGGLE_BUTTON).click();
         driver.getWait().until(webDriver -> isExpanded(panel) == expanded);
      }
   }

   private boolean isExpanded(SmartWebElement panel) {
      return panel.findSmartElement(CONTENT).isDisplayed();
   }

   private boolean isToggleEnabled(SmartWebElement panel) {
      return panel.findSmartElement(TOGGLE_BUTTON).isEnabled();
   }

   private String title(SmartWebElement panel) {
      return panel.findSmartElement(TITLE).getText().trim();
   }

   private String setByStrategy(List<SmartWebElement> panels, Strategy strategy, boolean expanded) {
      if (strategy == Strategy.ALL) {
         panels.forEach(panel -> setExpanded(panel, expanded));
         return String.join(", ", panels.stream().map(this::title).toList());
      }
      SmartWebElement panel = switch (strategy) {
         case FIRST -> StrategyGenerator.getFirstElementFromElements(panels);
         case LAST -> StrategyGenerator.getLastElementFromElements(panels);
         default -> StrategyGenerator.getRandomElementFromElements(panels);
      };
      setExpanded(panel, expanded);
      return title(panel);
   }

   private List<SmartWebElement> located(By... accordionLocators) {
      return Arrays.stream(accordionLocators).map(driver::findSmartElement).toList();
   }

   /**
    * Returns the panels of the container, or the container itself when it is a panel. The class is checked
    * first because {@code findSmartElements} waits and then fails when nothing matches.
    */
   private List<SmartWebElement> panels(SmartWebElement container) {
      String classes = container.getDomAttribute(CLASS_ATTRIBUTE);
      return classes != null && Arrays.asList(classes.split("\\s+")).contains(PANEL_CLASS)
            ? List.of(container)
            : container.findSmartElements(PANEL);
   }

   private List<SmartWebElement> findByTitles(List<SmartWebElement> panels, String... titles) {
      List<String> wanted = Arrays.asList(titles);
      return panels.stream().filter(panel -> wanted.contains(title(panel))).toList();
   }

}
