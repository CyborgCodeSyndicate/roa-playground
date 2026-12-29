package io.cyborgcode.playground.ui.types;

import io.cyborgcode.roa.ui.components.accordion.AccordionComponentType;

/** ROA component type for OrangeHRM's OXD AccordionType controls. */
public enum AccordionType implements AccordionComponentType {
   OXD_ACCORDION;

   @Override
   public Enum<?> getType() {
      return this;
   }

   public static final class Data {
      private Data() {}

      public static final String OXD_ACCORDION = "OXD_ACCORDION";
   }
}
