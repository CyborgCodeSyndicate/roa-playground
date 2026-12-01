package io.cyborgcode.playground.db;

import io.cyborgcode.roa.db.config.DbType;
import java.sql.Driver;

public enum Databases implements DbType<Databases> {
    MARIADB;

    @Override
    public Driver driver() {
        return new org.mariadb.jdbc.Driver();
    }

    @Override
    public String protocol() {
        return "jdbc:mariadb";
    }

    @Override
    public Databases enumImpl() {
        return this;
    }
}
