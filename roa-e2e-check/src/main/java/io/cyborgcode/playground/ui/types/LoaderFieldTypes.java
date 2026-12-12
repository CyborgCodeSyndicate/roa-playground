package io.cyborgcode.playground.ui.types;

import io.cyborgcode.roa.ui.components.loader.LoaderComponentType;

/**
 * Registry of loader (spinner) component type identifiers for the OrangeHRM test framework.
 *
 * <p>Each enum constant represents a loader (spinner) implementation technology that can be used to tag
 * loader (spinner) elements. ROA {@code @ImplementationOfType} annotation uses these identifiers to select the
 * matching component implementation class at runtime.
 *
 * <ul>
 *   <li>{@link #OXD_LOADER_TYPE} — OrangeHRM "oxd" Vue component library
 * </ul>
 *
 * <p>The nested {@link Data} class provides string constants used in {@code @ImplementationOfType}
 * annotations to link implementation classes (e.g. {@code LoaderOxdImpl}) to their type.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum LoaderFieldTypes implements LoaderComponentType {

   OXD_LOADER_TYPE;

   public static final class Data {

      public static final String OXD_LOADER = "OXD_LOADER_TYPE";

      private Data() {
      }

   }

   @Override
   public Enum getType() {
      return this;
   }

}
