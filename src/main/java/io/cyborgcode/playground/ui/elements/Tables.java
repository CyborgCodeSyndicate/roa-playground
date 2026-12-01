package io.cyborgcode.playground.ui.elements;

import io.cyborgcode.playground.ui.model.SkillRow;
import io.cyborgcode.roa.ui.components.table.base.TableField;
import io.cyborgcode.roa.ui.service.tables.TableElement;

public enum Tables implements TableElement<Tables> {
    SKILLS;

    public static final TableField<SkillRow> SKILL_NAME = TableField.of(SkillRow::setName);
    public static final TableField<SkillRow> SKILL_DESCRIPTION = TableField.of(SkillRow::setDescription);
    public static final TableField<SkillRow> SKILL_EDIT = TableField.of(SkillRow::setEdit);
    public static final TableField<SkillRow> SKILL_DELETE = TableField.of(SkillRow::setDelete);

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
