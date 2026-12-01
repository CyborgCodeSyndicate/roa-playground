package io.cyborgcode.playground.preconditions;

import io.cyborgcode.playground.api.dto.SkillDraft;
import io.cyborgcode.playground.data.creator.DataCreator;
import io.cyborgcode.roa.framework.parameters.PreQuestJourney;
import io.cyborgcode.roa.framework.quest.SuperQuest;

import java.util.function.BiConsumer;

import static io.cyborgcode.playground.base.Rings.RING_OF_SKILLS;

public enum Preconditions implements PreQuestJourney<Preconditions> {
    CREATE_SKILL((quest, data) -> quest.use(RING_OF_SKILLS).create((SkillDraft) data[0])),
    CREATE_UNNAMED_FIXTURE((quest, data) -> quest.use(RING_OF_SKILLS).create(DataCreator.newSkill()));

    public static final class Data {
        public static final String CREATE_SKILL = "CREATE_SKILL";
        public static final String CREATE_UNNAMED_FIXTURE = "CREATE_UNNAMED_FIXTURE";

        private Data() {
        }
    }

    private final BiConsumer<SuperQuest, Object[]> action;

    Preconditions(BiConsumer<SuperQuest, Object[]> action) {
        this.action = action;
    }

    @Override
    public BiConsumer<SuperQuest, Object[]> journey() {
        return action;
    }

    @Override
    public Preconditions enumImpl() {
        return this;
    }
}
