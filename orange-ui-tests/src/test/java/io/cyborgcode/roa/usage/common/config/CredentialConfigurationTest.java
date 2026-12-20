package io.cyborgcode.roa.usage.common.config;

import io.qameta.allure.Description;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.platform.engine.discovery.DiscoverySelectors;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Local configuration regression tests; no application, browser or database access.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public class CredentialConfigurationTest {

   private static final int PROBE_TIMEOUT_SECONDS = 30;

   @ParameterizedTest(name = "{0}")
   @ValueSource(strings = {"environment", "canonical-overrides", "property-overrides", "resource-overrides",
      "partial-override", "missing-user", "missing-password", "blank-user", "blank-password",
      "blank-canonical", "blank-property", "repeat", "masking"})
   @Description("The requested credential mapping, precedence and failure contract holds in an isolated dummy JVM.")
   void credentialResolution_matchesContract(String scenario, @TempDir Path directory) throws Exception {
      var java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
      var classpath = System.getProperty("surefire.test.class.path", System.getProperty("java.class.path"));
      var output = directory.resolve("probe.log");
      var builder = new ProcessBuilder(java, "-Xmx128m", "-cp", classpath,
            CredentialResolutionProbe.class.getName(), scenario);
      builder.directory(directory.toFile());
      builder.redirectErrorStream(true).redirectOutput(output.toFile());
      builder.environment().clear();
      var systemRoot = System.getenv("SystemRoot");
      if (systemRoot != null) {
         builder.environment().put("SystemRoot", systemRoot);
      }
      for (var variable : List.of("SITE_USER", "SITE_PASSWORD", "ADMIN_USER", "ADMIN_PASSWORD",
            "SUPERVISOR_USER", "SUPERVISOR_PASSWORD", "EMP1_USER", "EMP1_PASSWORD", "EMP2_USER",
            "EMP2_PASSWORD", "DB_USER", "DB_PASSWORD")) {
         builder.environment().put("ORANGEHRM_" + variable, "credential-probe-" + variable + "-$:@= value");
      }
      configureMissingInputs(builder, scenario);
      var process = builder.start();
      try {
         assertTrue(process.waitFor(PROBE_TIMEOUT_SECONDS, TimeUnit.SECONDS), "Credential probe timed out");
         var capturedOutput = Files.readString(output);
         assertFalse(capturedOutput.contains("credential-probe-"), "Credential probe exposed a dummy value");
         assertEquals(0, process.exitValue(), "Credential probe failed for " + scenario);
         if ("masking".equals(scenario)) {
            try (var artifacts = Files.walk(directory)) {
               for (var artifact : artifacts.filter(Files::isRegularFile).toList()) {
                  var text = Files.readString(artifact);
                  for (var name : List.of("SITE_PASSWORD", "ADMIN_PASSWORD", "SUPERVISOR_PASSWORD",
                        "EMP1_PASSWORD", "EMP2_PASSWORD", "DB_PASSWORD")) {
                     assertFalse(text.contains("credential-probe-" + name),
                           "Framework artifact exposed a dummy password");
                  }
               }
            }
         }
      } finally {
         if (process.isAlive()) {
            process.destroyForcibly().waitFor();
         }
      }
   }

   private static void configureMissingInputs(ProcessBuilder builder, String scenario) {
      switch (scenario) {
         case "missing-user" -> builder.environment().remove("ORANGEHRM_DB_USER");
         case "missing-password", "partial-override" -> builder.environment().remove("ORANGEHRM_DB_PASSWORD");
         case "blank-user" -> builder.environment().put("ORANGEHRM_DB_USER", " ");
         case "blank-password" -> builder.environment().put("ORANGEHRM_DB_PASSWORD", " ");
         case "property-overrides", "resource-overrides" -> {
            builder.environment().remove("ORANGEHRM_DB_USER");
            builder.environment().remove("ORANGEHRM_DB_PASSWORD");
         }
         default -> { /* Other cases use all twelve dummy inputs. */ }
      }
   }

   /**
    * Runs the same tests through the JUnit launcher without Maven or Surefire.
    */
   public static void main(String[] arguments) throws Exception {
      var summary = new SummaryGeneratingListener();
      var request = LauncherDiscoveryRequestBuilder.request()
            .selectors(DiscoverySelectors.selectClass(CredentialConfigurationTest.class)).build();
      try (var session = LauncherFactory.openSession()) {
         session.getLauncher().execute(request, summary);
      }
      var result = summary.getSummary();
      if (result.getTestsSucceededCount() == 0 || result.getTotalFailureCount() != 0
            || result.getTestsSkippedCount() != 0) {
         throw new IllegalStateException("Direct JUnit credential checks failed; no credential values are reported.");
      }
      Files.writeString(Path.of(arguments[0]), "Direct JUnit: " + result.getTestsSucceededCount()
            + " passed, 0 failed, 0 skipped\n");
   }
}
