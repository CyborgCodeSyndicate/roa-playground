package io.cyborgcode.roa.usage.db;

import io.cyborgcode.roa.db.config.DatabaseConfiguration;
import io.cyborgcode.roa.db.config.DbConfig;
import io.cyborgcode.roa.db.config.DbConfigHolder;
import io.cyborgcode.roa.db.query.DbQuery;

import static io.cyborgcode.roa.usage.common.data.test_data.Data.testData;

/**
 * The project's query contract: every query enum implements this instead of ROA's {@link DbQuery}, so each query
 * connects with the DB login from test data, while the type, host, port and name come from config-&lt;env&gt;.properties.
 */
public interface AppDbQuery<T extends Enum<T>> extends DbQuery<T> {

    @Override
    default DatabaseConfiguration config() {
        DbConfig db = DbConfigHolder.getDbConfig();
        return DatabaseConfiguration.builder()
                .dbType(db.type())
                .host(db.host())
                .port(db.port())
                .database(db.name())
                .dbUser(testData().dbUsername())
                .dbPassword(testData().dbPassword())
                .build();
    }
}
