package io.cyborgcode.playground.ui.types;

import io.cyborgcode.roa.ui.components.button.ButtonComponentType;

/**
 * Registry of button component type identifiers for the OrangeHRM test framework.
 *
 * <p>Each enum constant represents a button implementation technology that can be used to tag
 * button elements. ROA {@code @ImplementationOfType} annotation uses these identifiers to select the
 * matching component implementation class at runtime.
 *
 * <ul>
 *   <li>{@link #OXD_BUTTON_TYPE} — OrangeHRM "oxd" Vue component library
 * </ul>
 *
 * <p>The nested {@link Data} class provides string constants used in {@code @ImplementationOfType}
 * annotations to link implementation classes (e.g. {@code ButtonOxdImpl}) to their type.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum ButtonFieldTypes implements ButtonComponentType {

   OXD_BUTTON_TYPE;

   public static final class Data {

      public static final String OXD_BUTTON = "OXD_BUTTON_TYPE";

      private Data() {
      }

   }

   @Override
   public Enum getType() {
      return this;
   }

}
