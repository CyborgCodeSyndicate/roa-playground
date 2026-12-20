package io.cyborgcode.roa.usage.ui.types;

import io.cyborgcode.roa.ui.components.button.ButtonComponentType;

/**
 * Declares OXD button component types.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum ButtonFieldTypes implements ButtonComponentType {

   OXD_BUTTON;

   /**
    * Provides annotation-compatible names for the enclosing enum.
    *
    * @author Cyborg Code Syndicate 💍👨💻
    */
   public static final class Data {
      public static final String OXD_BUTTON = "OXD_BUTTON";

      private Data() {
      }
   }

   @Override
   public Enum<?> getType() {
      return this;
   }
}
