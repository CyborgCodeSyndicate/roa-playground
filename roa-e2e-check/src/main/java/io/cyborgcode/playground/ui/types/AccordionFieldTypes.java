package io.cyborgcode.playground.ui.types;

import io.cyborgcode.roa.ui.components.accordion.AccordionComponentType;

/**
 * Registry of accordion (collapsible panel) component type identifiers for the OrangeHRM test framework.
 *
 * <p>Each enum constant represents a accordion (collapsible panel) implementation technology that can be used to tag
 * accordion (collapsible panel) elements. ROA {@code @ImplementationOfType} annotation uses these identifiers to select the
 * matching component implementation class at runtime.
 *
 * <ul>
 *   <li>{@link #OXD_ACCORDION_TYPE} — OrangeHRM "oxd" Vue component library
 * </ul>
 *
 * <p>The nested {@link Data} class provides string constants used in {@code @ImplementationOfType}
 * annotations to link implementation classes (e.g. {@code AccordionOxdImpl}) to their type.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum AccordionFieldTypes implements AccordionComponentType {

   OXD_ACCORDION_TYPE;

   public static final class Data {

      public static final String OXD_ACCORDION = "OXD_ACCORDION_TYPE";

      private Data() {
      }

   }

   @Override
   public Enum getType() {
      return this;
   }

}
