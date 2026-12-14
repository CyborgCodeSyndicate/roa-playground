package io.cyborgcode.playground;

import static org.junit.jupiter.api.Assertions.assertTrue;

import io.cyborgcode.playground.data.test_data.Data;
import io.cyborgcode.roa.framework.util.PropertiesUtil;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** Temporary execution probe for the reusable workflow's Maven argument boundary. */
@Tag("workflow-properties")
class WorkflowPropertiesTest {
   @Test
   void systemPropertyOverridesTestDataAfterRoaInitialization() {
      PropertiesUtil.addSystemProperties();
      assertTrue("property override".equals(Data.testData().requiredMessage()),
            "The Maven property must override the test-data file after ROA initialization.");
   }

   @Test
   void individualSecretArrivesVerbatim() {
      String actual = System.getProperty("workflow.probe.secret");
      boolean mapped = "special".equals(System.getProperty("workflow.probe.mode"));
      String expected = "spaces ' \" \\ $HOME $(touch /tmp/roa-secret-args-injection) "
            + "`touch /tmp/roa-secret-args-injection` % = & ; *\nsecond line\n\n";
      assertTrue(mapped ? expected.equals(actual) : actual == null,
            "The individual secret must arrive as one exact argument, or remain absent when omitted.");
   }
}
