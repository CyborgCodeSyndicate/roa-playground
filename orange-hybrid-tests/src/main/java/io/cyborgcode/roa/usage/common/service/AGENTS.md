<!-- BEGIN AI CONFIG: roa/service -->
<!-- Managed by the AI CONFIG setup skill. Edits inside this block are overwritten. -->

# Custom rings

```java
@Ring("Orders")
public class OrderService extends FluentService {

   public OrderService createOrder(Order order) {
      quest.use(RING_OF_UI)
            .button().click(ButtonFields.NEW_ORDER_BUTTON)
            .insertion().insertData(order)
            .button().click(ButtonFields.PLACE_ORDER_BUTTON);
      return this;
   }
}
```

- A ring extends `FluentService`, carries `@Ring("<name>")`, is registered in
  `Rings`, and every public method returns `this` so the chain continues.
- A method is one domain step named for its intent (`createOrder`,
  `validateOrderListed`), built from the other rings through `quest`.
- Never call `.complete()` inside a ring method: the test ends the chain.
- Take what a step needs as arguments (a model, a key); never hard-code one
  scenario's expected values in a ring.
- Add a ring method only when a second test needs the flow; one test's steps
  stay in that test.

<!-- END AI CONFIG: roa/service -->
