package io.cyborgcode.playground.db;

import io.cyborgcode.playground.data.test_data.Environment;
import io.cyborgcode.roa.db.config.DatabaseConfiguration;
import io.cyborgcode.roa.db.query.DbQuery;

import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

public enum SkillQueries implements DbQuery<SkillQueries> {
    FIND("SELECT id, name, description FROM ohrm_skill WHERE name = UNHEX('{name}')"),
    ADD("INSERT INTO ohrm_skill (name, description) VALUES (UNHEX('{name}'), UNHEX('{description}'))"),
    UPDATE("UPDATE ohrm_skill SET description = UNHEX('{description}') WHERE name = UNHEX('{name}')"),
    REMOVE("DELETE FROM ohrm_skill WHERE name = UNHEX('{name}')"),
    COUNTRY_COUNT("SELECT COUNT(*) AS country_count FROM hs_hr_country");

    public static final String NAME_PATH = "$[0].name";
    public static final String ID_PATH = "$[0].id";
    public static final String DESCRIPTION_PATH = "$[0].description";
    public static final String UPDATED_ROWS_PATH = "$[0].updatedRows";

    private final String sql;

    SkillQueries(String sql) {
        this.sql = sql;
    }

    @Override
    public String query() {
        return sql;
    }

    @Override
    public SkillQueries enumImpl() {
        return this;
    }

    @Override
    public DatabaseConfiguration config() {
        DatabaseConfiguration database = DbQuery.super.config();
        database.setDbUser(Environment.required("ORANGEHRM_DB_USER"));
        database.setDbPassword(Environment.required("ORANGEHRM_DB_PASSWORD"));
        return database;
    }

    // ROA replaces SQL placeholders as text. Hex encodes UTF-8 values before interpolation.
    public DbQuery<SkillQueries> named(String name) {
        return withParam("name", hex(name));
    }

    public DbQuery<SkillQueries> namedWithDescription(String name, String description) {
        return named(name).withParam("description", hex(description));
    }

    private static String hex(String value) {
        return HexFormat.of().formatHex(value.getBytes(StandardCharsets.UTF_8));
    }
}
