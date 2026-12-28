package io.cyborgcode.roa.usage.ui.types;

import io.cyborgcode.roa.ui.components.select.SelectComponentType;

public enum SelectFieldTypes implements SelectComponentType {

    ;

    @Override
    public Enum<?> getType() {
        return this;
    }
}
