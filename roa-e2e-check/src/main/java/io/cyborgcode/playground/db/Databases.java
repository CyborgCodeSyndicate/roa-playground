package io.cyborgcode.playground.db;

import com.mysql.cj.jdbc.Driver;
import io.cyborgcode.roa.db.config.DbType;

import java.sql.SQLException;

/**
 * Registry of supported database types for the OrangeHRM test framework.
 *
 * <p>Each enum constant represents a JDBC driver and connection protocol that ROA database
 * testing uses to connect ({@code db.default.type} in {@code config-*.properties} names the
 * constant). OrangeHRM OS stores its data in MySQL (or MariaDB, which accepts the same driver).
 *
 * <ul>
 *   <li>{@link #MYSQL} — the OrangeHRM application database
 * </ul>
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum Databases implements DbType<Databases> {
   MYSQL(createMySqlDriver(), "jdbc:mysql");

   private final java.sql.Driver driver;
   private final String protocol;

   Databases(final java.sql.Driver driver, final String protocol) {
      this.driver = driver;
      this.protocol = protocol;
   }

   @Override
   public java.sql.Driver driver() {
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

   private static java.sql.Driver createMySqlDriver() {
      try {
         return new Driver();
      } catch (SQLException e) {
         throw new IllegalStateException("MySQL JDBC driver could not be created", e);
      }
   }

}
