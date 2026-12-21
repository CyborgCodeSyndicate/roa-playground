package io.cyborgcode.roa.usage.ui.authentication;

import io.cyborgcode.roa.ui.authentication.LoginCredentials;
import io.cyborgcode.roa.usage.common.data.test_data.Data;

/**
 * Provides the OrangeHRM administrator credentials.
 *
 * <p>This class implements {@link LoginCredentials} to supply credentials to ROA
 * {@code @AuthenticateViaUi}, which logs in before the test body runs. Values come from
 * {@link Data#testData()}, so they can be changed per environment or overridden with system
 * properties.
 *
 * <pre>{@code
 * @Test
 * @AuthenticateViaUi(credentials = AdminCredentials.class, type = AppUiLogin.class)
 * void myTest(Quest quest) {
 *     // Test starts on the Dashboard, logged in as Admin
 * }
 * }</pre>
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public class AdminCredentials implements LoginCredentials {

   @Override
   public String username() {
      return Data.testData().username();
   }

   @Override
   public String password() {
      return Data.testData().password();
   }

}
