package io.cyborgcode.playground.ui.types;

import io.cyborgcode.roa.ui.components.tab.TabComponentType;

/**
 * Registry of tab component type identifiers for the OrangeHRM test framework.
 *
 * <p>Each enum constant represents a tab implementation technology that can be used to tag
 * tab elements. ROA {@code @ImplementationOfType} annotation uses these identifiers to select the
 * matching component implementation class at runtime.
 *
 * <ul>
 *   <li>{@link #OXD_TAB_TYPE} — OrangeHRM "oxd" Vue component library
 * </ul>
 *
 * <p>The nested {@link Data} class provides string constants used in {@code @ImplementationOfType}
 * annotations to link implementation classes (e.g. {@code TabOxdImpl}) to their type.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum TabFieldTypes implements TabComponentType {

   OXD_TAB_TYPE;

   public static final class Data {

      public static final String OXD_TAB = "OXD_TAB_TYPE";

      private Data() {
      }

   }

   @Override
   public Enum getType() {
      return this;
   }

}
