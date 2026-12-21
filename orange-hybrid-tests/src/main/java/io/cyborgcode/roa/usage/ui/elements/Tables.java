package io.cyborgcode.roa.usage.ui.elements;

import io.cyborgcode.roa.ui.components.table.base.TableComponentType;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.ui.service.tables.DefaultTableTypes;
import io.cyborgcode.roa.ui.service.tables.TableElement;
import io.cyborgcode.roa.usage.ui.functions.SharedUi;
import io.cyborgcode.roa.usage.ui.model.tables.JobTitleEntry;

import java.util.function.Consumer;

/**
 * Registry of table UI elements for the OrangeHRM application.
 *
 * <p>Each enum constant defines a specific table by its row projection class (see
 * {@link #rowsRepresentationClass()}), a {@link TableComponentType} and before/after
 * synchronization hooks. Tables use ROA's own table support, {@link DefaultTableTypes#DEFAULT}.
 *
 * <p>Every table waits for OrangeHRM's table loader to disappear before it is read, so the rows of
 * the last completed load are returned.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum Tables implements TableElement<Tables> {

   JOB_TITLES(JobTitleEntry.class);

   public static final class Data {

      public static final String JOB_TITLES = "JOB_TITLES";

      private Data() {
      }

   }

   private final Class<?> rowRepresentationClass;
   private final TableComponentType tableType;
   private final Consumer<SmartWebDriver> before;
   private final Consumer<SmartWebDriver> after;

   <T> Tables(final Class<T> rowRepresentationClass) {
      this(rowRepresentationClass, DefaultTableTypes.DEFAULT, SharedUi.WAIT_FOR_TABLE_LOADED, smartWebDriver -> {
      });
   }

   <T> Tables(final Class<T> rowRepresentationClass, TableComponentType tableType,
              Consumer<SmartWebDriver> before, Consumer<SmartWebDriver> after) {
      this.rowRepresentationClass = rowRepresentationClass;
      this.tableType = tableType;
      this.before = before;
      this.after = after;
   }

   @Override
   public <T extends TableComponentType> T tableType() {
      if (tableType != null) {
         return (T) tableType;
      }
      return TableElement.super.tableType();
   }

   @Override
   public <T> Class<T> rowsRepresentationClass() {
      return (Class<T>) rowRepresentationClass;
   }

   @Override
   public Tables enumImpl() {
      return this;
   }

   @Override
   public Consumer<SmartWebDriver> before() {
      return before;
   }

   @Override
   public Consumer<SmartWebDriver> after() {
      return after;
   }

}
