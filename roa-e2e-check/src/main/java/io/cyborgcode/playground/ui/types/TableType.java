package io.cyborgcode.playground.ui.types;

import io.cyborgcode.roa.ui.components.table.base.TableComponentType;

/** ROA component type for OrangeHRM's OXD TableType controls. */
public enum TableType implements TableComponentType {
   OXD_TABLE;

   @Override
   public Enum<?> getType() {
      return this;
   }

   public static final class Data {
      private Data() {}

      public static final String OXD_TABLE = "OXD_TABLE";
   }
}
