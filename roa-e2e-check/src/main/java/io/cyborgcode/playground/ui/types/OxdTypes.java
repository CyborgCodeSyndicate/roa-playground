package io.cyborgcode.playground.ui.types;

import io.cyborgcode.roa.ui.components.input.InputComponentType;
import io.cyborgcode.roa.ui.components.button.ButtonComponentType;
import io.cyborgcode.roa.ui.components.link.LinkComponentType;
import io.cyborgcode.roa.ui.components.alert.AlertComponentType;
import io.cyborgcode.roa.ui.components.checkbox.CheckboxComponentType;
import io.cyborgcode.roa.ui.components.radio.RadioComponentType;
import io.cyborgcode.roa.ui.components.select.SelectComponentType;
import io.cyborgcode.roa.ui.components.list.ItemListComponentType;
import io.cyborgcode.roa.ui.components.toggle.ToggleComponentType;
import io.cyborgcode.roa.ui.components.modal.ModalComponentType;
import io.cyborgcode.roa.ui.components.tab.TabComponentType;
import io.cyborgcode.roa.ui.components.loader.LoaderComponentType;
import io.cyborgcode.roa.ui.components.accordion.AccordionComponentType;
import io.cyborgcode.roa.ui.components.table.base.TableComponentType;

public final class OxdTypes {
    private OxdTypes() {
    }

    public static final class Data {
        private Data() {
        }

        public static final String INPUT = "OXD_INPUT";
        public static final String BUTTON = "OXD_BUTTON";
        public static final String LINK = "OXD_LINK";
        public static final String ALERT = "OXD_ALERT";
        public static final String CHECKBOX = "OXD_CHECKBOX";
        public static final String RADIO = "OXD_RADIO";
        public static final String SELECT = "OXD_SELECT";
        public static final String EMPLOYEE_SELECT = "OXD_EMPLOYEE_SELECT";
        public static final String LIST = "OXD_LIST";
        public static final String TOGGLE = "OXD_TOGGLE";
        public static final String MODAL = "OXD_MODAL";
        public static final String TAB = "OXD_TAB";
        public static final String LOADER = "OXD_LOADER";
        public static final String ACCORDION = "OXD_ACCORDION";
        public static final String TABLE = "OXD_TABLE";
    }

    public enum InputType implements InputComponentType {
        OXD_INPUT;

        @Override
        public Enum<?> getType() {
            return this;
        }
    }

    public enum ButtonType implements ButtonComponentType {
        OXD_BUTTON;

        @Override
        public Enum<?> getType() {
            return this;
        }
    }

    public enum LinkType implements LinkComponentType {
        OXD_LINK;

        @Override
        public Enum<?> getType() {
            return this;
        }
    }

    public enum AlertType implements AlertComponentType {
        OXD_ALERT;

        @Override
        public Enum<?> getType() {
            return this;
        }
    }

    public enum CheckboxType implements CheckboxComponentType {
        OXD_CHECKBOX;

        @Override
        public Enum<?> getType() {
            return this;
        }
    }

    public enum RadioType implements RadioComponentType {
        OXD_RADIO;

        @Override
        public Enum<?> getType() {
            return this;
        }
    }

    public enum SelectType implements SelectComponentType {
        OXD_SELECT,
        OXD_EMPLOYEE_SELECT;

        @Override
        public Enum<?> getType() {
            return this;
        }
    }

    public enum ItemListType implements ItemListComponentType {
        OXD_LIST;

        @Override
        public Enum<?> getType() {
            return this;
        }
    }

    public enum ToggleType implements ToggleComponentType {
        OXD_TOGGLE;

        @Override
        public Enum<?> getType() {
            return this;
        }
    }

    public enum ModalType implements ModalComponentType {
        OXD_MODAL;

        @Override
        public Enum<?> getType() {
            return this;
        }
    }

    public enum TabType implements TabComponentType {
        OXD_TAB;

        @Override
        public Enum<?> getType() {
            return this;
        }
    }

    public enum LoaderType implements LoaderComponentType {
        OXD_LOADER;

        @Override
        public Enum<?> getType() {
            return this;
        }
    }

    public enum TableType implements TableComponentType {
        OXD_TABLE;

        @Override
        public Enum<?> getType() {
            return this;
        }
    }

    public enum AccordionType implements AccordionComponentType {
        OXD_ACCORDION;

        @Override
        public Enum<?> getType() {
            return this;
        }
    }
}
