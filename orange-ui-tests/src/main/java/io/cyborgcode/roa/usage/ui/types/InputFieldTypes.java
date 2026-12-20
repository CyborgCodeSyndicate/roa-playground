package io.cyborgcode.roa.usage.ui.types;

import io.cyborgcode.roa.ui.components.input.InputComponentType;

/**
 * Declares OXD input component types.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum InputFieldTypes implements InputComponentType {

   OXD_INPUT;

   /**
    * Provides annotation-compatible names for the enclosing enum.
    *
    * @author Cyborg Code Syndicate 💍👨💻
    */
   public static final class Data {
      public static final String OXD_INPUT = "OXD_INPUT";

      private Data() {
      }
   }

   @Override
   public Enum<?> getType() {
      return this;
   }
}
