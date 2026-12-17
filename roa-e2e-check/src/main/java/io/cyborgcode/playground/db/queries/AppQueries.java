package io.cyborgcode.playground.db.queries;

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
 *   <li>{@code ohrm_job_title} — job titles; deleting one in the UI only sets {@code is_deleted = 1}
 *   <li>{@code ohrm_user} — system users, linked to an employee through {@code emp_number} and to a
 *       role ({@code ohrm_user_role}) through {@code user_role_id}
 *   <li>{@code hs_hr_employee.job_title_code} — the job title assigned on the employee's Job tab
 *   <li>{@code ohrm_job_category} — the job categories the Job tab offers; OrangeHRM installs them
 *   <li>{@code ohrm_skill} — skills ({@code id}, a unique {@code name}, {@code description})
 * </ul>
 *
 * <p>{@code INSERT}, {@code UPDATE} and {@code DELETE} return one row, {@code updatedRows}, with the
 * number of rows they changed. They only touch rows the test created itself. {@code QUERY_LATEST_ID}
 * takes the table name from a hook argument, never from test data.
 *
 * <p>The {@code QUERY_DUPLICATE_...} and {@code ..._WITHOUT_EMPLOYEE} queries are data integrity checks:
 * they return no rows when the data is consistent.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum AppQueries implements DbQuery<AppQueries> {
   QUERY_EMPLOYEE_BY_EMPLOYEE_ID("SELECT emp_number, employee_id, emp_firstname, emp_lastname, emp_other_id, "
         + "emp_dri_lice_num FROM hs_hr_employee WHERE employee_id = '{employeeId}'"),
   DELETE_EMPLOYEE_BY_EMPLOYEE_ID("DELETE FROM hs_hr_employee WHERE employee_id = '{employeeId}'"),
   QUERY_DELETED_JOB_TITLE("SELECT id, job_title FROM ohrm_job_title WHERE job_title = '{title}' AND is_deleted = 1"),
   DELETE_JOB_TITLE_BY_TITLE("DELETE FROM ohrm_job_title WHERE job_title = '{title}'"),
   QUERY_ACTIVE_USER_WITH_EMPLOYEE("SELECT u.user_name, e.emp_firstname, e.emp_lastname FROM ohrm_user u "
         + "JOIN hs_hr_employee e ON e.emp_number = u.emp_number WHERE u.user_name = '{username}' AND u.deleted = 0"),
   QUERY_USER_WITH_ROLE("SELECT u.user_name, u.status, u.deleted, r.name, e.employee_id FROM ohrm_user u "
         + "JOIN ohrm_user_role r ON r.id = u.user_role_id JOIN hs_hr_employee e ON e.emp_number = u.emp_number "
         + "WHERE u.user_name = '{username}'"),
   QUERY_JOB_TITLE_BY_TITLE("SELECT id, job_title, job_description, is_deleted FROM ohrm_job_title "
         + "WHERE job_title = '{title}'"),
   QUERY_EMPLOYEE_JOB_TITLE("SELECT e.employee_id, j.job_title FROM hs_hr_employee e "
         + "JOIN ohrm_job_title j ON j.id = e.job_title_code WHERE e.employee_id = '{employeeId}'"),
   QUERY_JOB_CATEGORIES("SELECT id, name FROM ohrm_job_category"),
   QUERY_DUPLICATE_EMPLOYEE_IDS("SELECT employee_id, COUNT(*) FROM hs_hr_employee "
         + "WHERE employee_id IS NOT NULL AND employee_id <> '' GROUP BY employee_id HAVING COUNT(*) > 1"),
   QUERY_ACTIVE_USERS_WITHOUT_EMPLOYEE("SELECT u.id, u.user_name FROM ohrm_user u "
         + "LEFT JOIN hs_hr_employee e ON e.emp_number = u.emp_number WHERE u.deleted = 0 AND e.emp_number IS NULL"),
   QUERY_SKILL_BY_NAME("SELECT id, name, description FROM ohrm_skill WHERE name = '{name}'"),
   INSERT_SKILL("INSERT INTO ohrm_skill (name, description) VALUES ('{name}', '{description}')"),
   UPDATE_SKILL_DESCRIPTION("UPDATE ohrm_skill SET description = '{description}' WHERE name = '{name}'"),
   DELETE_SKILL_BY_NAME("DELETE FROM ohrm_skill WHERE name = '{name}'"),
   QUERY_LATEST_ID("SELECT id FROM {table} ORDER BY id DESC LIMIT 1");

   public static final class Params {

      public static final String EMPLOYEE_ID = "employeeId";
      public static final String TITLE = "title";
      public static final String USERNAME = "username";
      public static final String NAME = "name";
      public static final String DESCRIPTION = "description";
      public static final String TABLE = "table";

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
