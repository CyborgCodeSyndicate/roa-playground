package io.cyborgcode.roa.usage.ui.types;

import io.cyborgcode.roa.ui.components.select.SelectComponentType;

/**
 * Select technologies supported by the OrangeHRM UI.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum SelectFieldTypes implements SelectComponentType {
   OXD_SELECT;

   /**
    * Provides annotation-compatible technology names.
    *
    * @author Cyborg Code Syndicate 💍👨💻
    */
   public static final class Data {
      public static final String OXD_SELECT = "OXD_SELECT";

      private Data() {
      }
   }

   @Override
   public Enum<?> getType() {
      return this;
   }
}
