package io.cyborgcode.playground.ui.types;

import io.cyborgcode.roa.ui.components.input.InputComponentType;

/** ROA component type for OrangeHRM's OXD InputType controls. */
public enum InputType implements InputComponentType {
   OXD_INPUT;

   @Override
   public Enum<?> getType() {
      return this;
   }

   public static final class Data {
      private Data() {}

      public static final String OXD_INPUT = "OXD_INPUT";
   }
}
