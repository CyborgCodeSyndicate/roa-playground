package io.cyborgcode.roa.usage.common.base;

import io.cyborgcode.roa.db.config.DatabaseConfiguration;
import io.cyborgcode.roa.db.config.DbConfig;
import org.junit.jupiter.api.extension.ConditionEvaluationResult;
import org.junit.jupiter.api.extension.ExecutionCondition;
import org.junit.jupiter.api.extension.ExtensionContext;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

import static io.cyborgcode.roa.db.config.DbConfigHolder.getDbConfig;
import static io.cyborgcode.roa.framework.util.PropertiesUtil.addSystemProperties;
import static org.junit.jupiter.api.extension.ConditionEvaluationResult.disabled;
import static org.junit.jupiter.api.extension.ConditionEvaluationResult.enabled;
import static org.junit.platform.commons.support.AnnotationSupport.isAnnotated;

/**
 * Decides whether tests annotated with {@link RequiresDatabase} run, by opening a connection before any
 * journey creates test data.
 *
 * <p>The outcome depends on why the connection fails:
 *
 * <ul>
 *   <li>no password given, or the database cannot be reached (tunnel closed) — the tests are skipped
 *   <li>the database answers but refuses the connection, such as on a wrong password — the tests fail,
 *       because skipping them would hide a setup mistake
 * </ul>
 *
 * <p>JUnit evaluates conditions before ROA is guaranteed to have loaded {@code system.properties}, which
 * names the database config file, so the condition loads it first.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
class DatabaseAvailableCondition implements ExecutionCondition {

   private static final String CONNECTION_FAILURE_STATE = "08";
   private static final String CONNECT_TIMEOUT_MILLIS = "5000";
   private static final String READ_TIMEOUT_MILLIS = "10000";

   @Override
   public ConditionEvaluationResult evaluateExecutionCondition(ExtensionContext context) {
      if (!isAnnotated(context.getElement(), RequiresDatabase.class)) {
         return enabled("No database required");
      }
      addSystemProperties();
      DbConfig config = getDbConfig();
      if (config.password() == null || config.password().isBlank()) {
         return disabled("Pass -Ddb.default.password and open the SSH tunnel to run the database tests");
      }
      return checkConnection(config);
   }

   private static ConditionEvaluationResult checkConnection(DbConfig config) {
      String url = connectionUrl(config);
      try (Connection ignored = config.type().driver().connect(url, connectionProperties(config))) {
         return enabled("Connected to " + url);
      } catch (SQLException e) {
         if (isUnreachable(e)) {
            return disabled(String.format("No database at %s, open the SSH tunnel to run the database tests", url));
         }
         throw new IllegalStateException(
               String.format("The database at %s refused the connection, check -Ddb.default.password", url), e);
      }
   }

   private static boolean isUnreachable(SQLException exception) {
      return exception.getSQLState() != null && exception.getSQLState().startsWith(CONNECTION_FAILURE_STATE);
   }

   private static String connectionUrl(DbConfig config) {
      if (config.fullConnectionString() != null) {
         return config.fullConnectionString();
      }
      return DatabaseConfiguration.builder()
            .dbType(config.type())
            .host(config.host())
            .port(config.port())
            .database(config.name())
            .build()
            .buildUrlKey();
   }

   private static Properties connectionProperties(DbConfig config) {
      Properties properties = new Properties();
      properties.setProperty("user", config.username());
      properties.setProperty("password", config.password());
      properties.setProperty("connectTimeout", CONNECT_TIMEOUT_MILLIS);
      properties.setProperty("socketTimeout", READ_TIMEOUT_MILLIS);
      return properties;
   }

}
