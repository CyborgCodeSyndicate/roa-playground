package io.cyborgcode.roa.usage.db.queries;

import io.cyborgcode.roa.usage.db.AppDbQuery;

public enum ExampleDbQueries implements AppDbQuery<ExampleDbQueries> {

    ;

    private final String query;

    ExampleDbQueries(String query) {
        this.query = query;
    }

    @Override
    public String query() {
        return query;
    }

    @Override
    public ExampleDbQueries enumImpl() {
        return this;
    }
}
