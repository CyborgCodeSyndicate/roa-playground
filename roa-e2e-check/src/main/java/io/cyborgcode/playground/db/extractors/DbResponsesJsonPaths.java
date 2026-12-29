package io.cyborgcode.playground.db.extractors;

/** JSON paths for rows returned by OrangeHRM skill queries. */
public enum DbResponsesJsonPaths {
   NAME_PATH("$[0].name"),
   ID_PATH("$[0].id"),
   DESCRIPTION_PATH("$[0].description"),
   UPDATED_ROWS_PATH("$[0].updatedRows");

   private final String jsonPath;

   DbResponsesJsonPaths(String jsonPath) {
      this.jsonPath = jsonPath;
   }

   public String getJsonPath() {
      return jsonPath;
   }
}
