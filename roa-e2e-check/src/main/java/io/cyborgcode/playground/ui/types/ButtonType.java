package io.cyborgcode.playground.ui.types;

import io.cyborgcode.roa.ui.components.button.ButtonComponentType;

/** ROA component type for OrangeHRM's OXD ButtonType controls. */
public enum ButtonType implements ButtonComponentType {
   OXD_BUTTON;

   @Override
   public Enum<?> getType() {
      return this;
   }

   public static final class Data {
      private Data() {}

      public static final String OXD_BUTTON = "OXD_BUTTON";
   }
}
