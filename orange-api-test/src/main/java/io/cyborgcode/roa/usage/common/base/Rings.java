package io.cyborgcode.roa.usage.common.base;


import io.cyborgcode.roa.api.service.fluent.RestServiceFluent;
import io.cyborgcode.roa.db.service.fluent.DatabaseServiceFluent;
import lombok.experimental.UtilityClass;

@UtilityClass
public class Rings {

    public static final Class<RestServiceFluent> RING_OF_API = RestServiceFluent.class;
    public static final Class<DatabaseServiceFluent> RING_OF_DB = DatabaseServiceFluent.class;
}
