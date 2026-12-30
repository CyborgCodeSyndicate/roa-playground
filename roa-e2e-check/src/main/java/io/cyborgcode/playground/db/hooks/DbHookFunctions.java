package io.cyborgcode.playground.db.hooks;

import io.cyborgcode.playground.data.creator.DataCreatorFunctions;
import io.cyborgcode.playground.db.queries.SkillQueries;
import io.cyborgcode.roa.db.service.DatabaseService;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Fixture ownership shared by the before and after database hooks. */
public final class DbHookFunctions {
   private DbHookFunctions() {}

   private static final Map<DatabaseService, String> OWNED = new ConcurrentHashMap<>();

   public static void create(DatabaseService db, Map<Object, Object> hookData, String[] args) {
      String name = DataCreatorFunctions.newSkill().getName();
      OWNED.put(db, name);
      db.query(SkillQueries.ADD.namedWithDescription(name, SkillDbHooks.FIXTURE_DESCRIPTION));
      if (db.query(SkillQueries.FIND.named(name)).getRows().size() != 1) {
         throw new IllegalStateException("The DB hook could not create its fixture.");
      }
      hookData.put(args[0], name);
   }

   public static void remove(DatabaseService db, Map<Object, Object> hookData, String[] args) {
      String name = OWNED.remove(db);
      if (name != null) {
         db.query(SkillQueries.REMOVE.named(name));
         if (!db.query(SkillQueries.FIND.named(name)).getRows().isEmpty()) {
            throw new IllegalStateException("The DB hook fixture survived cleanup.");
         }
      }
   }
}
