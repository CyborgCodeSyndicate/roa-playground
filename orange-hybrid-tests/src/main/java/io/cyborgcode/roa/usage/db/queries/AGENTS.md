<!-- BEGIN AI CONFIG: roa/db-queries -->
<!-- Managed by the AI CONFIG setup skill. Edits inside this block are overwritten. -->

# Queries

```java
public enum AppQueries implements DbQuery<AppQueries> {
   ORDER_BY_ID("SELECT id, customer_name, product FROM orders WHERE id = {id}"),
   DELETE_ORDER("DELETE FROM orders WHERE id = {id}");

   private final String query;
   AppQueries(String query) { this.query = query; }

   @Override public String query() { return query; }
   @Override public AppQueries enumImpl() { return this; }
}
```

- Name a read for what it returns (`ORDER_BY_ID`), a write for what it does
  (`DELETE_ORDER`, `INSERT_SELLER`); never one prefix for both.
- List the columns a test reads; no `SELECT *`. Bound every read that can
  return many rows.
- Values are `{name}` placeholders filled with `withParam`, which substitutes
  text and escapes nothing: quote strings in the template (`'{customer}'`) and
  pass only values the test controls.
- Keep setup statements (DDL, seed data) in their own enum, used only by the
  hook flows.

<!-- END AI CONFIG: roa/db-queries -->

## This project

- Query enums implement `AppDbQuery<...>` (in `db/`), never ROA's `DbQuery` directly. `AppDbQuery` overrides `config()` so every query connects with the DB login from test data (`db.username` / `db.password`); a query on `DbQuery` would connect without a login.
