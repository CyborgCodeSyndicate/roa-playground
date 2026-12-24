package io.cyborgcode.roa.usage.db.extractors;

/**
 * Registry of JsonPath expressions for extracting values from OrangeHRM query results.
 *
 * <p>ROA stores a query result as a list of rows keyed by column name, so {@code $[0].emp_firstname}
 * is the first name in the first row. {@link #getJsonPath(Object...)} fills the {@code %d}
 * placeholder with the row index:
 *
 * <pre>{@code
 * Assertion.builder()
 *     .target(QUERY_RESULT).key(DbResponsesJsonPaths.EMPLOYEE_FIRST_NAME.getJsonPath(0))
 *     .type(IS).expected(employee.getFirstName())
 *     .build()
 * }</pre>
 *
 * <p>{@link #NUMBER_OF_ROWS} is the key ROA gives the row count for {@code NUMBER_ROWS} assertions.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum DbResponsesJsonPaths {
   NUMBER_OF_ROWS("numRows"),
   EMPLOYEE_NUMBER("$[%d].emp_number"),
   EMPLOYEE_FIRST_NAME("$[%d].emp_firstname"),
   EMPLOYEE_LAST_NAME("$[%d].emp_lastname"),
   JOB_TITLE_NAME("$[%d].job_title"),
   JOB_TITLE_DELETED("$[%d].is_deleted");

   private final String jsonPath;

   DbResponsesJsonPaths(String jsonPath) {
      this.jsonPath = jsonPath;
   }

   /**
    * Returns the JSON path, formatted with the given arguments when it has placeholders.
    *
    * @param args optional values for the {@code %d} placeholders (row indexes)
    * @return the JSON path
    */
   public String getJsonPath(Object... args) {
      if (args.length > 0) {
         return String.format(jsonPath, args);
      }
      return jsonPath;
   }

}
