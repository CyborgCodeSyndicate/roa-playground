package io.cyborgcode.playground.ui.types;

import io.cyborgcode.roa.ui.components.loader.LoaderComponentType;

/** ROA component type for OrangeHRM's OXD LoaderType controls. */
public enum LoaderType implements LoaderComponentType {
   OXD_LOADER;

   @Override
   public Enum<?> getType() {
      return this;
   }

   public static final class Data {
      private Data() {}

      public static final String OXD_LOADER = "OXD_LOADER";
   }
}
