package io.cyborgcode.playground.api.extractors;

/**
 * Registry of JsonPath expressions for OrangeHRM API responses.
 *
 * <p>OrangeHRM answers {@code {"data": ..., "meta": ..., "rels": []}}. The expressions use the
 * RestAssured (Groovy GPath) syntax that ROA evaluates for {@code BODY} assertions:
 *
 * <pre>{@code
 * Assertion.builder()
 *     .target(BODY).key(ApiResponsesJsonPaths.JOB_TITLE_TITLES.getJsonPath())
 *     .type(CONTAINS_ALL).expected(List.of(jobTitle.getTitle()))
 *     .build()
 * }</pre>
 *
 * <p>{@link #getJsonPath(Object...)} fills the placeholders: {@code %s} with a value to look up (the
 * title of a job title), {@code %d} with the index of a list item.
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
   EMPLOYEE_OTHER_ID("data.otherId"),
   EMPLOYEE_LICENSE_NUMBER("data.drivingLicenseNo"),
   LISTED_EMPLOYEE_NUMBER("data[%d].empNumber"),
   LISTED_EMPLOYEE_ID("data[%d].employeeId"),
   LISTED_EMPLOYEE_FIRST_NAME("data[%d].firstName"),
   LISTED_EMPLOYEE_LAST_NAME("data[%d].lastName"),
   LISTED_EMPLOYEE_MIDDLE_NAME("data[%d].middleName"),
   LISTED_EMPLOYEE_TERMINATION_ID("data[%d].terminationId"),
   LISTED_EMPLOYEES("data"),
   LISTED_EMPLOYEE_COUNT("data.size()"),
   LISTED_EMPLOYEE_NUMBERS("data.empNumber"),
   LAST_LISTED_EMPLOYEE_NUMBER("data[-1].empNumber"),
   LISTED_EMPLOYEE_IDS("data.employeeId"),
   LISTED_TERMINATION_IDS("data.terminationId"),
   JOB_TITLE_ID("data.id"),
   JOB_TITLE_TITLES("data.title"),
   JOB_TITLE_TITLE_BY_ID("data.find { it.id == %d }.title"),
   JOB_TITLE_DESCRIPTION_BY_TITLE("data.find { it.title == '%s' }.description"),
   SKILL_ID("data.id"),
   SKILL_NAME("data.name"),
   SKILL_DESCRIPTION("data.description"),
   SKILL_COUNT_BY_NAME("data.findAll { it.name == '%s' }.size()"),
   SKILL_DESCRIPTION_BY_NAME("data.find { it.name == '%s' }.description"),
   ERROR_STATUS("error.status"),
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
