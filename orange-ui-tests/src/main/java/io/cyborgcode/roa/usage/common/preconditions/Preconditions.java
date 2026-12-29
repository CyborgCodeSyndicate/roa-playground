package io.cyborgcode.roa.usage.common.preconditions;

import io.cyborgcode.roa.framework.parameters.PreQuestJourney;
import io.cyborgcode.roa.framework.quest.SuperQuest;
import java.util.function.BiConsumer;

public enum Preconditions implements PreQuestJourney<Preconditions> {

    JOB_CATEGORY_EXISTS(PreconditionFunctions::insertJobCategory);

    public static final class Data {
        public static final String JOB_CATEGORY_EXISTS = "JOB_CATEGORY_EXISTS";

        private Data() {
        }
    }

    private final BiConsumer<SuperQuest, Object[]> function;

    Preconditions(BiConsumer<SuperQuest, Object[]> function) {
        this.function = function;
    }

    @Override
    public BiConsumer<SuperQuest, Object[]> journey() {
        return function;
    }

    @Override
    public Preconditions enumImpl() {
        return this;
    }
}
