package io.cyborgcode.roa.usage.api;

import io.cyborgcode.roa.usage.api.authentication.AppAuth;
import io.cyborgcode.roa.usage.ui.authentication.SiteAuthentication;
import io.cyborgcode.roa.api.core.Endpoint;
import io.restassured.http.ContentType;
import io.restassured.http.Method;
import io.restassured.specification.RequestSpecification;

import java.util.List;
import java.util.Map;

import static io.cyborgcode.roa.ui.config.UiConfigHolder.getUiConfig;
import static org.apache.http.HttpHeaders.AUTHORIZATION;

/**
 * Registry of OrangeHRM endpoints.
 *
 * <p>With a site login, every request carries the HTTP Basic header of the {@link SiteAuthentication}. REST endpoints live under
 * {@code api.base.url} ({@code /api/v2}) and also need the session of a logged-in user: either the
 * one {@link AppAuth} opens ({@code @AuthenticateViaApi}) or, in UI tests, the browser's session passed
 * with {@code withHeader(Headers.COOKIE, SessionCookie.getSessionCookie())}.
 *
 * <p>Login form endpoints ({@link #LOGIN_PAGE}, {@link #VALIDATE_LOGIN}) are web pages under
 * {@code ui.base.url}; they send a form instead of JSON and do not follow the redirect after login, so
 * {@link AppAuth} can read the session cookie from it.
 *
 * <ul>
 *   <li>{@link #LOGIN_PAGE} — login page; sets a session cookie and holds the form's CSRF token
 *   <li>{@link #VALIDATE_LOGIN} — submits the login form ({@code _token}, {@code username}, {@code password})
 *   <li>{@link #SEARCH_EMPLOYEES} — lists employees, filtered with query parameter {@code nameOrId}
 *   <li>{@link #CREATE_EMPLOYEE} — adds an employee, response {@code data.empNumber}
 *   <li>{@link #DELETE_EMPLOYEES} — deletes employees, body {@code {"ids": [empNumber, ...]}}
 *   <li>{@link #GET_JOB_TITLES} — lists job titles ({@code limit=0} returns all of them)
 *   <li>{@link #CREATE_JOB_TITLE} — adds a job title
 *   <li>{@link #DELETE_JOB_TITLES} — deletes job titles, body {@code {"ids": [id, ...]}}
 * </ul>
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum AppEndpoints implements Endpoint<AppEndpoints> {

   LOGIN_PAGE(Method.GET, "/auth/login", Target.LOGIN_FORM),
   VALIDATE_LOGIN(Method.POST, "/auth/validate", Target.LOGIN_FORM),
   SEARCH_EMPLOYEES(Method.GET, "/pim/employees"),
   CREATE_EMPLOYEE(Method.POST, "/pim/employees"),
   DELETE_EMPLOYEES(Method.DELETE, "/pim/employees"),
   GET_JOB_TITLES(Method.GET, "/admin/job-titles"),
   CREATE_JOB_TITLE(Method.POST, "/admin/job-titles"),
   DELETE_JOB_TITLES(Method.DELETE, "/admin/job-titles");

   private final Method method;
   private final String url;
   private final Target target;

   AppEndpoints(final Method method, final String url) {
      this(method, url, Target.REST_API);
   }

   AppEndpoints(final Method method, final String url, final Target target) {
      this.method = method;
      this.url = url;
      this.target = target;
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
   public String baseUrl() {
      if (target == Target.LOGIN_FORM) {
         return getUiConfig().baseUrl();
      }
      return Endpoint.super.baseUrl();
   }

   @Override
   public Map<String, List<String>> headers() {
      return SiteAuthentication.isProtected()
            ? Map.of(AUTHORIZATION, List.of(SiteAuthentication.authorizationHeader()))
            : Map.of();
   }

   @Override
   public RequestSpecification defaultConfiguration() {
      RequestSpecification spec = Endpoint.super.defaultConfiguration();
      if (target == Target.LOGIN_FORM) {
         spec.contentType(ContentType.URLENC).accept(ContentType.HTML).redirects().follow(false);
      }
      return spec;
   }

   private enum Target {
      REST_API,
      LOGIN_FORM
   }

}
