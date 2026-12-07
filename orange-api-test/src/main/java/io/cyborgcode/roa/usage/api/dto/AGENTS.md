<!-- BEGIN AI CONFIG: roa/api-dto -->
<!-- Managed by the AI CONFIG setup skill. Edits inside this block are overwritten. -->

# API models

`request/` holds what a test sends, `response/` what it reads back.

```java
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CreateUserDto {
   private String name;
   private String job;
}

@Data @NoArgsConstructor @AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserData {
   private int id;
   @JsonProperty("first_name")
   private String firstName;
}
```

- A model mirrors the contract's schema: field names, nesting, required
  fields. Nothing the contract does not define.
- Response models ignore unknown properties and map differently named JSON
  fields with `@JsonProperty`.
- Reuse a model with the same shape; never a second class for one schema.
- Add a response model only when several tests read the structure; one field
  is asserted through the response path registry.
- Instances for tests come from data creators (`@Craft`), not from builders
  written in each test.

<!-- END AI CONFIG: roa/api-dto -->
