package io.cyborgcode.playground.data.constants;

import lombok.experimental.UtilityClass;

import java.time.Duration;
import java.util.List;

/**
 * Canonical expected values and shared settings used across the OrangeHRM tests.
 *
 * <p>Constants are grouped in nested classes by application area, keeping expected texts in one
 * place instead of repeating literals in individual test classes. Only texts the application shows
 * in English are kept here; see the "untranslated_labels_after_first_page" known issue in
 * {@code app-knowledge.yaml}.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@UtilityClass
public class TestConstants {

   public static class Tags {
      private Tags() {
      }

      public static final String SHARED = "shared";
      public static final String INTERCEPTION = "interception";
   }

   public static class Api {
      private Api() {
      }

      public static final String INVALID_PARAMETER = "Invalid Parameter";
      public static final String FIRST_NAME_FIELD = "firstName";
      public static final String EMPLOYEE_ID_FIELD = "employeeId";
      public static final String TITLE_FIELD = "title";
      public static final String PASSWORD_FIELD = "password";
      public static final String EMP_NUMBER_FIELD = "empNumber";
      public static final int PAGE_SIZE = 5;
      public static final String JOB_TITLE_PATTERN = "%s \\d{9}";
   }

   public static class Retry {
      private Retry() {
      }

      public static final Duration RETRY_TIMEOUT = Duration.ofSeconds(10);
      public static final Duration RETRY_INTERVAL = Duration.ofSeconds(1);
   }

   public static class Db {

      private Db() {
      }

      public static final List<String> EMPLOYEE_NAME_COLUMNS = List.of("employee_id", "emp_firstname", "emp_lastname");
      public static final List<String> SKILL_COLUMNS = List.of("id", "name", "description");
      public static final String SKILL_TABLE = "ohrm_skill";
      public static final String ID_COLUMN = "id";
      public static final String NAME_COLUMN = "name";

   }

   public static class Roles {
      private Roles() {
      }

      public static final String ADMIN = "Admin";
      public static final String ESS = "ESS";
      public static final int ESS_ID = 2;
   }

   public static class Login {
      private Login() {
      }

      public static final String INVALID_CREDENTIALS = "Invalid credentials";
      public static final String REQUIRED = "Required";
   }

   public static class Pages {
      private Pages() {
      }

      public static final String APP_TITLE = "OrangeHRM";
      public static final String LOGIN_PATH = "/auth/login";
      public static final String DASHBOARD_PATH = "/dashboard/index";
      public static final String ADD_EMPLOYEE_PATH = "/pim/addEmployee";
      public static final String EMPLOYEE_DETAILS_PATH = "/pim/viewPersonalDetails/";
      public static final String JOB_DETAILS_PATH = "/pim/viewJobDetails/";
      public static final String EMPLOYEE_LIST_PATH = "/pim/viewEmployeeList";
      public static final String PIM_MODULE_PATH = "/pim/viewPimModule";
      public static final String SYSTEM_USERS_PATH = "/admin/viewSystemUsers";
      public static final String ADD_JOB_TITLE_PATH = "/admin/saveJobTitle";
      public static final String JOB_TITLE_LIST_PATH = "/admin/viewJobTitleList";
      public static final String ADD_WORK_SHIFT_PATH = "/admin/saveWorkShifts";
   }

}
