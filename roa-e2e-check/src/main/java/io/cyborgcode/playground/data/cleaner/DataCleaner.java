package io.cyborgcode.playground.data.cleaner;

import io.cyborgcode.playground.data.creator.EmployeeFixture;
import io.cyborgcode.roa.framework.parameters.DataRipper;
import io.cyborgcode.roa.framework.quest.SuperQuest;

import java.util.function.Consumer;

import static io.cyborgcode.playground.base.Rings.RING_OF_SKILLS;

public enum DataCleaner implements DataRipper<DataCleaner> {
    OWNED_SKILLS(quest -> quest.use(RING_OF_SKILLS).cleanOwnedSkills()),
    OWNED_DB_SKILL(quest -> quest.use(RING_OF_SKILLS).cleanOwnedDbSkills()),
    OWNED_EMPLOYEES(EmployeeFixture::clean);

    public static final class Data {
        public static final String OWNED_SKILLS = "OWNED_SKILLS";
        public static final String OWNED_DB_SKILL = "OWNED_DB_SKILL";
        public static final String OWNED_EMPLOYEES = "OWNED_EMPLOYEES";

        private Data() {
        }
    }

    private final Consumer<SuperQuest> action;

    DataCleaner(Consumer<SuperQuest> action) {
        this.action = action;
    }

    @Override
    public Consumer<SuperQuest> eliminate() {
        return action;
    }

    @Override
    public DataCleaner enumImpl() {
        return this;
    }
}
