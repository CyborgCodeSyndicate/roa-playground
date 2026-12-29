package io.cyborgcode.roa.usage.db.queries;

import io.cyborgcode.roa.db.query.DbQuery;

/** Statements on the job categories OrangeHRM stores. */
public enum JobCategoryQueries implements DbQuery<JobCategoryQueries> {
    INSERT_JOB_CATEGORY("INSERT INTO ohrm_job_category (name) VALUES ('{name}')"),
    DELETE_JOB_CATEGORY("DELETE FROM ohrm_job_category WHERE name = '{name}'"),
    JOB_CATEGORIES_BY_NAME("SELECT id FROM ohrm_job_category WHERE name = '{name}'"),
    JOB_CATEGORIES_WITHOUT_NAME("SELECT id FROM ohrm_job_category WHERE name IS NULL OR TRIM(name) = ''");

    public static final String NAME_PARAM = "name";

    private final String query;

    JobCategoryQueries(String query) {
        this.query = query;
    }

    @Override
    public String query() {
        return query;
    }

    @Override
    public JobCategoryQueries enumImpl() {
        return this;
    }
}
