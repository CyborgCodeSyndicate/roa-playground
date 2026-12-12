package io.cyborgcode.playground.ui.types;

import io.cyborgcode.roa.ui.components.modal.ModalComponentType;

/**
 * Registry of modal (dialog) component type identifiers for the OrangeHRM test framework.
 *
 * <p>Each enum constant represents a modal (dialog) implementation technology that can be used to tag
 * modal (dialog) elements. ROA {@code @ImplementationOfType} annotation uses these identifiers to select the
 * matching component implementation class at runtime.
 *
 * <ul>
 *   <li>{@link #OXD_MODAL_TYPE} — OrangeHRM "oxd" Vue component library
 * </ul>
 *
 * <p>The nested {@link Data} class provides string constants used in {@code @ImplementationOfType}
 * annotations to link implementation classes (e.g. {@code ModalOxdImpl}) to their type.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum ModalFieldTypes implements ModalComponentType {

   OXD_MODAL_TYPE;

   public static final class Data {

      public static final String OXD_MODAL = "OXD_MODAL_TYPE";

      private Data() {
      }

   }

   @Override
   public Enum getType() {
      return this;
   }

}
