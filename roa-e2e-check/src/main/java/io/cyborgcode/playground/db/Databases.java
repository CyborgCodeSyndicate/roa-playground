package io.cyborgcode.playground.db;

import io.cyborgcode.roa.db.config.DbType;
import java.sql.Driver;

/**
 * Registry of supported database types for the OrangeHRM test framework.
 *
 * <p>Each enum constant represents a JDBC driver and connection protocol that ROA database
 * testing uses to connect ({@code db.default.type} in {@code config-*.properties} names the
 * constant). The OrangeHRM test server stores its data in MariaDB.
 *
 * <ul>
 *   <li>{@link #MARIADB} — the OrangeHRM application database
 * </ul>
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum Databases implements DbType<Databases> {
   MARIADB(new org.mariadb.jdbc.Driver(), "jdbc:mariadb");

   private final Driver driver;
   private final String protocol;

   Databases(final Driver driver, final String protocol) {
      this.driver = driver;
      this.protocol = protocol;
   }

   @Override
   public Driver driver() {
      return driver;
   }

   @Override
   public String protocol() {
      return protocol;
   }

   @Override
   public Databases enumImpl() {
      return this;
   }

}
