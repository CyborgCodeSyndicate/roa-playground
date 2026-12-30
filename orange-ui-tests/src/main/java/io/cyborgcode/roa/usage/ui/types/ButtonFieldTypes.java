package io.cyborgcode.roa.usage.ui.types;

import io.cyborgcode.roa.ui.components.button.ButtonComponentType;

public enum ButtonFieldTypes implements ButtonComponentType {
    OXD_BUTTON_TYPE;

    public static final class Data {
        public static final String OXD_BUTTON = "OXD_BUTTON_TYPE";

        private Data() {
        }
    }

    @Override
    public Enum<?> getType() {
        return this;
    }
}
