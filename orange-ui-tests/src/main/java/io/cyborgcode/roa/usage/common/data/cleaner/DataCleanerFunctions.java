package io.cyborgcode.roa.usage.common.data.cleaner;

import static io.cyborgcode.roa.db.validator.DbAssertionTarget.NUMBER_ROWS;
import static io.cyborgcode.roa.framework.storage.StorageKeysTest.ARGUMENTS;
import static io.cyborgcode.roa.framework.storage.StorageKeysTest.PRE_ARGUMENTS;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_DB;
import static io.cyborgcode.roa.usage.common.data.creator.DataCreator.NEW_JOB_CATEGORY;
import static io.cyborgcode.roa.usage.db.queries.JobCategoryQueries.DELETE_JOB_CATEGORY;
import static io.cyborgcode.roa.usage.db.queries.JobCategoryQueries.JOB_CATEGORIES_BY_NAME;
import static io.cyborgcode.roa.usage.db.queries.JobCategoryQueries.NAME_PARAM;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;

import io.cyborgcode.roa.framework.quest.SuperQuest;
import io.cyborgcode.roa.usage.ui.model.JobCategory;
import io.cyborgcode.roa.validator.core.Assertion;
import java.util.stream.Stream;

/** Removes the data that DataCleaner registers. */
public final class DataCleanerFunctions {

    private DataCleanerFunctions() {
    }

    /** Deletes the categories the test or its journey was given, whether they were stored or not. */
    public static void deleteOwnJobCategories(SuperQuest quest) {
        Stream.of(ARGUMENTS, PRE_ARGUMENTS)
                .flatMap(origin -> quest.getStorage().sub(origin)
                        .getAllByClass(NEW_JOB_CATEGORY, JobCategory.class).stream())
                .forEach(category -> deleteJobCategory(quest, category));
    }

    private static void deleteJobCategory(SuperQuest quest, JobCategory category) {
        quest.use(RING_OF_DB)
                .query(DELETE_JOB_CATEGORY.withParam(NAME_PARAM, category.name()))
                .queryAndValidate(JOB_CATEGORIES_BY_NAME.withParam(NAME_PARAM, category.name()),
                        Assertion.builder().target(NUMBER_ROWS).key("numRows").type(IS).expected(0).build());
    }
}
