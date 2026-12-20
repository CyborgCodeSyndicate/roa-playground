package io.cyborgcode.roa.usage.db.extractors;

/**
 * Result paths for the MariaDB Skills contract.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum SkillPaths {
   ID("$[0].id"),
   NAME("$[0].name"),
   DESCRIPTION("$[0].description"),
   RECORDS("$");

   private final String path;

   SkillPaths(String path) {
      this.path = path;
   }

   /** Returns the declared path. */
   public String path() {
      return path;
   }
}
