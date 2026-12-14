package io.cyborgcode.roa.usage.common.data.creator;

import io.cyborgcode.roa.framework.parameters.DataForge;
import io.cyborgcode.roa.framework.parameters.Late;

/** Creates identifiers and inputs for independent OrangeHRM fixtures. */
public enum DataCreator implements DataForge<DataCreator> {

    FIVE_DAY_LEAVE_FIXTURE(DataCreatorFunctions::fiveDayLeaveFixture),
    ONE_DAY_LEAVE_FIXTURE(DataCreatorFunctions::oneDayLeaveFixture);

    /** Provides fixture creators for ROA annotations. */
    public static final class Data {
        public static final String FIVE_DAY_LEAVE_FIXTURE = "FIVE_DAY_LEAVE_FIXTURE";
        public static final String ONE_DAY_LEAVE_FIXTURE = "ONE_DAY_LEAVE_FIXTURE";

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
