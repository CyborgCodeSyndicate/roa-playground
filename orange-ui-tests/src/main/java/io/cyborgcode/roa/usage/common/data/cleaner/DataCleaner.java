package io.cyborgcode.roa.usage.common.data.cleaner;

import io.cyborgcode.roa.framework.parameters.DataRipper;
import io.cyborgcode.roa.framework.quest.SuperQuest;
import java.util.function.Consumer;

public enum DataCleaner implements DataRipper<DataCleaner> {

    DELETE_OWN_JOB_CATEGORIES(DataCleanerFunctions::deleteOwnJobCategories);

    public static final class Data {
        public static final String DELETE_OWN_JOB_CATEGORIES = "DELETE_OWN_JOB_CATEGORIES";

        private Data() {
        }
    }

    private final Consumer<SuperQuest> cleanUpFunction;

    DataCleaner(Consumer<SuperQuest> cleanUpFunction) {
        this.cleanUpFunction = cleanUpFunction;
    }

    @Override
    public Consumer<SuperQuest> eliminate() {
        return cleanUpFunction;
    }

    @Override
    public DataCleaner enumImpl() {
        return this;
    }
}
