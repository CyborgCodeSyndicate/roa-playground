package io.cyborgcode.roa.usage.db.queries;

import io.cyborgcode.roa.db.query.DbQuery;
import io.cyborgcode.roa.usage.ui.model.LocationDraft;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

/**
 * Location queries scoped to invocation-owned records.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum LocationQueries implements DbQuery<LocationQueries> {
   BY_NAME("SELECT id, name, country_code, city, province, zip_code, phone, fax, address, notes "
         + "FROM ohrm_location WHERE name = UNHEX('{name}') LIMIT 2"),
   BY_ID("SELECT id, name, country_code, city, province, zip_code, phone, fax, address, notes "
         + "FROM ohrm_location WHERE id = {id} LIMIT 2"),
   INSERT_LOCATION("INSERT INTO ohrm_location "
         + "(name, country_code, city, province, zip_code, phone, fax, address, notes) "
         + "VALUES (UNHEX('{name}'), UNHEX('{country}'), UNHEX('{city}'), UNHEX('{state}'), UNHEX('{zip}'), "
         + "UNHEX('{phone}'), UNHEX('{fax}'), UNHEX('{address}'), UNHEX('{notes}'))"),
   DELETE_BY_ID("DELETE FROM ohrm_location WHERE id = {id}"),
   DELETE_OWNED("DELETE FROM ohrm_location WHERE name = UNHEX('{name}')");

   private final String sql;

   LocationQueries(String sql) {
      this.sql = sql;
   }

   @Override
   public String query() {
      return sql;
   }

   @Override
   public LocationQueries enumImpl() {
      return this;
   }

   /** Binds a scenario-owned location name. */
   public DbQuery<LocationQueries> named(String name) {
      if (!name.matches("SCRUM3-[a-f0-9]{12}-[A-D]")) {
         throw new IllegalArgumentException("Location name is not an owned fixture marker");
      }
      return withParam("name", hex(name));
   }

   /** Binds the captured location id. */
   public DbQuery<LocationQueries> identified(int id) {
      if (id <= 0) {
         throw new IllegalArgumentException("Location identifier must be positive");
      }
      return withParam("id", id);
   }

   /** Binds the complete fixture values. */
   public DbQuery<LocationQueries> matching(LocationDraft location) {
      return named(location.getName()).withParam("country", hex(location.countryCode()))
            .withParam("city", hex(location.getCity())).withParam("state", hex(location.getState()))
            .withParam("zip", hex(location.getZip())).withParam("phone", hex(location.getPhone()))
            .withParam("fax", hex(location.getFax())).withParam("address", hex(location.getAddress()))
            .withParam("notes", hex(location.getNotes()));
   }

   private static String hex(String value) {
      return HexFormat.of().formatHex(value.getBytes(StandardCharsets.UTF_8));
   }
}
