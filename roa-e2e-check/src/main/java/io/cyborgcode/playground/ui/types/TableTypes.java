package io.cyborgcode.playground.ui.types;

import io.cyborgcode.roa.ui.components.table.base.TableComponentType;

/**
 * Registry of table component type identifiers for the OrangeHRM test framework.
 *
 * <ul>
 *   <li>{@link #OXD_TABLE_TYPE} — OrangeHRM "oxd" div-based list tables
 * </ul>
 *
 * <p>The nested {@link Data} class provides the string constant used in {@code @ImplementationOfType}
 * to link {@code TableOxdImpl} to this type.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum TableTypes implements TableComponentType {

   OXD_TABLE_TYPE;

   public static final class Data {

      public static final String OXD_TABLE = "OXD_TABLE_TYPE";

      private Data() {
      }

   }

   @Override
   public Enum getType() {
      return this;
   }

}
