package io.cyborgcode.playground.api.extractors;

public enum ApiResponsesJsonPaths {
   ID("data.id"),
   NAME("data.name"),
   DESCRIPTION("data.description"),
   ITEMS("data"),
   ITEM_IDS("data.id"),
   ITEM_NAMES("data.name"),
   ITEM_DESCRIPTIONS("data.description"),
   ITEM_EMPLOYEE_NUMBERS("data.empNumber"),
   TOTAL("meta.total"),
   PASSWORD_STRENGTH("meta.strength"),
   COUNT("data.count"),
   ERROR("error"),
   ERROR_MESSAGE("error.message"),
   EMPLOYEE_ID_FILTER("meta.employeeId");

   private final String expression;

   ApiResponsesJsonPaths(String expression) {
      this.expression = expression;
   }

   public String getJsonPath() {
      return expression;
   }
}
