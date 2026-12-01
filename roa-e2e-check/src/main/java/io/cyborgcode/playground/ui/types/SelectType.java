package io.cyborgcode.playground.ui.types;

import io.cyborgcode.roa.ui.components.select.SelectComponentType;

/** ROA component type for OrangeHRM's OXD SelectType controls. */
public enum SelectType implements SelectComponentType {
   OXD_SELECT,
   OXD_EMPLOYEE_SELECT;

   @Override
   public Enum<?> getType() {
      return this;
   }

   public static final class Data {
      private Data() {}

      public static final String OXD_SELECT = "OXD_SELECT";
      public static final String OXD_EMPLOYEE_SELECT = "OXD_EMPLOYEE_SELECT";
   }
}
