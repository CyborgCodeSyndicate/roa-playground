package io.cyborgcode.roa.usage.common.data.test_data;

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
 * String employeeId = retrieve(staticTestData(StaticData.SEED_EMPLOYEE_ID), String.class);
 * }</pre>
 *
 * <ul>
 *   <li>{@link #SEED_EMPLOYEE_ID} — the Employee Id of an employee the environment ships with
 *   <li>{@link #SEED_EMPLOYEE_FIRST_NAME} — that employee's first name
 *   <li>{@link #SEED_EMPLOYEE_LAST_NAME} — that employee's last name
 * </ul>
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public class StaticData implements StaticDataProvider {

   public static final String SEED_EMPLOYEE_ID = "seedEmployeeId";
   public static final String SEED_EMPLOYEE_FIRST_NAME = "seedEmployeeFirstName";
   public static final String SEED_EMPLOYEE_LAST_NAME = "seedEmployeeLastName";

   @Override
   public Map<String, Object> staticTestData() {
      return Map.of(
            SEED_EMPLOYEE_ID, Data.testData().seedEmployeeId(),
            SEED_EMPLOYEE_FIRST_NAME, Data.testData().seedEmployeeFirstName(),
            SEED_EMPLOYEE_LAST_NAME, Data.testData().seedEmployeeLastName());
   }

}
