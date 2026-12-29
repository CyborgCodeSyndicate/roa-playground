<!-- BEGIN AI CONFIG: roa/ui-interceptor -->
<!-- Managed by the AI CONFIG setup skill. Edits inside this block are overwritten. -->

# Interceptors

```java
public enum RequestsInterceptor implements DataIntercept<RequestsInterceptor> {
   INTERCEPT_CUSTOMERS("/api/customers");
   // nested Data class with the constant names, getEndpointSubString(), enumImpl()
}
```

- One constant per call a test observes, holding a URL fragment with no host.
- Tests name constants through the nested `Data` class: an unknown name
  silently becomes a literal fragment that matches nothing.
- Interception records traffic in Chrome only; a test that needs it does not
  run on another browser.

<!-- END AI CONFIG: roa/ui-interceptor -->
