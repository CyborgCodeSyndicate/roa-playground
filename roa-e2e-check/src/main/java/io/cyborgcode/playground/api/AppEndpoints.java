package io.cyborgcode.playground.api;

import static io.restassured.http.Method.DELETE;
import static io.restassured.http.Method.GET;
import static io.restassured.http.Method.POST;
import static io.restassured.http.Method.PUT;

import io.cyborgcode.playground.data.test_data.Data;
import io.cyborgcode.roa.api.core.Endpoint;
import io.restassured.http.ContentType;
import io.restassured.http.Method;
import io.restassured.specification.RequestSpecification;
import java.util.List;
import java.util.Map;

public enum AppEndpoints implements Endpoint<AppEndpoints> {
   LIST_SKILLS(GET, "/admin/skills"),
   CREATE_SKILL(POST, "/admin/skills"),
   GET_SKILL(GET, "/admin/skills/{id}"),
   UPDATE_SKILL(PUT, "/admin/skills/{id}"),
   DELETE_SKILLS(DELETE, "/admin/skills"),
   EMPLOYEE_COUNT(GET, "/pim/employees/count"),
   LIST_EMPLOYEES(GET, "/pim/employees"),
   CREATE_EMPLOYEE(POST, "/pim/employees"),
   DELETE_EMPLOYEES(DELETE, "/pim/employees"),
   VALIDATE_PASSWORD(POST, "/auth/public/validation/password");

   public static final String ID = "id";
   public static final String LIMIT = "limit";
   public static final String OFFSET = "offset";
   public static final String EMPLOYEE_ID = "employeeId";
   public static final String NAME_FILTER = "name";
   public static final String CONTENT_TYPE = "Content-Type";
   public static final String ACCEPT_LANGUAGE = "Accept-Language";

   private final Method method;
   private final String url;

   AppEndpoints(Method method, String url) {
      this.method = method;
      this.url = url;
   }

   @Override
   public Method method() {
      return method;
   }

   @Override
   public String url() {
      return url;
   }

   @Override
   public AppEndpoints enumImpl() {
      return this;
   }

   @Override
   public Map<String, List<String>> headers() {
      return Map.of("Accept", List.of(ContentType.JSON.toString()));
   }

   @Override
   public RequestSpecification defaultConfiguration() {
      RequestSpecification spec =
            Endpoint.super
                  .defaultConfiguration()
                  .contentType(ContentType.JSON)
                  .redirects()
                  .follow(false);
      if (!Data.testData().siteUsername().isBlank()) {
         spec.auth()
               .preemptive()
               .basic(Data.testData().siteUsername(), Data.testData().sitePassword());
      }
      return spec;
   }
}
