package io.cyborgcode.roa.usage.common.preconditions;

import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_DB;
import static io.cyborgcode.roa.usage.db.queries.JobCategoryQueries.INSERT_JOB_CATEGORY;
import static io.cyborgcode.roa.usage.db.queries.JobCategoryQueries.NAME_PARAM;

import io.cyborgcode.roa.framework.quest.SuperQuest;
import io.cyborgcode.roa.usage.ui.model.JobCategory;

/** Prepares the state that Preconditions registers. */
public final class PreconditionFunctions {

    private PreconditionFunctions() {
    }

    public static void insertJobCategory(SuperQuest quest, Object[] journeyData) {
        JobCategory category = (JobCategory) journeyData[0];
        quest.use(RING_OF_DB).query(INSERT_JOB_CATEGORY.withParam(NAME_PARAM, category.name()));
    }
}
