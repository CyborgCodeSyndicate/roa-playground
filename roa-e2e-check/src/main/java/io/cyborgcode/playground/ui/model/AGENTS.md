<!-- BEGIN AI CONFIG: roa/ui-model -->
<!-- Managed by the AI CONFIG setup skill. Edits inside this block are overwritten. -->

# UI models

Form models here, table row models in `tables/`.

```java
@InsertionElement(locatorClass = InputFields.class, elementEnum = InputFields.Data.EMAIL_FIELD, order = 2)
private String email;
```

- A form model is the domain object the data creators build; annotate only the
  fields the form has, in the order a user fills them. Inputs, selects,
  checkboxes, radios and lists only.
- Radio fields are `Boolean`: insertion selects the radio whatever the value,
  so leave it `null` to skip it.
- A row model carries `@TableInfo` (container, rows, header row) and one
  `TableCell` per column with `@TableCellLocator`; locate cells by their own
  attribute or class where the table has one, by position only when it has
  not. A cell users click gets `@CellInsertion` or `@CustomCellInsertion`.
- Lombok as the neighbours use it; no logic beyond what insertion and table
  reading need.

<!-- END AI CONFIG: roa/ui-model -->
