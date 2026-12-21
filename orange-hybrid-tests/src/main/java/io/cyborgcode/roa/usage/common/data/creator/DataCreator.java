package io.cyborgcode.roa.usage.common.data.creator;

import io.cyborgcode.roa.framework.parameters.DataForge;
import io.cyborgcode.roa.framework.parameters.Late;

/**
 * Central registry of reusable test data factories.
 *
 * <p>Each enum constant represents a named data model that can be referenced from ROA annotations
 * such as {@code @Craft} or {@code @JourneyData}. The associated {@link Late} supplier is implemented
 * in {@link DataCreatorFunctions}.
 *
 * <ul>
 *   <li>{@link #EMPLOYEE} — a new employee with a unique name and Employee Id
 *   <li>{@link #JOB_TITLE} — a new job title with a unique name
 *   <li>{@link #ADMIN_WRONG_PASSWORD} — the admin username with a password that is not valid
 * </ul>
 *
 * <p>API request bodies (DTOs in {@code api.dto.request}):
 *
 * <ul>
 *   <li>{@link #EMPLOYEE_REQUEST} — a new employee with a unique last name and Employee Id
 *   <li>{@link #EMPLOYEE_REQUEST_WITHOUT_FIRST_NAME} — the same with an empty first name, which the API
 *       rejects
 *   <li>{@link #DUPLICATE_EMPLOYEE_REQUEST} — used as {@code Late<CreateEmployeeDto>}: a new employee that
 *       reuses the Employee Id of the employee the test created just before
 *   <li>{@link #JOB_TITLE_REQUEST} — a new job title with a unique name
 * </ul>
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum DataCreator implements DataForge<DataCreator> {

   EMPLOYEE(DataCreatorFunctions::createEmployee),
   JOB_TITLE(DataCreatorFunctions::createJobTitle),
   ADMIN_WRONG_PASSWORD(DataCreatorFunctions::createAdminWithWrongPassword),
   EMPLOYEE_REQUEST(DataCreatorFunctions::createEmployeeRequest),
   EMPLOYEE_REQUEST_WITHOUT_FIRST_NAME(DataCreatorFunctions::createEmployeeRequestWithoutFirstName),
   DUPLICATE_EMPLOYEE_REQUEST(DataCreatorFunctions::createDuplicateEmployeeRequest),
   JOB_TITLE_REQUEST(DataCreatorFunctions::createJobTitleRequest);

   public static final class Data {

      public static final String EMPLOYEE = "EMPLOYEE";
      public static final String JOB_TITLE = "JOB_TITLE";
      public static final String ADMIN_WRONG_PASSWORD = "ADMIN_WRONG_PASSWORD";
      public static final String EMPLOYEE_REQUEST = "EMPLOYEE_REQUEST";
      public static final String EMPLOYEE_REQUEST_WITHOUT_FIRST_NAME = "EMPLOYEE_REQUEST_WITHOUT_FIRST_NAME";
      public static final String DUPLICATE_EMPLOYEE_REQUEST = "DUPLICATE_EMPLOYEE_REQUEST";
      public static final String JOB_TITLE_REQUEST = "JOB_TITLE_REQUEST";

      private Data() {
      }

   }

   private final Late<Object> createDataFunction;

   DataCreator(final Late<Object> createDataFunction) {
      this.createDataFunction = createDataFunction;
   }

   @Override
   public Late<Object> dataCreator() {
      return createDataFunction;
   }

   @Override
   public DataCreator enumImpl() {
      return this;
   }

}
