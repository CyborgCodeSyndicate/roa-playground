<!-- BEGIN AI CONFIG: roa/ui-functions -->
<!-- Managed by the AI CONFIG setup skill. Edits inside this block are overwritten. -->

# Shared waits

`SharedUi` (an enum of named waits implementing `ContextConsumer`),
`SharedUiFunctions` (the waits), and, where needed, `ExpectedConditionsStore`
(custom conditions).

```java
public static void waitForPresence(SmartWebDriver driver, By locator) {
   driver.getWait().until(ExpectedConditions.visibilityOfElementLocated(locator));
}
```

- A wait waits for an observable condition with `driver.getWait()` (its
  timeout is `wait.duration.in.seconds`). No `Thread.sleep`.
- A timeout fails the step: never catch and ignore it. A custom condition
  catches only `NoSuchElementException` and `StaleElementReferenceException`.
- A wait used by several elements gets a `SharedUi` constant; a wait for one
  element stays a private method of its enum.

<!-- END AI CONFIG: roa/ui-functions -->
