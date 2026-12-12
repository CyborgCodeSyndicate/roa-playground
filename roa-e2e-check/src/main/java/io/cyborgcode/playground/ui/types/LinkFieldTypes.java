package io.cyborgcode.playground.ui.types;

import io.cyborgcode.roa.ui.components.link.LinkComponentType;

/**
 * Registry of link component type identifiers for the OrangeHRM test framework.
 *
 * <p>Each enum constant represents a link implementation technology that can be used to tag
 * link elements. ROA {@code @ImplementationOfType} annotation uses these identifiers to select the
 * matching component implementation class at runtime.
 *
 * <ul>
 *   <li>{@link #OXD_LINK_TYPE} — OrangeHRM "oxd" Vue component library
 * </ul>
 *
 * <p>The nested {@link Data} class provides string constants used in {@code @ImplementationOfType}
 * annotations to link implementation classes (e.g. {@code LinkOxdImpl}) to their type.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum LinkFieldTypes implements LinkComponentType {

   OXD_LINK_TYPE;

   public static final class Data {

      public static final String OXD_LINK = "OXD_LINK_TYPE";

      private Data() {
      }

   }

   @Override
   public Enum getType() {
      return this;
   }

}
