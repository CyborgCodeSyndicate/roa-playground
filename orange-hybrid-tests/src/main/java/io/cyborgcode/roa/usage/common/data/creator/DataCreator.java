package io.cyborgcode.roa.usage.common.data.creator;

import io.cyborgcode.roa.framework.parameters.DataForge;
import io.cyborgcode.roa.framework.parameters.Late;
import io.cyborgcode.roa.usage.common.data.test_data.DataProperties;
import io.cyborgcode.roa.usage.ui.model.SkillDraft;
import org.aeonbits.owner.ConfigCache;
import java.util.UUID;

public enum DataCreator implements DataForge<DataCreator> {

    SKILL(() -> SkillDraft.builder()
            .name("ROA-" + UUID.randomUUID())
            .description(ConfigCache.getOrCreate(DataProperties.class).skillDescription())
            .build());

    public static final class Data {

        public static final String SKILL = "SKILL";

        private Data() {
        }
    }

    private final Late<Object> createDataFunction;

    DataCreator(final Late<Object> createDataFunction) {
        this.createDataFunction = createDataFunction;
    }

    @Override
    public Late<Object> dataCreator() {
        return createDataFunction;
    }

    @Override
    public DataCreator enumImpl() {
        return this;
    }
}
