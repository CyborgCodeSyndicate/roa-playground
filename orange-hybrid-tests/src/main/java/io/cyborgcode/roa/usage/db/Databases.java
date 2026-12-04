package io.cyborgcode.roa.usage.db;

import io.cyborgcode.roa.db.config.DbType;
import java.sql.Driver;
import java.sql.SQLException;

public enum Databases implements DbType<Databases> {

    ;

    private final Driver driver;
    private final String protocol;

    Databases(Driver driver, String protocol) {
        this.driver = driver;
        this.protocol = protocol;
    }

    @Override
    public Driver driver() {
        if (this.driver == null) {
            throw new IllegalStateException("Driver not initialized for " + this.name());
        }
        return driver;
    }

    @Override
    public String protocol() {
        return protocol;
    }

    @Override
    public Databases enumImpl() {
        return this;
    }
}
