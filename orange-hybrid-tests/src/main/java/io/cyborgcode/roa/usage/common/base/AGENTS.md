<!-- BEGIN AI CONFIG: roa/base -->
<!-- Managed by the AI CONFIG setup skill. Edits inside this block are overwritten. -->

# Rings

```java
@UtilityClass
public class Rings {
   public static final Class<AppUiService> RING_OF_UI = AppUiService.class;
   public static final Class<RestServiceFluent> RING_OF_API = RestServiceFluent.class;
   public static final Class<DatabaseServiceFluent> RING_OF_DB = DatabaseServiceFluent.class;
   public static final Class<CustomService> RING_OF_CUSTOM = CustomService.class;
}
```

- One constant per ring the tests use: the framework's rings
  (`RestServiceFluent`, `DatabaseServiceFluent`), the project's UI service
  (`AppUiService`), and each custom ring.
- A new custom ring is registered here in the same change that adds it;
  name it `RING_OF_<PURPOSE>`.
- Only the rings of the technologies the project tests; nothing else lives in
  this class.

<!-- END AI CONFIG: roa/base -->
