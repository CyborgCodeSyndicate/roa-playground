package io.cyborgcode.playground.api.hooks;

import io.cyborgcode.roa.api.hooks.ApiHookFlow;
import io.cyborgcode.roa.api.service.RestService;
import java.util.Map;
import org.apache.logging.log4j.util.TriConsumer;

public enum OrangeApiHooks implements ApiHookFlow<OrangeApiHooks> {
   CHECK_EMPLOYEE_SERVICE;

   public static final String BASELINE = "employee-count";

   public static final class Data {
      public static final String CHECK_EMPLOYEE_SERVICE = "CHECK_EMPLOYEE_SERVICE";

      private Data() {}
   }

   @Override
   public TriConsumer<RestService, Map<Object, Object>, String[]> flow() {
      return ApiHookFunctions::checkEmployeeService;
   }

   @Override
   public OrangeApiHooks enumImpl() {
      return this;
   }
}
