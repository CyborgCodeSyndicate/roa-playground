package io.cyborgcode.playground.ui.types;

import io.cyborgcode.roa.ui.components.input.InputComponentType;

/**
 * Registry of input field component type identifiers for the OrangeHRM test framework.
 *
 * <p>Each enum constant represents a input field implementation technology that can be used to tag
 * input field elements. ROA {@code @ImplementationOfType} annotation uses these identifiers to select the
 * matching component implementation class at runtime.
 *
 * <ul>
 *   <li>{@link #OXD_INPUT_TYPE} — OrangeHRM "oxd" Vue component library
 * </ul>
 *
 * <p>The nested {@link Data} class provides string constants used in {@code @ImplementationOfType}
 * annotations to link implementation classes (e.g. {@code InputOxdImpl}) to their type.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum InputFieldTypes implements InputComponentType {

   OXD_INPUT_TYPE;

   public static final class Data {

      public static final String OXD_INPUT = "OXD_INPUT_TYPE";

      private Data() {
      }

   }

   @Override
   public Enum getType() {
      return this;
   }

}
