package io.cyborgcode.playground.ui.types;

import io.cyborgcode.roa.ui.components.toggle.ToggleComponentType;

/**
 * Registry of toggle (switch) component type identifiers for the OrangeHRM test framework.
 *
 * <p>Each enum constant represents a toggle (switch) implementation technology that can be used to tag
 * toggle elements. ROA {@code @ImplementationOfType} annotation uses these identifiers to select the
 * matching component implementation class at runtime.
 *
 * <ul>
 *   <li>{@link #OXD_TOGGLE_TYPE} — OrangeHRM "oxd" Vue component library
 * </ul>
 *
 * <p>The nested {@link Data} class provides string constants used in {@code @ImplementationOfType}
 * annotations to link implementation classes (e.g. {@code ToggleOxdImpl}) to their type.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum ToggleFieldTypes implements ToggleComponentType {

   OXD_TOGGLE_TYPE;

   public static final class Data {

      public static final String OXD_TOGGLE = "OXD_TOGGLE_TYPE";

      private Data() {
      }

   }

   @Override
   public Enum getType() {
      return this;
   }

}
