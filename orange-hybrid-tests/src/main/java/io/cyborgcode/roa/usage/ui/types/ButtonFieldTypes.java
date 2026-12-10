package io.cyborgcode.roa.usage.ui.types;

import io.cyborgcode.roa.ui.components.button.ButtonComponentType;

/** ROA component type for OrangeHRM's OXD button controls. */
public enum ButtonFieldTypes implements ButtonComponentType {

    OXD_BUTTON;

    @Override
    public Enum<?> getType() {
        return this;
    }

    public static final class Data {

        public static final String OXD_BUTTON = "OXD_BUTTON";

        private Data() {
        }
    }
}
