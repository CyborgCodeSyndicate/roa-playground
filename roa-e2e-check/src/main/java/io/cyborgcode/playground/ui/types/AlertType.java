package io.cyborgcode.playground.ui.types;

import io.cyborgcode.roa.ui.components.alert.AlertComponentType;

/** ROA component type for OrangeHRM's OXD AlertType controls. */
public enum AlertType implements AlertComponentType {
   OXD_ALERT;

   @Override
   public Enum<?> getType() {
      return this;
   }

   public static final class Data {
      private Data() {}

      public static final String OXD_ALERT = "OXD_ALERT";
   }
}
