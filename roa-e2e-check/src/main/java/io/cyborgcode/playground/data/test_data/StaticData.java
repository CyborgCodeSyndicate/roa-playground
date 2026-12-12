package io.cyborgcode.playground.data.test_data;

import io.cyborgcode.roa.framework.data.StaticDataProvider;

import java.util.Map;

/**
 * Provides static test data for the OrangeHRM test suite.
 *
 * <p>This class implements {@link StaticDataProvider} to supply values that tests reference via the
 * {@code @StaticTestData} annotation. Values come from {@link DataProperties}, so each environment
 * can override them, while tests read them through type-safe string keys:
 *
 * <pre>{@code
 * String username = retrieve(staticTestData(StaticData.SEED_USERNAME), String.class);
 * }</pre>
 *
 * <ul>
 *   <li>{@link #ADMIN_USERNAME} — the administrator account the tests log in with
 *   <li>{@link #SEED_USERNAME} — a seeded ESS account
 *   <li>{@link #SEED_USER_EMPLOYEE_NAME} — the employee linked to the seeded ESS account
 * </ul>
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public class StaticData implements StaticDataProvider {

   public static final String ADMIN_USERNAME = "adminUsername";
   public static final String SEED_USERNAME = "seedUsername";
   public static final String SEED_USER_EMPLOYEE_NAME = "seedUserEmployeeName";

   @Override
   public Map<String, Object> staticTestData() {
      return Map.of(
            ADMIN_USERNAME, Data.testData().username(),
            SEED_USERNAME, Data.testData().seedUserUsername(),
            SEED_USER_EMPLOYEE_NAME, Data.testData().seedUserEmployeeName());
   }

}
