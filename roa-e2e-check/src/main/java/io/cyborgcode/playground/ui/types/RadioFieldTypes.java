package io.cyborgcode.playground.ui.types;

import io.cyborgcode.roa.ui.components.radio.RadioComponentType;

/**
 * Registry of radio button component type identifiers for the OrangeHRM test framework.
 *
 * <p>Each enum constant represents a radio button implementation technology that can be used to tag
 * radio button elements. ROA {@code @ImplementationOfType} annotation uses these identifiers to select the
 * matching component implementation class at runtime.
 *
 * <ul>
 *   <li>{@link #OXD_RADIO_TYPE} — OrangeHRM "oxd" Vue component library
 * </ul>
 *
 * <p>The nested {@link Data} class provides string constants used in {@code @ImplementationOfType}
 * annotations to link implementation classes (e.g. {@code RadioOxdImpl}) to their type.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum RadioFieldTypes implements RadioComponentType {

   OXD_RADIO_TYPE;

   public static final class Data {

      public static final String OXD_RADIO = "OXD_RADIO_TYPE";

      private Data() {
      }

   }

   @Override
   public Enum getType() {
      return this;
   }

}
