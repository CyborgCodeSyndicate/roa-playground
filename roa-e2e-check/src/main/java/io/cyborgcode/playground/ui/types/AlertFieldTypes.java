package io.cyborgcode.playground.ui.types;

import io.cyborgcode.roa.ui.components.alert.AlertComponentType;

/**
 * Registry of alert component type identifiers for the OrangeHRM test framework.
 *
 * <p>Each enum constant represents a alert implementation technology that can be used to tag
 * alert elements. ROA {@code @ImplementationOfType} annotation uses these identifiers to select the
 * matching component implementation class at runtime.
 *
 * <ul>
 *   <li>{@link #OXD_ALERT_TYPE} — OrangeHRM "oxd" Vue component library
 * </ul>
 *
 * <p>The nested {@link Data} class provides string constants used in {@code @ImplementationOfType}
 * annotations to link implementation classes (e.g. {@code AlertOxdImpl}) to their type.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum AlertFieldTypes implements AlertComponentType {

   OXD_ALERT_TYPE;

   public static final class Data {

      public static final String OXD_ALERT = "OXD_ALERT_TYPE";

      private Data() {
      }

   }

   @Override
   public Enum getType() {
      return this;
   }

}
