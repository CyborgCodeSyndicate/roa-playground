package io.cyborgcode.playground.api.hooks;

import io.cyborgcode.roa.api.hooks.ApiHookFlow;
import io.cyborgcode.roa.api.service.RestService;
import org.apache.logging.log4j.util.TriConsumer;

import java.util.Map;

/**
 * Registry of API hooks for the OrangeHRM test suite, used with {@code @ApiHook} on a test class.
 *
 * <ul>
 *   <li>{@link #LOAD_SEED_EMPLOYEE} — logs in as the admin, looks up the seeded employee
 *       ({@code seed.employee.id}) and stores its {@code empNumber} under
 *       {@link Data#SEED_EMPLOYEE_NUMBER_KEY}, read in tests with
 *       {@code hookData(ApiHookFlows.Data.SEED_EMPLOYEE_NUMBER_KEY, Integer.class)}
 * </ul>
 *
 * <p>Hook arguments ({@code arguments} on the annotation) are code constants, such as a table name or a
 * storage key. Values that differ per environment, such as the seeded records, are read inside the hook
 * from the typed {@code Data.testData()} methods, never passed as arguments.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum ApiHookFlows implements ApiHookFlow<ApiHookFlows> {

   LOAD_SEED_EMPLOYEE((service, storage, args) -> ApiHookFunctions.loadSeedEmployee(service, storage)),
   VERIFY_SEED_EMPLOYEE_LISTED((service, storage, args) -> ApiHookFunctions.verifySeedEmployeeListed(service));

   public static final class Data {

      public static final String LOAD_SEED_EMPLOYEE = "LOAD_SEED_EMPLOYEE";
      public static final String VERIFY_SEED_EMPLOYEE_LISTED = "VERIFY_SEED_EMPLOYEE_LISTED";
      public static final String SEED_EMPLOYEE_NUMBER_KEY = "SEED_EMPLOYEE_NUMBER";

      private Data() {
      }

   }

   private final TriConsumer<RestService, Map<Object, Object>, String[]> flow;

   ApiHookFlows(final TriConsumer<RestService, Map<Object, Object>, String[]> flow) {
      this.flow = flow;
   }

   @Override
   public TriConsumer<RestService, Map<Object, Object>, String[]> flow() {
      return flow;
   }

   @Override
   public ApiHookFlows enumImpl() {
      return this;
   }

}
