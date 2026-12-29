<!-- BEGIN AI CONFIG: roa/ui-components -->
<!-- Managed by the AI CONFIG setup skill. Edits inside this block are overwritten. -->

# Component implementations

One folder per family (`button/`, `input/`, ...), one class per type:
`<Family><Kit>Impl`.

```java
@ImplementationOfType(ButtonFieldTypes.Data.APP_BUTTON)
public class ButtonAppImpl extends BaseComponent implements Button {
   public ButtonAppImpl(SmartWebDriver driver) { super(driver); }
   // every method of Button
}
```

- Implement every method of the family's interface; the overloads (container,
  container and text, text, `By`) delegate to private helpers.
- Read state where this widget keeps it (an attribute, a class, an `aria-*`
  value), checked in the live DOM; tolerate a missing attribute instead of
  `requireNonNull`.
- Search inside the container you were given, with the tags this kit renders;
  never copy selectors from another kit's implementation.
- Leave the widget as you found it: close a dropdown a read opened.
- No sleeps, no JavaScript clicks, no `System.out`; a wait that times out
  fails.

<!-- END AI CONFIG: roa/ui-components -->
