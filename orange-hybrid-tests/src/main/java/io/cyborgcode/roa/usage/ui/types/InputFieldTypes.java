package io.cyborgcode.roa.usage.ui.types;

import io.cyborgcode.roa.ui.components.input.InputComponentType;

public enum InputFieldTypes implements InputComponentType {

    ;

    @Override
    public Enum<?> getType() {
        return this;
    }
}
