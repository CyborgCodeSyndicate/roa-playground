package io.cyborgcode.roa.usage.ui.elements;

import io.cyborgcode.roa.ui.components.table.base.TableField;
import io.cyborgcode.roa.usage.ui.functions.SharedUiFunctions;
import io.cyborgcode.roa.usage.ui.model.tables.JobCategoryRow;
import io.cyborgcode.roa.ui.components.table.base.TableComponentType;
import io.cyborgcode.roa.ui.service.tables.TableElement;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import java.util.function.Consumer;

public enum Tables implements TableElement<Tables> {

    JOB_CATEGORIES(JobCategoryRow.class, null, SharedUiFunctions::waitForLoadingToFinish, driver -> {});

    public static final TableField<JobCategoryRow> JOB_CATEGORY_NAME = TableField.of(JobCategoryRow::setName);
    public static final TableField<JobCategoryRow> JOB_CATEGORY_DELETE = TableField.of(JobCategoryRow::setDelete);

    private final Class<?> rowRepresentationClass;
    private final TableComponentType tableType;
    private final Consumer<SmartWebDriver> before;
    private final Consumer<SmartWebDriver> after;

    <T> Tables(final Class<T> rowRepresentationClass) {
        this(rowRepresentationClass, null, driver -> {}, driver -> {});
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
        return tableType != null ? (T) tableType : TableElement.super.tableType();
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
