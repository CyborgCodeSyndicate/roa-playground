<!-- BEGIN AI CONFIG: roa/ui-types -->
<!-- Managed by the AI CONFIG setup skill. Edits inside this block are overwritten. -->

# Component types

```java
public enum ButtonFieldTypes implements ButtonComponentType {
   APP_BUTTON_TYPE;

   public static final class Data {
      public static final String APP_BUTTON = "APP_BUTTON_TYPE";
      private Data() { }
   }

   @Override public Enum<?> getType() { return this; }
}
```

- A constant is a widget technology (`<KIT>_<FAMILY>_TYPE`), added together
  with its implementation in `components/`; a constant without one fails at
  run time with `ComponentNotFoundException`.
- The nested `Data` string equals the constant's name; implementations
  reference it in `@ImplementationOfType`.
- `<family>.default.type` in `config-<env>.properties` must name a constant
  that has an implementation.

<!-- END AI CONFIG: roa/ui-types -->
