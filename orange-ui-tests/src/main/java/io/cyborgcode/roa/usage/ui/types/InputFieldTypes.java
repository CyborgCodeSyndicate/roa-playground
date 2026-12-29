package io.cyborgcode.roa.usage.ui.types;

import io.cyborgcode.roa.ui.components.input.InputComponentType;

public enum InputFieldTypes implements InputComponentType {
    OXD_INPUT_TYPE;

    public static final class Data {
        public static final String OXD_INPUT = "OXD_INPUT_TYPE";

        private Data() {
        }
    }

    @Override
    public Enum<?> getType() {
        return this;
    }
}
