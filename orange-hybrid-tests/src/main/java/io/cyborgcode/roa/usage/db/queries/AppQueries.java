package io.cyborgcode.roa.usage.db.queries;

import io.cyborgcode.roa.db.query.DbQuery;

/**
 * Registry of SQL queries against the OrangeHRM OS 5 schema (MariaDB).
 *
 * <p>Each enum constant represents a parameterized SQL query that can be executed via ROA
 * database ring ({@code RING_OF_DB}). Placeholders use the {@code {paramName}} syntax and are
 * replaced as plain text by {@link #withParam(String, Object)}, so text values are quoted in the
 * query itself. ROA keys result rows by column name, not by alias ({@code r.name AS role_name} is
 * still {@code name}), so the queries do not use aliases. Values come from the test's own crafted data, never from user input. The
 * placeholder names are kept in {@link Params}.
 *
 * <ul>
 *   <li>{@code hs_hr_employee} — employees ({@code employee_id} is the visible Employee Id)
 *   <li>{@code ohrm_user} — system users, linked to an employee through {@code emp_number}
 *   <li>{@code ohrm_job_category} — the job categories an employee's Job page offers; OrangeHRM installs them
 * </ul>
 *
 * <p>The queries only read.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum AppQueries implements DbQuery<AppQueries> {
   QUERY_EMPLOYEE_BY_EMPLOYEE_ID("SELECT emp_number, employee_id, emp_firstname, emp_lastname FROM hs_hr_employee "
         + "WHERE employee_id = '{employeeId}'"),
   QUERY_USER_WITH_EMPLOYEE("SELECT u.user_name, u.status, e.emp_firstname, e.emp_lastname FROM ohrm_user u "
         + "JOIN hs_hr_employee e ON e.emp_number = u.emp_number WHERE u.user_name = '{username}' AND u.deleted = 0"),
   QUERY_JOB_CATEGORIES("SELECT id, name FROM ohrm_job_category");

   public static final class Params {

      public static final String EMPLOYEE_ID = "employeeId";
      public static final String USERNAME = "username";

      private Params() {
      }

   }

   private final String query;

   AppQueries(final String query) {
      this.query = query;
   }

   @Override
   public String query() {
      return query;
   }

   @Override
   public AppQueries enumImpl() {
      return this;
   }

}
