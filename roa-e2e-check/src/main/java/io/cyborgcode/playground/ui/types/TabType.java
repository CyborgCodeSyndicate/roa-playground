package io.cyborgcode.playground.ui.types;

import io.cyborgcode.roa.ui.components.tab.TabComponentType;

/** ROA component type for OrangeHRM's OXD TabType controls. */
public enum TabType implements TabComponentType {
   OXD_TAB;

   @Override
   public Enum<?> getType() {
      return this;
   }

   public static final class Data {
      private Data() {}

      public static final String OXD_TAB = "OXD_TAB";
   }
}
