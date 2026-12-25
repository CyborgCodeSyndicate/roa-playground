package io.cyborgcode.roa.usage.ui.types;

import io.cyborgcode.roa.ui.components.table.base.TableComponentType;

/**
 * Table technologies supported by the OrangeHRM UI.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum TableFieldTypes implements TableComponentType {
   OXD_TABLE;

   /**
    * Provides annotation-compatible table type names.
    *
    * @author Cyborg Code Syndicate 💍👨💻
    */
   public static final class Data {
      public static final String OXD_TABLE = "OXD_TABLE";

      private Data() {
      }
   }

   @Override
   public Enum<?> getType() {
      return this;
   }
}
