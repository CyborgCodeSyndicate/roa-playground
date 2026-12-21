package io.cyborgcode.roa.usage.common.data.constants;

import lombok.experimental.UtilityClass;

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

   public static class Api {
      private Api() {
      }

      public static final String INVALID_PARAMETER = "Invalid Parameter";
      public static final String FIRST_NAME_FIELD = "firstName";
      public static final String EMPLOYEE_ID_FIELD = "employeeId";
   }

   public static class Db {
      private Db() {
      }

      public static final String NAME_COLUMN = "name";
   }

   public static class Login {
      private Login() {
      }

      public static final String INVALID_CREDENTIALS = "Invalid credentials";
   }

   public static class Pages {
      private Pages() {
      }

      public static final String LOGIN_PATH = "/auth/login";
      public static final String DASHBOARD_PATH = "/dashboard/index";
      public static final String ADD_EMPLOYEE_PATH = "/pim/addEmployee";
      public static final String EMPLOYEE_DETAILS_PATH = "/pim/viewPersonalDetails/";
      public static final String JOB_DETAILS_PATH = "/pim/viewJobDetails/";
      public static final String EMPLOYEE_LIST_PATH = "/pim/viewEmployeeList";
      public static final String ADD_JOB_TITLE_PATH = "/admin/saveJobTitle";
      public static final String JOB_TITLE_LIST_PATH = "/admin/viewJobTitleList";
   }

}
