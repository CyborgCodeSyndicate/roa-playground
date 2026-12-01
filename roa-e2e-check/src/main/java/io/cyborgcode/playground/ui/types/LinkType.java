package io.cyborgcode.playground.ui.types;

import io.cyborgcode.roa.ui.components.link.LinkComponentType;

/** ROA component type for OrangeHRM's OXD LinkType controls. */
public enum LinkType implements LinkComponentType {
   OXD_LINK;

   @Override
   public Enum<?> getType() {
      return this;
   }

   public static final class Data {
      private Data() {}

      public static final String OXD_LINK = "OXD_LINK";
   }
}
