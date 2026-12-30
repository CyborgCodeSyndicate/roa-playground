package io.cyborgcode.roa.usage.common.data.creator;

import io.cyborgcode.roa.usage.ui.model.JobCategory;
import java.util.UUID;

/** Builds the test data that DataCreator registers. */
public final class DataCreatorFunctions {

    private DataCreatorFunctions() {
    }

    /** The name is unique per call and within the 50 characters the form accepts. */
    public static JobCategory newJobCategory() {
        return new JobCategory("Category " + UUID.randomUUID());
    }
}
