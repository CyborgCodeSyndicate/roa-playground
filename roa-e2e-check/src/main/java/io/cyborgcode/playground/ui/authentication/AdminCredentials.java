package io.cyborgcode.playground.ui.authentication;

import io.cyborgcode.playground.data.test_data.Data;
import io.cyborgcode.roa.api.authentication.Credentials;
import io.cyborgcode.roa.ui.authentication.LoginCredentials;

public final class AdminCredentials implements Credentials, LoginCredentials {
   @Override
   public String username() {
      return Data.testData().username();
   }

   @Override
   public String password() {
      return Data.testData().password();
   }
}
