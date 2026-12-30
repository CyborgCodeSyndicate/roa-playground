<!-- BEGIN AI CONFIG: roa/data-creator -->
<!-- Managed by the AI CONFIG setup skill. Edits inside this block are overwritten. -->

# Data creators

```java
public enum DataCreator implements DataForge<DataCreator> {
   NEW_ORDER(DataCreatorFunctions::newOrder);

   public static final class Data {
      public static final String NEW_ORDER = "NEW_ORDER";
      private Data() {}
   }

   private final Late<Object> createDataFunction;
   DataCreator(Late<Object> createDataFunction) { this.createDataFunction = createDataFunction; }

   @Override public Late<Object> dataCreator() { return createDataFunction; }
   @Override public DataCreator enumImpl() { return this; }
}

// DataCreatorFunctions
public static Order newOrder() {
   return Order.builder()
         .customerName(Data.testData().customerName() + " " + UUID.randomUUID().toString().substring(0, 8))
         .product(Data.testData().product())
         .build();
}
```

- Each constant has a `Data` string twin; tests use
  `@Craft(model = DataCreator.Data.NEW_ORDER) Order order`, or `Late<Order>`
  when the data depends on something the test does first.
- A factory is a static method in `DataCreatorFunctions`, small and
  deterministic, with values from `Data.testData()`; data that is stored gets
  a unique part per run.
- A factory that reads earlier results uses `QuestHolder.get().getStorage()`
  and fails with a clear message when the value is missing; never swallow the
  exception.

<!-- END AI CONFIG: roa/data-creator -->
