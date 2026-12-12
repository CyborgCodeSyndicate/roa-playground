package io.cyborgcode.playground.ui.types;

import io.cyborgcode.roa.ui.components.checkbox.CheckboxComponentType;

/**
 * Registry of checkbox component type identifiers for the OrangeHRM test framework.
 *
 * <p>Each enum constant represents a checkbox implementation technology that can be used to tag
 * checkbox elements. ROA {@code @ImplementationOfType} annotation uses these identifiers to select the
 * matching component implementation class at runtime.
 *
 * <ul>
 *   <li>{@link #OXD_CHECKBOX_TYPE} — OrangeHRM "oxd" Vue component library
 * </ul>
 *
 * <p>The nested {@link Data} class provides string constants used in {@code @ImplementationOfType}
 * annotations to link implementation classes (e.g. {@code CheckboxOxdImpl}) to their type.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum CheckboxFieldTypes implements CheckboxComponentType {

   OXD_CHECKBOX_TYPE;

   public static final class Data {

      public static final String OXD_CHECKBOX = "OXD_CHECKBOX_TYPE";

      private Data() {
      }

   }

   @Override
   public Enum getType() {
      return this;
   }

}
