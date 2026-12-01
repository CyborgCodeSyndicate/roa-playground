package io.cyborgcode.playground.data.creator;

import io.cyborgcode.playground.api.AppEndpoints;
import io.cyborgcode.playground.api.ResponsePaths;
import io.cyborgcode.playground.api.dto.SkillDraft;
import io.cyborgcode.playground.api.dto.EmployeePair;
import io.cyborgcode.playground.data.test_data.SkillData;
import io.cyborgcode.playground.ui.interceptor.OrangeRequests;
import io.cyborgcode.roa.api.storage.DataExtractorsApi;
import io.cyborgcode.roa.framework.parameters.DataForge;
import io.cyborgcode.roa.framework.parameters.Late;
import io.cyborgcode.roa.framework.quest.QuestHolder;
import io.cyborgcode.roa.ui.storage.DataExtractorsUi;

import java.util.UUID;

public enum DataCreator implements DataForge<DataCreator> {
    SKILL(DataCreator::newSkill),
    SECOND_SKILL(DataCreator::newSkill),
    LATE_SKILL_DESCRIPTION(DataCreator::lateDescription),
    INTERCEPTED_TOTAL(DataCreator::interceptedTotal),
    EMPLOYEES(EmployeePair::unique);

    public static final class Data {
        public static final String SKILL = "SKILL";
        public static final String SECOND_SKILL = "SECOND_SKILL";
        public static final String LATE_SKILL_DESCRIPTION = "LATE_SKILL_DESCRIPTION";
        public static final String INTERCEPTED_TOTAL = "INTERCEPTED_TOTAL";
        public static final String EMPLOYEES = "EMPLOYEES";

        private Data() {
        }
    }

    private final Late<Object> factory;

    DataCreator(Late<Object> factory) {
        this.factory = factory;
    }

    public static SkillDraft newSkill() {
        return new SkillDraft("ROA-" + UUID.randomUUID(), SkillData.config().description());
    }

    private static String lateDescription() {
        String previous = QuestHolder.get().getStorage().get(
                DataExtractorsApi.responseBodyExtraction(AppEndpoints.GET_SKILL, ResponsePaths.NAME.path()),
                String.class);
        return SkillData.config().updatedDescription() + " " + previous;
    }

    private static Integer interceptedTotal() {
        return QuestHolder.get().getStorage().get(DataExtractorsUi.responseBodyExtraction(
                OrangeRequests.SKILLS.urlPrefix(), OrangeRequests.TOTAL_PATH), Integer.class);
    }

    @Override
    public Late<Object> dataCreator() {
        return factory;
    }

    @Override
    public DataCreator enumImpl() {
        return this;
    }
}
