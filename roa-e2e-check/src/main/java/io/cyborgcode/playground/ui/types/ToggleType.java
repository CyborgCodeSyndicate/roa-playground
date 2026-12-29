package io.cyborgcode.playground.ui.types;

import io.cyborgcode.roa.ui.components.toggle.ToggleComponentType;

/** ROA component type for OrangeHRM's OXD ToggleType controls. */
public enum ToggleType implements ToggleComponentType {
   OXD_TOGGLE;

   @Override
   public Enum<?> getType() {
      return this;
   }

   public static final class Data {
      private Data() {}

      public static final String OXD_TOGGLE = "OXD_TOGGLE";
   }
}
