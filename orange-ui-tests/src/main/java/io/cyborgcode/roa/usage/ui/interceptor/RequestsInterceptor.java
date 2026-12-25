package io.cyborgcode.roa.usage.ui.interceptor;

import io.cyborgcode.roa.ui.parameters.DataIntercept;

/**
 * Declares intercepted application requests.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum RequestsInterceptor implements DataIntercept<RequestsInterceptor> {

   SKILLS("/api/v2/admin/skills"),
   LOCATIONS("/api/v2/admin/locations");

   /**
    * Provides annotation-compatible names for the enclosing enum.
    *
    * @author Cyborg Code Syndicate 💍👨💻
    */
   public static final class Data {
      public static final String SKILLS = "SKILLS";
      public static final String LOCATIONS = "LOCATIONS";

      private Data() {
      }
   }

   private final String endpointSubString;

   RequestsInterceptor(final String endpointSubString) {
      this.endpointSubString = endpointSubString;
   }

   @Override
   public String getEndpointSubString() {
      return endpointSubString;
   }

   @Override
   public RequestsInterceptor enumImpl() {
      return this;
   }
}
