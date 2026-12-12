package io.cyborgcode.playground.ui.elements;

import io.cyborgcode.roa.ui.components.base.ComponentType;
import io.cyborgcode.roa.ui.components.loader.LoaderComponentType;
import io.cyborgcode.roa.ui.selenium.LoaderUiElement;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.playground.ui.types.LoaderFieldTypes;
import org.openqa.selenium.By;

import java.util.function.Consumer;

/**
 * Registry of loader (spinner) UI elements for the OrangeHRM application.
 *
 * <p>Each enum constant defines one loader with its locator and component type (see
 * {@link LoaderComponentType}). Tables and forms show their loader while their data is requested.
 *
 * <pre>{@code
 * quest
 *     .use(Rings.RING_OF_UI)
 *     .loader().waitToBeRemoved(LoaderFields.TABLE_LOADER, 10);
 * }</pre>
 *
 * <p>The nested {@link Data} class provides string constants for annotation-based references.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum LoaderFields implements LoaderUiElement {
   TABLE_LOADER(By.cssSelector(".oxd-table-loader"), LoaderFieldTypes.OXD_LOADER_TYPE),
   FORM_LOADER(By.cssSelector(".oxd-form-loader"), LoaderFieldTypes.OXD_LOADER_TYPE);

   public static final class Data {

      public static final String TABLE_LOADER = "TABLE_LOADER";
      public static final String FORM_LOADER = "FORM_LOADER";

      private Data() {
      }

   }

   private final By locator;
   private final LoaderComponentType componentType;
   private final Consumer<SmartWebDriver> before;
   private final Consumer<SmartWebDriver> after;

   LoaderFields(By locator,
                LoaderComponentType componentType) {
      this(locator, componentType, smartWebDriver -> {
      }, smartWebDriver -> {
      });
   }

   LoaderFields(By locator,
                LoaderComponentType componentType,
                Consumer<SmartWebDriver> before,
                Consumer<SmartWebDriver> after) {
      this.locator = locator;
      this.componentType = componentType;
      this.before = before;
      this.after = after;
   }

   @Override
   public By locator() {
      return locator;
   }

   @Override
   public <T extends ComponentType> T componentType() {
      return (T) componentType;
   }

   @Override
   public Enum<?> enumImpl() {
      return this;
   }

   @Override
   public Consumer<SmartWebDriver> before() {
      return before;
   }

   @Override
   public Consumer<SmartWebDriver> after() {
      return after;
   }

}
