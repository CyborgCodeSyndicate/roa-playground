package io.cyborgcode.playground.ui.types;

import io.cyborgcode.roa.ui.components.checkbox.CheckboxComponentType;

/** ROA component type for OrangeHRM's OXD CheckboxType controls. */
public enum CheckboxType implements CheckboxComponentType {
   OXD_CHECKBOX;

   @Override
   public Enum<?> getType() {
      return this;
   }

   public static final class Data {
      private Data() {}

      public static final String OXD_CHECKBOX = "OXD_CHECKBOX";
   }
}
