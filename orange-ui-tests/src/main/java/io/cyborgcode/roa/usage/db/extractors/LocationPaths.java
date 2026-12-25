package io.cyborgcode.roa.usage.db.extractors;

/**
 * MariaDB location result paths.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum LocationPaths {
   ID("$[0].id"),
   NAME("$[0].name"),
   COUNTRY("$[0].country_code"),
   CITY("$[0].city"),
   STATE("$[0].province"),
   ZIP("$[0].zip_code"),
   PHONE("$[0].phone"),
   FAX("$[0].fax"),
   ADDRESS("$[0].address"),
   NOTES("$[0].notes");

   private final String path;

   LocationPaths(String path) {
      this.path = path;
   }

   /** Returns the declared path. */
   public String path() {
      return path;
   }
}
