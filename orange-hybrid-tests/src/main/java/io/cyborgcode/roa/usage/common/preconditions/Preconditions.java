package io.cyborgcode.roa.usage.common.preconditions;

import io.cyborgcode.roa.usage.api.dto.request.CreateJobTitleDto;
import io.cyborgcode.roa.framework.annotation.Journey;
import io.cyborgcode.roa.framework.parameters.PreQuestJourney;
import io.cyborgcode.roa.framework.quest.SuperQuest;
import io.cyborgcode.roa.usage.ui.model.Employee;

import java.util.function.BiConsumer;

import static io.cyborgcode.roa.usage.common.preconditions.PreconditionFunctions.createEmployee;
import static io.cyborgcode.roa.usage.common.preconditions.PreconditionFunctions.createJobTitleViaApi;
import static io.cyborgcode.roa.usage.common.preconditions.PreconditionFunctions.openLoginPage;

/**
 * Registry of reusable pre-test journeys for the OrangeHRM test suite.
 *
 * <p>Each enum constant represents a named precondition that can be referenced from {@link Journey}
 * annotations to set up required state before the test body runs. The underlying
 * {@link BiConsumer} receives the active {@link SuperQuest} and the journey data.
 *
 * <ul>
 *   <li>{@link #LOGIN_PAGE_PRECONDITION} — opens the login page in a browser without a session; needs no
 *       login and no data
 *   <li>{@link #EMPLOYEE_PRECONDITION} — adds the given employee through the UI and leaves the browser on
 *       its Personal Details page; needs a UI login
 *   <li>{@link #JOB_TITLE_API_PRECONDITION} — adds the given job title ({@code JOB_TITLE_REQUEST}) through
 *       the REST API; needs {@code @AuthenticateViaApi(credentials = AdminAuth.class, type = AppAuth.class)}
 * </ul>
 *
 * <p>The nested {@link Data} class provides string constants for annotation-based references.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum Preconditions implements PreQuestJourney<Preconditions> {

   LOGIN_PAGE_PRECONDITION((quest, objects) -> openLoginPage(quest)),
   EMPLOYEE_PRECONDITION((quest, objects) -> createEmployee(quest, (Employee) objects[0])),
   JOB_TITLE_API_PRECONDITION((quest, objects) -> createJobTitleViaApi(quest, (CreateJobTitleDto) objects[0]));

   public static final class Data {

      public static final String LOGIN_PAGE_PRECONDITION = "LOGIN_PAGE_PRECONDITION";
      public static final String EMPLOYEE_PRECONDITION = "EMPLOYEE_PRECONDITION";
      public static final String JOB_TITLE_API_PRECONDITION = "JOB_TITLE_API_PRECONDITION";

      private Data() {
      }

   }

   private final BiConsumer<SuperQuest, Object[]> function;

   Preconditions(final BiConsumer<SuperQuest, Object[]> function) {
      this.function = function;
   }

   @Override
   public BiConsumer<SuperQuest, Object[]> journey() {
      return function;
   }

   @Override
   public Preconditions enumImpl() {
      return this;
   }

}
