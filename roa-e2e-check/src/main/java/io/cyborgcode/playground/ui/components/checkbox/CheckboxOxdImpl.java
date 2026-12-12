package io.cyborgcode.playground.ui.components.checkbox;

import io.cyborgcode.roa.ui.annotations.ImplementationOfType;
import io.cyborgcode.roa.ui.components.base.BaseComponent;
import io.cyborgcode.roa.ui.components.checkbox.Checkbox;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebElement;
import io.cyborgcode.roa.ui.util.strategy.Strategy;
import io.cyborgcode.roa.ui.util.strategy.StrategyGenerator;
import io.cyborgcode.playground.ui.types.CheckboxFieldTypes;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;

import java.util.Arrays;
import java.util.List;

/**
 * OrangeHRM "oxd" implementation of the {@link Checkbox} component interface.
 *
 * <p>An oxd checkbox is a {@code div.oxd-checkbox-wrapper} whose label holds a hidden
 * {@code input[type=checkbox]} and the visible {@code span.oxd-checkbox-input} the user clicks. The
 * input's selected state tells whether the box is ticked. Element locators point at the wrapper; a
 * container locator may also point at an element holding several wrappers (a form or a table). Text-based
 * lookups match the label text; table row checkboxes have none.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@ImplementationOfType(CheckboxFieldTypes.Data.OXD_CHECKBOX)
public class CheckboxOxdImpl extends BaseComponent implements Checkbox {

   private static final String WRAPPER_CLASS = "oxd-checkbox-wrapper";
   private static final String CLASS_ATTRIBUTE = "class";
   private static final By CHECKBOX_WRAPPER = By.cssSelector("div." + WRAPPER_CLASS);
   private static final By CHECKBOX_INPUT = By.cssSelector("input[type='checkbox']");
   private static final By CHECKBOX_HANDLE = By.cssSelector("span.oxd-checkbox-input");

   public CheckboxOxdImpl(SmartWebDriver driver) {
      super(driver);
   }

   @Override
   public void select(final SmartWebElement container, final String... checkBoxText) {
      findByTexts(wrappers(container), checkBoxText).forEach(wrapper -> tick(wrapper, true));
   }

   @Override
   public String select(final SmartWebElement container, final Strategy strategy) {
      return tickByStrategy(wrappers(container), strategy, true);
   }

   @Override
   public void select(final String... checkBoxText) {
      findByTexts(driver.findSmartElements(CHECKBOX_WRAPPER), checkBoxText).forEach(wrapper -> tick(wrapper, true));
   }

   @Override
   public void select(final By... checkBoxLocator) {
      located(checkBoxLocator).forEach(wrapper -> tick(wrapper, true));
   }

   @Override
   public void deSelect(final SmartWebElement container, final String... checkBoxText) {
      findByTexts(wrappers(container), checkBoxText).forEach(wrapper -> tick(wrapper, false));
   }

   @Override
   public String deSelect(final SmartWebElement container, final Strategy strategy) {
      return tickByStrategy(wrappers(container), strategy, false);
   }

   @Override
   public void deSelect(final String... checkBoxText) {
      findByTexts(driver.findSmartElements(CHECKBOX_WRAPPER), checkBoxText).forEach(wrapper -> tick(wrapper, false));
   }

   @Override
   public void deSelect(final By... checkBoxLocator) {
      located(checkBoxLocator).forEach(wrapper -> tick(wrapper, false));
   }

   @Override
   public boolean areSelected(final SmartWebElement container, final String... checkBoxText) {
      return findByTexts(wrappers(container), checkBoxText).stream().allMatch(this::isTicked);
   }

   @Override
   public boolean areSelected(final String... checkBoxText) {
      return findByTexts(driver.findSmartElements(CHECKBOX_WRAPPER), checkBoxText).stream().allMatch(this::isTicked);
   }

   @Override
   public boolean areSelected(final By... checkBoxLocator) {
      return located(checkBoxLocator).stream().allMatch(this::isTicked);
   }

   @Override
   public boolean areEnabled(final SmartWebElement container, final String... checkBoxText) {
      return findByTexts(wrappers(container), checkBoxText).stream().allMatch(this::isUsable);
   }

   @Override
   public boolean areEnabled(final String... checkBoxText) {
      return findByTexts(driver.findSmartElements(CHECKBOX_WRAPPER), checkBoxText).stream().allMatch(this::isUsable);
   }

   @Override
   public boolean areEnabled(final By... checkBoxLocator) {
      return located(checkBoxLocator).stream().allMatch(this::isUsable);
   }

   @Override
   public List<String> getSelected(final SmartWebElement container) {
      return wrappers(container).stream()
            .filter(this::isTicked)
            .map(wrapper -> wrapper.getText().trim())
            .toList();
   }

   @Override
   public List<String> getSelected(final By containerLocator) {
      return getSelected(driver.findSmartElement(containerLocator));
   }

   @Override
   public List<String> getAll(final SmartWebElement container) {
      return wrappers(container).stream().map(wrapper -> wrapper.getText().trim()).toList();
   }

   @Override
   public List<String> getAll(final By containerLocator) {
      return getAll(driver.findSmartElement(containerLocator));
   }

   private void tick(SmartWebElement wrapper, boolean ticked) {
      if (isTicked(wrapper) != ticked) {
         wrapper.findSmartElement(CHECKBOX_HANDLE).click();
      }
   }

   private boolean isTicked(SmartWebElement wrapper) {
      return wrapper.findSmartElement(CHECKBOX_INPUT).isSelected();
   }

   private boolean isUsable(SmartWebElement wrapper) {
      return wrapper.findSmartElement(CHECKBOX_INPUT).isEnabled();
   }

   private String tickByStrategy(List<SmartWebElement> wrappers, Strategy strategy, boolean ticked) {
      if (strategy == Strategy.ALL) {
         wrappers.forEach(wrapper -> tick(wrapper, ticked));
         return String.join(", ", wrappers.stream().map(wrapper -> wrapper.getText().trim()).toList());
      }
      SmartWebElement wrapper = switch (strategy) {
         case FIRST -> StrategyGenerator.getFirstElementFromElements(wrappers);
         case LAST -> StrategyGenerator.getLastElementFromElements(wrappers);
         default -> StrategyGenerator.getRandomElementFromElements(wrappers);
      };
      tick(wrapper, ticked);
      return wrapper.getText().trim();
   }

   private List<SmartWebElement> located(By... checkBoxLocators) {
      return Arrays.stream(checkBoxLocators).map(driver::findSmartElement).toList();
   }

   /**
    * Returns the checkbox wrappers of the container, or the container itself when it is a wrapper. The class
    * is checked first because {@code findSmartElements} waits and then fails when nothing matches.
    */
   private List<SmartWebElement> wrappers(SmartWebElement container) {
      String classes = container.getDomAttribute(CLASS_ATTRIBUTE);
      return classes != null && classes.contains(WRAPPER_CLASS)
            ? List.of(container)
            : container.findSmartElements(CHECKBOX_WRAPPER);
   }

   private List<SmartWebElement> findByTexts(List<SmartWebElement> wrappers, String... checkBoxTexts) {
      return Arrays.stream(checkBoxTexts)
            .map(text -> wrappers.stream()
                  .filter(wrapper -> wrapper.getText().trim().equals(text))
                  .findFirst()
                  .orElseThrow(() -> new NoSuchElementException(
                        String.format("Checkbox with text %s not found", text))))
            .toList();
   }

}
