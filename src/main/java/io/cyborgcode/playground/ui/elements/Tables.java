package io.cyborgcode.playground.ui.elements;

import io.cyborgcode.playground.ui.model.SkillRow;
import io.cyborgcode.roa.ui.components.table.base.TableField;
import io.cyborgcode.roa.ui.service.tables.TableElement;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.function.Consumer;

public enum Tables implements TableElement<Tables> {
    SKILLS;

    public static final String SKILL_ROWS = ".oxd-table-body .oxd-table-card > .oxd-table-row--with-border";
    public static final TableField<SkillRow> SKILL_NAME = TableField.of(SkillRow::setName);
    public static final TableField<SkillRow> SKILL_DESCRIPTION = TableField.of(SkillRow::setDescription);
    public static final TableField<SkillRow> SKILL_EDIT = TableField.of(SkillRow::setEdit);
    public static final TableField<SkillRow> SKILL_DELETE = TableField.of(SkillRow::setDelete);

    @Override
    public Consumer<SmartWebDriver> before() {
        return driver -> driver.getWait().until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(SKILL_ROWS)));
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> Class<T> rowsRepresentationClass() {
        return (Class<T>) SkillRow.class;
    }

    @Override
    public Tables enumImpl() {
        return this;
    }
}
