package io.cyborgcode.roa.usage.ui.types;

import io.cyborgcode.roa.ui.components.alert.AlertComponentType;

/**
 * OXD toast implementation technology.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum AlertFieldTypes implements AlertComponentType {
   OXD_ALERT;

   /**
    * Provides annotation-compatible names for the enclosing enum.
    *
    * @author Cyborg Code Syndicate 💍👨💻
    */
   public static final class Data {
      public static final String OXD_ALERT = "OXD_ALERT";

      private Data() {
      }
   }

   @Override
   public Enum<?> getType() {
      return this;
   }
}
