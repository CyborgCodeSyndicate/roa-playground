package io.cyborgcode.roa.usage.common.data.creator;

import io.cyborgcode.roa.usage.api.dto.request.CreateEmployeeDto;
import io.cyborgcode.roa.usage.api.dto.request.CreateJobTitleDto;
import io.cyborgcode.roa.usage.api.extractors.StoredResponses;
import io.cyborgcode.roa.usage.common.data.test_data.Data;
import io.cyborgcode.roa.usage.ui.model.Employee;
import io.cyborgcode.roa.usage.ui.model.JobTitle;
import io.cyborgcode.roa.usage.ui.model.LoginUser;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Factory methods backing {@link DataCreator} entries.
 *
 * <p>Base values come from {@link Data#testData()}; every factory that creates a record adds a unique
 * suffix so tests can run in parallel on the shared environment without colliding with each other or
 * with data left behind by earlier runs.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public final class DataCreatorFunctions {

   private static final int SUFFIX_DIGITS = 9;
   private static final long SUFFIX_BOUND = 1_000_000_000L;
   private static final String EMPLOYEE_ID_PREFIX = "T";
   private static final String WRONG_PASSWORD_SUFFIX = "-wrong";
   private static final String EMPTY = "";

   private DataCreatorFunctions() {
   }

   public static Employee createEmployee() {
      String suffix = uniqueSuffix();
      return Employee.builder()
            .firstName(Data.testData().employeeFirstName())
            .lastName(Data.testData().employeeLastName() + suffix)
            .employeeId(EMPLOYEE_ID_PREFIX + suffix)
            .build();
   }

   public static JobTitle createJobTitle() {
      return JobTitle.builder()
            .title(Data.testData().jobTitleName() + " " + uniqueSuffix())
            .description(Data.testData().jobTitleDescription())
            .build();
   }

   public static LoginUser createAdminWithWrongPassword() {
      return LoginUser.builder()
            .username(Data.testData().username())
            .password(Data.testData().password() + WRONG_PASSWORD_SUFFIX)
            .build();
   }

   public static CreateEmployeeDto createEmployeeRequest() {
      String suffix = uniqueSuffix();
      return CreateEmployeeDto.builder()
            .firstName(Data.testData().employeeFirstName())
            .lastName(Data.testData().employeeLastName() + suffix)
            .employeeId(EMPLOYEE_ID_PREFIX + suffix)
            .build();
   }

   public static CreateEmployeeDto createEmployeeRequestWithoutFirstName() {
      CreateEmployeeDto employee = createEmployeeRequest();
      employee.setFirstName(EMPTY);
      return employee;
   }

   /**
    * Builds a new employee that reuses the Employee Id of the employee created last in the test. Used as a
    * {@code Late} model: it runs when the test calls {@code create()}, after its first employee was stored.
    *
    * @return a new employee request with an Employee Id already in use
    */
   public static CreateEmployeeDto createDuplicateEmployeeRequest() {
      CreateEmployeeDto duplicate = createEmployeeRequest();
      duplicate.setEmployeeId(StoredResponses.createdEmployee().getEmployeeId());
      return duplicate;
   }

   public static CreateJobTitleDto createJobTitleRequest() {
      return CreateJobTitleDto.builder()
            .title(Data.testData().jobTitleName() + " " + uniqueSuffix())
            .description(Data.testData().jobTitleDescription())
            .build();
   }

   private static String uniqueSuffix() {
      long value = ThreadLocalRandom.current().nextLong(SUFFIX_BOUND);
      return String.format("%0" + SUFFIX_DIGITS + "d", value);
   }

}
