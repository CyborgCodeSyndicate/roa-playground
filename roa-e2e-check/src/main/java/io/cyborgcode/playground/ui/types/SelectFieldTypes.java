package io.cyborgcode.playground.ui.types;

import io.cyborgcode.roa.ui.components.select.SelectComponentType;

/**
 * Registry of select (dropdown) component type identifiers for the OrangeHRM test framework.
 *
 * <p>Each enum constant represents a select (dropdown) implementation technology that can be used to tag
 * select elements. ROA {@code @ImplementationOfType} annotation uses these identifiers to select the
 * matching component implementation class at runtime.
 *
 * <ul>
 *   <li>{@link #OXD_SELECT_TYPE} — OrangeHRM "oxd" Vue component library
 *   <li>{@link #OXD_AUTOCOMPLETE_TYPE} — oxd multi-value employee autocomplete, whose options come from a
 *       server lookup of the typed text and whose chosen values are chips
 * </ul>
 *
 * <p>The nested {@link Data} class provides string constants used in {@code @ImplementationOfType}
 * annotations to link implementation classes (e.g. {@code SelectOxdImpl}) to their type.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum SelectFieldTypes implements SelectComponentType {

   OXD_SELECT_TYPE,
   OXD_AUTOCOMPLETE_TYPE;

   public static final class Data {

      public static final String OXD_SELECT = "OXD_SELECT_TYPE";
      public static final String OXD_AUTOCOMPLETE = "OXD_AUTOCOMPLETE_TYPE";

      private Data() {
      }

   }

   @Override
   public Enum getType() {
      return this;
   }

}
