package io.cyborgcode.playground.ui.types;

import io.cyborgcode.roa.ui.components.list.ItemListComponentType;

/** ROA component type for OrangeHRM's OXD ItemListType controls. */
public enum ItemListType implements ItemListComponentType {
   OXD_LIST;

   @Override
   public Enum<?> getType() {
      return this;
   }

   public static final class Data {
      private Data() {}

      public static final String OXD_LIST = "OXD_LIST";
   }
}
