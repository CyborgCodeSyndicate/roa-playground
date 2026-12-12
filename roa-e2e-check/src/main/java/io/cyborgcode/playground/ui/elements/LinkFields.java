package io.cyborgcode.playground.ui.elements;

import io.cyborgcode.roa.ui.components.base.ComponentType;
import io.cyborgcode.roa.ui.components.link.LinkComponentType;
import io.cyborgcode.roa.ui.selenium.LinkUiElement;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.playground.ui.functions.ContextConsumer;
import io.cyborgcode.playground.ui.functions.SharedUi;
import io.cyborgcode.playground.ui.types.LinkFieldTypes;
import org.openqa.selenium.By;

import java.util.function.Consumer;

/**
 * Registry of link UI elements for the OrangeHRM application.
 *
 * <p>Each enum constant defines a specific link with its Selenium locator, component type (see
 * {@link LinkComponentType}), and optional before/after synchronization hooks. Links are located by
 * their target URL, which does not depend on the (untranslated) link text.
 *
 * <pre>{@code
 * quest
 *     .use(Rings.RING_OF_UI)
 *     .button().click(ButtonFields.USER_MENU)
 *     .link().click(LinkFields.LOGOUT_LINK);
 * }</pre>
 *
 * <p>The nested {@link Data} class provides string constants for annotation-based references.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum LinkFields implements LinkUiElement {
   LOGOUT_LINK(By.cssSelector("[role=menuitem][href$='/auth/logout']"), LinkFieldTypes.OXD_LINK_TYPE,
         SharedUi.WAIT_FOR_PRESENCE);

   public static final class Data {

      public static final String LOGOUT_LINK = "LOGOUT_LINK";

      private Data() {
      }

   }

   private final By locator;
   private final LinkComponentType componentType;
   private final Consumer<SmartWebDriver> before;
   private final Consumer<SmartWebDriver> after;

   LinkFields(By locator,
              LinkComponentType componentType,
              ContextConsumer before) {
      this(locator, componentType, before.asConsumer(locator), smartWebDriver -> {
      });
   }

   LinkFields(By locator,
              LinkComponentType componentType,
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
