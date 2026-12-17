package io.cyborgcode.playground.validator;

import io.cyborgcode.roa.validator.core.AssertionType;
import io.cyborgcode.roa.validator.registry.AssertionRegistry;

import java.util.Collections;
import java.util.List;

/**
 * Assertion types of this project, used in {@code Assertion.builder().type(...)} like ROA's own
 * {@code AssertionTypes}.
 *
 * <p>Each type is registered in ROA's {@link AssertionRegistry} when this enum is loaded, so using a
 * constant is enough and no test has to register it.
 *
 * <ul>
 *   <li>{@link #CONTAINS_ONCE} — the list holds the expected value exactly once; ROA's
 *       {@code CONTAINS_ALL} also accepts duplicates
 * </ul>
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum AppAssertionTypes implements AssertionType<AppAssertionTypes> {
   CONTAINS_ONCE(List.class);

   static {
      AssertionRegistry.registerCustomAssertion(CONTAINS_ONCE,
            (actual, expected) -> Collections.frequency((List<?>) actual, expected) == 1);
   }

   private final Class<?> supportedType;

   AppAssertionTypes(Class<?> supportedType) {
      this.supportedType = supportedType;
   }

   @Override
   public AppAssertionTypes type() {
      return this;
   }

   @Override
   public Class<?> getSupportedType() {
      return supportedType;
   }

}
