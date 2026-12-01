package io.cyborgcode.playground.api;

import static io.cyborgcode.roa.api.config.ApiConfigHolder.getApiConfig;

import io.cyborgcode.playground.api.dto.request.LoginDto;
import io.cyborgcode.playground.data.test_data.Data;
import io.cyborgcode.roa.api.core.Endpoint;
import io.restassured.http.ContentType;
import io.restassured.http.Method;
import io.restassured.specification.RequestSpecification;
import java.util.Map;

/** OrangeHRM login endpoints and CSRF-protected form submission. */
public enum AuthenticationEndpoints implements Endpoint<AuthenticationEndpoints> {
   LOGIN_FORM(Method.GET, "/auth/login"),
   VALIDATE_LOGIN(Method.POST, "/auth/validate");

   private final Method method;
   private final String path;

   AuthenticationEndpoints(Method method, String path) {
      this.method = method;
      this.path = path;
   }

   @Override
   public Method method() {
      return method;
   }

   @Override
   public String url() {
      return path;
   }

   @Override
   public AuthenticationEndpoints enumImpl() {
      return this;
   }

   @Override
   public String baseUrl() {
      return getApiConfig().baseUrl().replaceFirst("/api/v2/?$", "");
   }

   @Override
   public RequestSpecification defaultConfiguration() {
      RequestSpecification spec = Endpoint.super.defaultConfiguration().redirects().follow(false);
      if (!Data.testData().siteUsername().isBlank()) {
         spec.auth()
               .preemptive()
               .basic(Data.testData().siteUsername(), Data.testData().sitePassword());
      }
      return spec;
   }

   @Override
   public RequestSpecification prepareRequestSpec(Object body) {
      RequestSpecification spec =
            defaultConfiguration().basePath(url()).contentType(ContentType.URLENC);
      if (body != null) {
         LoginDto login = (LoginDto) body;
         spec.formParams(
               Map.of(
                     "_token",
                     login.getToken(),
                     "username",
                     login.getUsername(),
                     "password",
                     login.getPassword()));
      }
      return spec;
   }
}
