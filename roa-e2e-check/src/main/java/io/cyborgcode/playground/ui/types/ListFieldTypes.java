package io.cyborgcode.playground.ui.types;

import io.cyborgcode.roa.ui.components.list.ItemListComponentType;

/**
 * Registry of item list (menu) component type identifiers for the OrangeHRM test framework.
 *
 * <p>Each enum constant represents a item list (menu) implementation technology that can be used to tag
 * item list (menu) elements. ROA {@code @ImplementationOfType} annotation uses these identifiers to select the
 * matching component implementation class at runtime.
 *
 * <ul>
 *   <li>{@link #OXD_LIST_TYPE} — OrangeHRM "oxd" Vue component library
 * </ul>
 *
 * <p>The nested {@link Data} class provides string constants used in {@code @ImplementationOfType}
 * annotations to link implementation classes (e.g. {@code ListOxdImpl}) to their type.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum ListFieldTypes implements ItemListComponentType {

   OXD_LIST_TYPE;

   public static final class Data {

      public static final String OXD_LIST = "OXD_LIST_TYPE";

      private Data() {
      }

   }

   @Override
   public Enum getType() {
      return this;
   }

}
