<!-- BEGIN AI CONFIG: roa/preconditions -->
<!-- Managed by the AI CONFIG setup skill. Edits inside this block are overwritten. -->

# Journeys

```java
public enum Preconditions implements PreQuestJourney<Preconditions> {
   ORDER_EXISTS((quest, objects) -> PreconditionFunctions.createOrder(quest, (Order) objects[0]));

   public static final class Data {
      public static final String ORDER_EXISTS = "ORDER_EXISTS";
      private Data() {}
   }

   private final BiConsumer<SuperQuest, Object[]> function;
   Preconditions(BiConsumer<SuperQuest, Object[]> function) { this.function = function; }

   @Override public BiConsumer<SuperQuest, Object[]> journey() { return function; }
   @Override public Preconditions enumImpl() { return this; }
}
```

- A journey prepares state a test needs (a record exists, a setting is on);
  it never performs the behaviour a test proves.
- Its data comes from `@JourneyData(DataCreator.Data.X)`; what it creates is
  stored (`PRE_ARGUMENTS` holds the journey data) so the test can read it with
  `retrieve(PRE_ARGUMENTS, DataCreator.X, Order.class)` and a cleaner can
  remove it.
- Several journeys on one test run in their `order`; prefer the cheapest ring
  (API over UI) for setup.
- Each constant has a `Data` string twin for `@Journey(value = ...)`.

<!-- END AI CONFIG: roa/preconditions -->
