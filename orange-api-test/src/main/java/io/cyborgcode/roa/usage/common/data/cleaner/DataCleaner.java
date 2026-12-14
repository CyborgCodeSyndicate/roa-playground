package io.cyborgcode.roa.usage.common.data.cleaner;

import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_LEAVE;

import io.cyborgcode.roa.framework.parameters.DataRipper;
import io.cyborgcode.roa.framework.quest.SuperQuest;
import java.util.function.Consumer;

/** Registers application cleanup for resources owned by a test invocation. */
public enum DataCleaner implements DataRipper<DataCleaner> {

    REMOVE_LEAVE_FIXTURES(quest -> quest.use(RING_OF_LEAVE).removeOwnedFixtures());

    /** Provides cleanup names for Ripper annotations. */
    public static final class Data {
        public static final String REMOVE_LEAVE_FIXTURES = "REMOVE_LEAVE_FIXTURES";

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
