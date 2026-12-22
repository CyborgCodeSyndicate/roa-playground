package io.cyborgcode.roa.usage.db.queries;

import io.cyborgcode.roa.db.query.DbQuery;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

/**
 * Bounded Skills reads and writes restricted to invocation-owned markers.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum SkillQueries implements DbQuery<SkillQueries> {
   BY_NAME("SELECT id, name, description FROM ohrm_skill WHERE name = UNHEX('{name}') LIMIT 2"),
   BY_ID("SELECT id, name, description FROM ohrm_skill WHERE id = {id} LIMIT 2"),
   BY_DESCRIPTION("SELECT id FROM ohrm_skill WHERE description = UNHEX('{description}') LIMIT 2"),
   INSERT_SKILL("INSERT INTO ohrm_skill (name, description) VALUES (UNHEX('{name}'), UNHEX('{description}'))"),
   DELETE_BY_ID("DELETE FROM ohrm_skill WHERE id = {id}"),
   DELETE_OWNED("DELETE FROM ohrm_skill WHERE (UNHEX('{name}') <> '' AND name = UNHEX('{name}')) "
         + "OR description = UNHEX('{description}')"),
   OWNED_REMAINDER("SELECT id FROM ohrm_skill WHERE (UNHEX('{name}') <> '' AND name = UNHEX('{name}')) "
         + "OR description = UNHEX('{description}') LIMIT 2");

   private final String sql;

   SkillQueries(String sql) {
      this.sql = sql;
   }

   @Override
   public String query() {
      return sql;
   }

   @Override
   public SkillQueries enumImpl() {
      return this;
   }

   // ROA parameters substitute text; hex encoding prevents the value becoming SQL syntax.
   /** Binds the skill name to the query. */
   public DbQuery<SkillQueries> named(String name) {
      return withParam("name", hex(name));
   }

   /** Binds the description to the query. */
   public DbQuery<SkillQueries> described(String description) {
      return withParam("description", hex(description));
   }

   /** Binds the skill identifier to the query. */
   public DbQuery<SkillQueries> identified(int id) {
      if (id <= 0) {
         throw new IllegalArgumentException("Skill identifier must be positive");
      }
      return withParam("id", id);
   }

   /** Binds the name and description to the query. */
   public DbQuery<SkillQueries> matching(String name, String description) {
      return named(name).withParam("description", hex(description));
   }

   private static String hex(String value) {
      return HexFormat.of().formatHex(value.getBytes(StandardCharsets.UTF_8));
   }
}
