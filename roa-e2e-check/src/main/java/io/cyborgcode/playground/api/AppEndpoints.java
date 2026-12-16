package io.cyborgcode.playground.api;

import io.cyborgcode.playground.api.authentication.AppAuth;
import io.cyborgcode.playground.ui.authentication.SiteAuthentication;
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
 *   <li>{@link #GET_PERSONAL_DETAILS} / {@link #UPDATE_PERSONAL_DETAILS} — personal details of the
 *       employee in path parameter {@code empNumber}
 *   <li>{@link #GET_JOB_TITLES} — lists job titles ({@code limit=0} returns all of them)
 *   <li>{@link #CREATE_JOB_TITLE} — adds a job title
 *   <li>{@link #DELETE_JOB_TITLES} — deletes job titles, body {@code {"ids": [id, ...]}}
 *   <li>{@link #SEARCH_SYSTEM_USERS} — lists system users, filtered with query parameter {@code username}
 *   <li>{@link #CREATE_SYSTEM_USER} — adds a system user for an employee
 *   <li>{@link #DELETE_SYSTEM_USERS} — deletes system users, body {@code {"ids": [id, ...]}}
 *   <li>{@link #GET_SKILLS} — lists skills ({@code limit=0} returns all of them)
 *   <li>{@link #CREATE_SKILL} — adds a skill, response {@code data.id}
 *   <li>{@link #GET_SKILL} / {@link #UPDATE_SKILL} — the skill in path parameter {@code id}; the update
 *       body carries the name and the description
 *   <li>{@link #DELETE_SKILLS} — deletes skills, body {@code {"ids": [id, ...]}}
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
   GET_PERSONAL_DETAILS(Method.GET, "/pim/employees/{empNumber}/personal-details"),
   UPDATE_PERSONAL_DETAILS(Method.PUT, "/pim/employees/{empNumber}/personal-details"),
   GET_JOB_TITLES(Method.GET, "/admin/job-titles"),
   CREATE_JOB_TITLE(Method.POST, "/admin/job-titles"),
   DELETE_JOB_TITLES(Method.DELETE, "/admin/job-titles"),
   SEARCH_SYSTEM_USERS(Method.GET, "/admin/users"),
   CREATE_SYSTEM_USER(Method.POST, "/admin/users"),
   DELETE_SYSTEM_USERS(Method.DELETE, "/admin/users"),
   GET_SKILLS(Method.GET, "/admin/skills"),
   CREATE_SKILL(Method.POST, "/admin/skills"),
   GET_SKILL(Method.GET, "/admin/skills/{id}"),
   UPDATE_SKILL(Method.PUT, "/admin/skills/{id}"),
   DELETE_SKILLS(Method.DELETE, "/admin/skills");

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
