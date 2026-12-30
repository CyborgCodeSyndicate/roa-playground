package io.cyborgcode.roa.usage.db.queries;

import io.cyborgcode.roa.db.query.DbQuery;

public enum ExampleDbQueries implements DbQuery<ExampleDbQueries> {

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
