package io.cyborgcode.roa.usage.common.data.cleaner;

import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_SKILLS;

import io.cyborgcode.roa.framework.parameters.DataRipper;
import io.cyborgcode.roa.framework.quest.SuperQuest;
import java.util.function.Consumer;

public enum DataCleaner implements DataRipper<DataCleaner> {

    OWNED_SKILLS(quest -> quest.use(RING_OF_SKILLS).cleanOwnedSkills());

    public static final class Data {

        public static final String OWNED_SKILLS = "OWNED_SKILLS";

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
