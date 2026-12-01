package io.cyborgcode.playground.db.hooks;

import io.cyborgcode.roa.db.hooks.DbHookFlow;
import io.cyborgcode.roa.db.service.DatabaseService;
import java.util.Map;
import org.apache.logging.log4j.util.TriConsumer;

public enum SkillDbHooks implements DbHookFlow<SkillDbHooks> {
   SEED,
   CLEAN;

   public static final String FIXTURE_KEY = "db-skill";
   public static final String FIXTURE_DESCRIPTION = "Owned by the database hook.";

   public static final class Data {
      public static final String SEED = "SEED";
      public static final String CLEAN = "CLEAN";

      private Data() {}
   }

   @Override
   public TriConsumer<DatabaseService, Map<Object, Object>, String[]> flow() {
      return this == SEED ? DbHookFunctions::create : DbHookFunctions::remove;
   }

   @Override
   public SkillDbHooks enumImpl() {
      return this;
   }
}
