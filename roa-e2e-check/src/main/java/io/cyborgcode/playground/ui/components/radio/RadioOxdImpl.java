package io.cyborgcode.playground.ui.components.radio;

import io.cyborgcode.roa.ui.annotations.ImplementationOfType;
import io.cyborgcode.roa.ui.components.base.BaseComponent;
import io.cyborgcode.roa.ui.components.radio.Radio;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebElement;
import io.cyborgcode.roa.ui.util.strategy.Strategy;
import io.cyborgcode.roa.ui.util.strategy.StrategyGenerator;
import io.cyborgcode.playground.ui.types.RadioFieldTypes;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;

import java.util.List;

/**
 * OrangeHRM "oxd" implementation of the {@link Radio} component interface.
 *
 * <p>An oxd radio button is a {@code div.oxd-radio-wrapper} whose label holds a hidden
 * {@code input[type=radio]} and the visible {@code span.oxd-radio-input} the user clicks. The input's
 * selected state tells whether the option is chosen. Element locators point at the wrapper; a container
 * locator may also point at a form holding several wrappers. Text-based lookups match the label text.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@ImplementationOfType(RadioFieldTypes.Data.OXD_RADIO)
public class RadioOxdImpl extends BaseComponent implements Radio {

   private static final String WRAPPER_CLASS = "oxd-radio-wrapper";
   private static final String CLASS_ATTRIBUTE = "class";
   private static final By RADIO_WRAPPER = By.cssSelector("div." + WRAPPER_CLASS);
   private static final By RADIO_INPUT = By.cssSelector("input[type='radio']");
   private static final By RADIO_HANDLE = By.cssSelector("span.oxd-radio-input");

   public RadioOxdImpl(SmartWebDriver driver) {
      super(driver);
   }

   @Override
   public void select(final SmartWebElement container, final String radioButtonText) {
      choose(findByText(wrappers(container), radioButtonText));
   }

   @Override
   public String select(final SmartWebElement container, final Strategy strategy) {
      SmartWebElement wrapper = pickByStrategy(wrappers(container), strategy);
      choose(wrapper);
      return wrapper.getText().trim();
   }

   @Override
   public void select(final String radioButtonText) {
      choose(findByText(driver.findSmartElements(RADIO_WRAPPER), radioButtonText));
   }

   @Override
   public void select(final By radioButtonLocator) {
      choose(driver.findSmartElement(radioButtonLocator));
   }

   @Override
   public boolean isEnabled(final SmartWebElement container, final String radioButtonText) {
      return input(findByText(wrappers(container), radioButtonText)).isEnabled();
   }

   @Override
   public boolean isEnabled(final String radioButtonText) {
      return input(findByText(driver.findSmartElements(RADIO_WRAPPER), radioButtonText)).isEnabled();
   }

   @Override
   public boolean isEnabled(final By radioButtonLocator) {
      return input(driver.findSmartElement(radioButtonLocator)).isEnabled();
   }

   @Override
   public boolean isSelected(final SmartWebElement container, final String radioButtonText) {
      return input(findByText(wrappers(container), radioButtonText)).isSelected();
   }

   @Override
   public boolean isSelected(final String radioButtonText) {
      return input(findByText(driver.findSmartElements(RADIO_WRAPPER), radioButtonText)).isSelected();
   }

   @Override
   public boolean isSelected(final By radioButtonLocator) {
      return input(driver.findSmartElement(radioButtonLocator)).isSelected();
   }

   @Override
   public boolean isVisible(final SmartWebElement container, final String radioButtonText) {
      return findByText(wrappers(container), radioButtonText).isDisplayed();
   }

   @Override
   public boolean isVisible(final String radioButtonText) {
      return findByText(driver.findSmartElements(RADIO_WRAPPER), radioButtonText).isDisplayed();
   }

   @Override
   public boolean isVisible(final By radioButtonLocator) {
      return driver.findSmartElement(radioButtonLocator).isDisplayed();
   }

   @Override
   public String getSelected(final SmartWebElement container) {
      return wrappers(container).stream()
            .filter(wrapper -> input(wrapper).isSelected())
            .map(wrapper -> wrapper.getText().trim())
            .findFirst()
            .orElse("");
   }

   @Override
   public String getSelected(final By containerLocator) {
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

   private void choose(SmartWebElement wrapper) {
      if (!input(wrapper).isSelected()) {
         wrapper.findSmartElement(RADIO_HANDLE).click();
      }
   }

   private SmartWebElement input(SmartWebElement wrapper) {
      return wrapper.findSmartElement(RADIO_INPUT);
   }

   /**
    * Returns the radio wrappers of the container, or the container itself when it is a wrapper. The class
    * is checked first because {@code findSmartElements} waits and then fails when nothing matches.
    */
   private List<SmartWebElement> wrappers(SmartWebElement container) {
      String classes = container.getDomAttribute(CLASS_ATTRIBUTE);
      return classes != null && classes.contains(WRAPPER_CLASS)
            ? List.of(container)
            : container.findSmartElements(RADIO_WRAPPER);
   }

   private SmartWebElement findByText(List<SmartWebElement> wrappers, String radioButtonText) {
      return wrappers.stream()
            .filter(wrapper -> wrapper.getText().trim().equals(radioButtonText))
            .findFirst()
            .orElseThrow(() -> new NoSuchElementException(
                  String.format("Radio button with text %s not found", radioButtonText)));
   }

   private SmartWebElement pickByStrategy(List<SmartWebElement> wrappers, Strategy strategy) {
      return switch (strategy) {
         case FIRST -> StrategyGenerator.getFirstElementFromElements(wrappers);
         case LAST -> StrategyGenerator.getLastElementFromElements(wrappers);
         case RANDOM -> StrategyGenerator.getRandomElementFromElements(wrappers);
         case ALL -> throw new IllegalArgumentException("A radio group holds one value; Strategy.ALL is not supported");
      };
   }

}
