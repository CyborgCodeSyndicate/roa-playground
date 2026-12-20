package io.cyborgcode.roa.usage.common.config;

import io.cyborgcode.roa.db.config.DbConfig;
import java.io.IOException;
import java.util.Properties;
import org.aeonbits.owner.ConfigCache;
import org.junit.platform.launcher.LauncherSession;
import org.junit.platform.launcher.LauncherSessionListener;

/**
 * Supplies ROA's DB placeholder inputs before JUnit discovers test classes.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public final class DatabaseCredentialsListener implements LauncherSessionListener {

   @Override
   public void launcherSessionOpened(LauncherSession session) {
      var defaults = loadProperties("system.properties");
      var configurationFile = System.getProperty("db.config.file", defaults.getProperty("db.config.file"));
      if (configurationFile == null || configurationFile.isBlank()) {
         throw new IllegalStateException("Set db.config.file to the classpath DB configuration name.");
      }
      var configuration = loadProperties(configurationFile + ".properties");
      var bindings = new Properties();
      addBinding(configuration, bindings, "db.default.username", "ORANGEHRM_DB_USER");
      addBinding(configuration, bindings, "db.default.password", "ORANGEHRM_DB_PASSWORD");
      // Validate both inputs before publishing either; explicit JVM inputs always win.
      defaults.forEach((key, value) -> System.getProperties().putIfAbsent(key, value));
      // Keep environment secrets out of failed-suite JVM-property exports.
      ConfigCache.getOrCreate(DbConfig.class, bindings);
   }

   private static void addBinding(Properties configuration, Properties bindings,
                                  String property, String variable) {
      var configuredValue = System.getProperty(property, configuration.getProperty(property));
      if (configuredValue == null || configuredValue.isBlank()) {
         throw new IllegalStateException("Missing DB credential property " + property
               + ". Configure it in the selected DB resource or as a Java system property.");
      }
      if (!configuredValue.contains("${" + variable + "}")) {
         return;
      }
      var value = System.getProperty(variable, System.getenv(variable));
      if (value == null || value.isBlank() || value.contains("${" + variable + "}")) {
         throw new IllegalStateException("Missing or blank " + variable + " required by " + property
               + ". Set the environment variable and restart IntelliJ/your terminal,"
               + " or supply an explicit Java system property for " + property + ".");
      }
      bindings.setProperty(variable, value);
   }

   private static Properties loadProperties(String resource) {
      var properties = new Properties();
      try (var input = DatabaseCredentialsListener.class.getClassLoader().getResourceAsStream(resource)) {
         if (input == null) {
            throw new IllegalStateException("Missing classpath configuration resource: " + resource);
         }
         properties.load(input);
         return properties;
      } catch (IOException exception) {
         throw new IllegalStateException("Cannot read classpath configuration resource: " + resource, exception);
      }
   }
}
