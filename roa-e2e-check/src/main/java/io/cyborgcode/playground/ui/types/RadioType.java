package io.cyborgcode.playground.ui.types;

import io.cyborgcode.roa.ui.components.radio.RadioComponentType;

/** ROA component type for OrangeHRM's OXD RadioType controls. */
public enum RadioType implements RadioComponentType {
   OXD_RADIO;

   @Override
   public Enum<?> getType() {
      return this;
   }

   public static final class Data {
      private Data() {}

      public static final String OXD_RADIO = "OXD_RADIO";
   }
}
