<!-- BEGIN AI CONFIG: roa/test-data -->
<!-- Managed by the AI CONFIG setup skill. Edits inside this block are overwritten. -->

# Test data

```java
@Config.LoadPolicy(Config.LoadType.MERGE)
@Config.Sources({"system:properties", "classpath:${test.data.file}.properties"})
public interface DataProperties extends PropertyConfig {
   @Key("seller.email") String sellerEmail();
}

public final class Data {
   private Data() {}
   public static DataProperties testData() { return ConfigCache.getOrCreate(DataProperties.class); }
}
```

- One `@Key` method per entry of `test_data-<env>.properties`; add the entry
  to every environment's file in the same change.
- Code reads test data only through `Data.testData()`.
- System properties come first in the merge, so CI passes real accounts and
  keys as `-D` values; committed files hold only test-environment values that
  are not secrets.
- A `StaticDataProvider` here preloads values for `@StaticTestData`; keep it
  for constants many tests share.

<!-- END AI CONFIG: roa/test-data -->
