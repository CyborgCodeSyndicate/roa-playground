package io.cyborgcode.roa.usage.api.authentication;

import io.cyborgcode.roa.usage.common.data.test_data.Data;
import io.cyborgcode.roa.api.authentication.Credentials;

/**
 * Admin credentials for {@code @AuthenticateViaApi(credentials = AdminAuth.class, type = AppAuth.class)}.
 *
 * <p>The username and password come from {@link Data#testData()} ({@code username} and
 * {@code password} in {@code test_data-<env>.properties}), the same admin the UI tests log in with.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public class AdminAuth implements Credentials {

   @Override
   public String username() {
      return Data.testData().username();
   }

   @Override
   public String password() {
      return Data.testData().password();
   }

}
