package io.cyborgcode.playground.data.creator;

import io.cyborgcode.playground.api.dto.request.CreateEmployeeDto;
import io.cyborgcode.playground.api.dto.request.CreateJobTitleDto;
import io.cyborgcode.playground.api.dto.request.CreateSystemUserDto;
import io.cyborgcode.playground.api.dto.request.PersonalDetailsDto;
import io.cyborgcode.playground.api.dto.request.SkillDto;
import io.cyborgcode.playground.api.extractors.StoredResponses;
import io.cyborgcode.roa.framework.quest.QuestHolder;
import io.cyborgcode.playground.data.test_data.Data;
import io.cyborgcode.playground.ui.model.Employee;
import io.cyborgcode.playground.ui.model.EmployeeLogin;
import io.cyborgcode.playground.ui.model.JobDescription;
import io.cyborgcode.playground.ui.model.JobTitle;
import io.cyborgcode.playground.ui.model.LoginUser;
import io.cyborgcode.playground.ui.model.PersonalDetails;
import io.cyborgcode.playground.ui.model.tables.EmployeeEntry;
import io.cyborgcode.roa.ui.components.table.model.TableCell;

import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

import static io.cyborgcode.playground.api.AppEndpoints.CREATE_SKILL;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.SKILL_NAME;
import static io.cyborgcode.playground.data.constants.TestConstants.Roles.ESS_ID;
import static io.cyborgcode.roa.api.storage.DataExtractorsApi.responseBodyExtraction;
import static io.cyborgcode.roa.framework.storage.StorageKeysTest.PRE_ARGUMENTS;

/**
 * Factory methods backing {@link DataCreator} entries.
 *
 * <p>Base values come from {@link Data#testData()}; every factory adds a unique suffix so tests can
 * run in parallel on the shared environment without colliding with each other or with data left
 * behind by earlier runs.
 *
 * <p>The factories behind {@code Late} models ({@link #createDuplicateEmployee()},
 * {@link #createDuplicateEmployeeRequest()}, {@link #createPersonalDetailsRequest()},
 * {@link #createWeakPasswordUserRequest()}, {@link #createSystemUserLogin()}) run inside the test body,
 * after the preconditions, and read what the test's {@code @JourneyData} created from the quest bound
 * to the current thread. {@link #createSkillUpdateRequest()} also runs inside a precondition, when the
 * journey builds it after creating the skill.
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

   public static EmployeeEntry createSelectedEmployeeRow() {
      EmployeeEntry row = new EmployeeEntry();
      row.setSelected(new TableCell(Boolean.TRUE.toString()));
      return row;
   }

   public static PersonalDetails createPersonalDetails() {
      String suffix = uniqueSuffix();
      return PersonalDetails.builder()
            .otherId(Data.testData().employeeOtherId() + suffix)
            .licenseNumber(Data.testData().employeeLicenseNumber() + suffix)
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

   public static EmployeeLogin createEmployeeLogin() {
      String suffix = uniqueSuffix();
      String password = Data.testData().employeeLoginPassword() + suffix;
      return EmployeeLogin.builder()
            .username(Data.testData().employeeLoginUsername() + suffix)
            .password(password)
            .confirmPassword(password)
            .build();
   }

   public static JobDescription createJobDescription() {
      return JobDescription.builder()
            .description(Data.testData().jobTitleUpdatedDescription() + " " + uniqueSuffix())
            .build();
   }

   public static Employee createDuplicateEmployee() {
      Employee existing = journeyData(DataCreator.EMPLOYEE, Employee.class);
      Employee duplicate = createEmployee();
      duplicate.setEmployeeId(existing.getEmployeeId());
      return duplicate;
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

   public static CreateEmployeeDto createDuplicateEmployeeRequest() {
      CreateEmployeeDto existing = journeyData(DataCreator.EMPLOYEE_REQUEST, CreateEmployeeDto.class);
      CreateEmployeeDto duplicate = createEmployeeRequest();
      duplicate.setEmployeeId(existing.getEmployeeId());
      return duplicate;
   }

   public static PersonalDetailsDto createPersonalDetailsRequest() {
      CreateEmployeeDto employee = journeyData(DataCreator.EMPLOYEE_REQUEST, CreateEmployeeDto.class);
      String suffix = uniqueSuffix();
      return PersonalDetailsDto.builder()
            .firstName(employee.getFirstName())
            .lastName(employee.getLastName())
            .employeeId(employee.getEmployeeId())
            .otherId(Data.testData().employeeOtherId() + suffix)
            .drivingLicenseNo(Data.testData().employeeLicenseNumber() + suffix)
            .build();
   }

   public static CreateJobTitleDto createJobTitleRequest() {
      return CreateJobTitleDto.builder()
            .title(Data.testData().jobTitleName() + " " + uniqueSuffix())
            .description(Data.testData().jobTitleDescription())
            .build();
   }

   public static SkillDto createSkillRequest() {
      return SkillDto.builder()
            .name(Data.testData().skillName() + " " + uniqueSuffix())
            .description(Data.testData().skillDescription())
            .build();
   }

   public static SkillDto createSkillUpdateRequest() {
      String name = QuestHolder.get().getStorage()
            .get(responseBodyExtraction(CREATE_SKILL, SKILL_NAME.getJsonPath()), String.class);
      return SkillDto.builder()
            .name(name)
            .description(Data.testData().skillUpdatedDescription() + " " + uniqueSuffix())
            .build();
   }

   public static CreateSystemUserDto createSystemUserRequest() {
      String suffix = uniqueSuffix();
      return CreateSystemUserDto.builder()
            .username(Data.testData().employeeLoginUsername() + suffix)
            .password(Data.testData().employeeLoginPassword() + suffix)
            .status(true)
            .userRoleId(ESS_ID)
            .build();
   }

   public static CreateSystemUserDto createWeakPasswordUserRequest() {
      CreateSystemUserDto user = createSystemUserRequest();
      user.setPassword(Data.testData().employeeLoginWeakPassword());
      user.setEmpNumber(StoredResponses.createdEmployee().getEmpNumber());
      return user;
   }

   public static LoginUser createSystemUserLogin() {
      CreateSystemUserDto user = journeyData(DataCreator.SYSTEM_USER_REQUEST, CreateSystemUserDto.class);
      return LoginUser.builder()
            .username(user.getUsername())
            .password(user.getPassword())
            .build();
   }

   private static <T> T journeyData(DataCreator model, Class<T> type) {
      return Objects.requireNonNull(
            QuestHolder.get().getStorage().sub(PRE_ARGUMENTS).get(model, type),
            "This model needs " + model + " created by @JourneyData");
   }

   private static String uniqueSuffix() {
      long value = ThreadLocalRandom.current().nextLong(SUFFIX_BOUND);
      return String.format("%0" + SUFFIX_DIGITS + "d", value);
   }

}
