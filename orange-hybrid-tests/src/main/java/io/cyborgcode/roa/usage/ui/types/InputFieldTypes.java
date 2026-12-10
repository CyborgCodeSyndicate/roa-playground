package io.cyborgcode.roa.usage.ui.types;

import io.cyborgcode.roa.ui.components.input.InputComponentType;

/** ROA component type for OrangeHRM's OXD input controls. */
public enum InputFieldTypes implements InputComponentType {

    OXD_INPUT;

    @Override
    public Enum<?> getType() {
        return this;
    }

    public static final class Data {

        public static final String OXD_INPUT = "OXD_INPUT";

        private Data() {
        }
    }
}
