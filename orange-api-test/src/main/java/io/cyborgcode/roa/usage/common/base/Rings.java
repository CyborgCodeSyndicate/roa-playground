package io.cyborgcode.roa.usage.common.base;


import io.cyborgcode.roa.api.service.fluent.RestServiceFluent;
import io.cyborgcode.roa.db.service.fluent.DatabaseServiceFluent;
import io.cyborgcode.roa.usage.common.service.LeavePersistenceService;
import io.cyborgcode.roa.usage.common.service.LeaveService;
import lombok.experimental.UtilityClass;

/** Exposes the API, database and domain rings available to the test suite. */
@UtilityClass
public class Rings {

    public static final Class<RestServiceFluent> RING_OF_API = RestServiceFluent.class;
    public static final Class<DatabaseServiceFluent> RING_OF_DB = DatabaseServiceFluent.class;
    public static final Class<LeaveService> RING_OF_LEAVE = LeaveService.class;
    public static final Class<LeavePersistenceService> RING_OF_LEAVE_PERSISTENCE = LeavePersistenceService.class;
}
