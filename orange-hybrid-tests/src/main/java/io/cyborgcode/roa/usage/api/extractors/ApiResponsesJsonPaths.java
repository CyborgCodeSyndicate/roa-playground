package io.cyborgcode.roa.usage.api.extractors;

/**
 * Registry of JsonPath expressions for OrangeHRM API responses.
 *
 * <p>OrangeHRM answers {@code {"data": ..., "meta": ..., "rels": []}}. The expressions use the
 * RestAssured (Groovy GPath) syntax that ROA evaluates for {@code BODY} assertions:
 *
 * <pre>{@code
 * Assertion.builder()
 *     .target(BODY).key(ApiResponsesJsonPaths.EMPLOYEE_ID.getJsonPath())
 *     .type(IS).expected(employee.getEmployeeId())
 *     .build()
 * }</pre>
 *
 * <p>{@link #getJsonPath(Object...)} fills the placeholders: {@code %s} with a value to look up (the
 * title of a job title, an Employee Id), {@code %d} with the index of a list item.
 *
 * <p>Errors come as {@code {"error": {"status": "422", "message": "Invalid Parameter",
 * "data": {"invalidParamKeys": ["firstName"]}}}}; note that {@code error.status} is a string for
 * validation errors (422) and a number for a missing session (401).
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum ApiResponsesJsonPaths {
   TOTAL("meta.total"),
   EMPLOYEE_NUMBER("data.empNumber"),
   EMPLOYEE_FIRST_NAME("data.firstName"),
   EMPLOYEE_LAST_NAME("data.lastName"),
   EMPLOYEE_ID("data.employeeId"),
   LISTED_EMPLOYEE_ID("data[%d].employeeId"),
   LISTED_EMPLOYEE_FIRST_NAME("data[%d].firstName"),
   LISTED_EMPLOYEE_LAST_NAME("data[%d].lastName"),
   EMPLOYEE_NUMBERS_BY_EMPLOYEE_ID("data.findAll { it.employeeId == '%s' }.empNumber"),
   JOB_TITLE_ID("data.id"),
   JOB_TITLE_COUNT_BY_TITLE("data.findAll { it.title == '%s' }.size()"),
   JOB_TITLE_IDS_BY_TITLE("data.findAll { it.title == '%s' }.id"),
   ERROR_MESSAGE("error.message"),
   ERROR_INVALID_PARAMETERS("error.data.invalidParamKeys");

   private final String jsonPath;

   ApiResponsesJsonPaths(String jsonPath) {
      this.jsonPath = jsonPath;
   }

   /**
    * Returns the JSON path, formatted with the given arguments when it has placeholders.
    *
    * @param args optional values for the {@code %s} placeholders
    * @return the JSON path
    */
   public String getJsonPath(Object... args) {
      if (args.length > 0) {
         return String.format(jsonPath, args);
      }
      return jsonPath;
   }

}
