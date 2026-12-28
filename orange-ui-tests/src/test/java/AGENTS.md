<!-- BEGIN AI CONFIG: roa/tests -->
<!-- Managed by the AI CONFIG setup skill. Edits inside this block are overwritten. -->

# Tests

```java
@UI
@API
class OrderCreationTest extends BaseQuest {

   @Test
   @Regression
   @Description("A new order appears in the order list with its customer")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = AppUiLogin.class)
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_ORDERS})
   void createOrder_showsOrderInList(Quest quest,
         @Craft(model = DataCreator.Data.NEW_ORDER) Order order) {
      quest
            .use(RING_OF_CUSTOM)
            .createOrder(order)
            .validateOrderListed(order)
            .complete();
   }
}
```

- Put a test next to the tests of the same feature; a new class only for a
  new feature. The class carries the adapter annotation of each ring it uses.
- Preconditions, data and cleanup are annotations; the body is the behaviour
  and its assertions.
- Run what you wrote: `mvn -B test -Pe2e -Dtest=OrderCreationTest` (with
  `-f <module>/pom.xml`), and check that `Tests run` counts it.
- The ROA rules for tests (`roa-tests`) apply to every file here.
- Keep one independently executable behavior per method and mutable records
  scoped to the invocation. Check the roa-core lifecycle reference before
  sharing state or using an advanced Jupiter structure.

<!-- END AI CONFIG: roa/tests -->
