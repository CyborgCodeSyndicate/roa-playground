<!-- BEGIN AI CONFIG: roa/db -->
<!-- Managed by the AI CONFIG setup skill. Edits inside this block are overwritten. -->

# Database layer

What lives here: exactly one enum implementing `DbType` (the database
`db.default.type` names), the query enums (`queries/`), `DbHookFlow` enums for
`@DbHook` (`hooks/`) and the JSON path registry for result columns.

```java
public enum Databases implements DbType<Databases> {
   POSTGRES(new org.postgresql.Driver(), "jdbc:postgresql");

   private final Driver driver;
   private final String protocol;

   Databases(Driver driver, String protocol) { this.driver = driver; this.protocol = protocol; }

   @Override public Driver driver() { return driver; }
   @Override public String protocol() { return protocol; }
   @Override public Databases enumImpl() { return this; }
}
```

- One `DbType` enum per project; a second database is reached by overriding
  `config()` on its query constants.
- The JDBC driver is a Maven dependency of the project; the archetype does
  not add it.
- A hook flow creates schema or seed data only in a database the tests own,
  and can run twice without failing.
- Result paths follow how this database reports column names (H2 and Oracle
  upper case, PostgreSQL lower case).

<!-- END AI CONFIG: roa/db -->
