<!-- BEGIN AI CONFIG: roa/data-cleaner -->
<!-- Managed by the AI CONFIG setup skill. Edits inside this block are overwritten. -->

# Cleaners

```java
public enum DataCleaner implements DataRipper<DataCleaner> {
   DELETE_CREATED_ORDERS(DataCleanerFunctions::deleteCreatedOrders);

   public static final class Data {
      public static final String DELETE_CREATED_ORDERS = "DELETE_CREATED_ORDERS";
      private Data() {}
   }

   private final Consumer<SuperQuest> cleanUpFunction;
   DataCleaner(Consumer<SuperQuest> cleanUpFunction) { this.cleanUpFunction = cleanUpFunction; }

   @Override public Consumer<SuperQuest> eliminate() { return cleanUpFunction; }
   @Override public DataCleaner enumImpl() { return this; }
}
```

- A cleaner removes exactly what the test or its journeys created, found by
  the keys they stored (`PRE_ARGUMENTS`, the create call's response); never a
  fixed id, never data it did not create.
- It runs after the test, also when the test failed halfway: it tolerates
  what is missing and can run twice.
- Its checks are hard assertions: soft ones are never raised after the test's
  `.complete()`.
- Each constant has a `Data` string twin for `@Ripper(targets = {...})`.

<!-- END AI CONFIG: roa/data-cleaner -->
