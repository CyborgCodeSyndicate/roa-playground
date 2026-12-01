package io.cyborgcode.playground.ui.types;

import io.cyborgcode.roa.ui.components.modal.ModalComponentType;

/** ROA component type for OrangeHRM's OXD ModalType controls. */
public enum ModalType implements ModalComponentType {
   OXD_MODAL;

   @Override
   public Enum<?> getType() {
      return this;
   }

   public static final class Data {
      private Data() {}

      public static final String OXD_MODAL = "OXD_MODAL";
   }
}
