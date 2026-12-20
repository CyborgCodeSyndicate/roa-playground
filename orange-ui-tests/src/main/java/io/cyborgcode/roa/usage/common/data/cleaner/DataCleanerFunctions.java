package io.cyborgcode.roa.usage.common.data.cleaner;

import io.cyborgcode.roa.framework.quest.SuperQuest;
import io.cyborgcode.roa.usage.common.data.SkillFixtureScope;
import io.cyborgcode.roa.usage.db.queries.SkillQueries;
import java.util.List;

import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_DB;
import static io.cyborgcode.roa.usage.db.assertions.SkillAssertions.rows;

/**
 * Removes invocation-owned fixtures using the database ring.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public final class DataCleanerFunctions {
   private DataCleanerFunctions() {
   }

   /** Removes only owned Skills fixtures and releases the observation lease. */
   public static void cleanOwnedSkills(SuperQuest quest) {
      var scenario = SkillFixtureScope.owned(quest);
      if (scenario == null) {
         return;
      }
      try {
         for (var skill : List.of(scenario.original(), scenario.replacement(), scenario.control())) {
            quest
                  .use(RING_OF_DB)
                  .query(SkillQueries.DELETE_OWNED.matching(skill.getName(), skill.getDescription()))
                  .queryAndValidate(SkillQueries.OWNED_REMAINDER.matching(skill.getName(), skill.getDescription()),
                        rows(0));
         }
      } finally {
         SkillFixtureScope.release(quest);
      }
   }
}
