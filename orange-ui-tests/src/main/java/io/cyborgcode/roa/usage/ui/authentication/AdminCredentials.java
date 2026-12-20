package io.cyborgcode.roa.usage.ui.authentication;

import io.cyborgcode.roa.ui.authentication.LoginCredentials;
import io.cyborgcode.roa.usage.common.data.test_data.Data;

/**
 * Admin test account supplied by approved configuration.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public final class AdminCredentials implements LoginCredentials {
   @Override
   public String username() {
      return Data.testData().username();
   }

   @Override
   public String password() {
      return Data.testData().password();
   }
}
