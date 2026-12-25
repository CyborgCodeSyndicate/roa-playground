package io.cyborgcode.roa.usage.common.data.cleaner;

import io.cyborgcode.roa.framework.quest.SuperQuest;
import io.cyborgcode.roa.usage.common.data.LocationStorageKey;
import io.cyborgcode.roa.usage.common.data.SkillStorageKey;
import io.cyborgcode.roa.usage.db.queries.LocationQueries;
import io.cyborgcode.roa.usage.db.queries.SkillQueries;
import io.cyborgcode.roa.usage.ui.model.LocationDraft;
import io.cyborgcode.roa.usage.ui.model.SkillDraft;
import java.util.List;

import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_DB;
import static io.cyborgcode.roa.usage.common.data.SkillStorageKey.CONTROL_CREATION;
import static io.cyborgcode.roa.usage.common.data.SkillStorageKey.CONTROL_ID;
import static io.cyborgcode.roa.usage.common.data.SkillStorageKey.ORIGINAL_CREATION;
import static io.cyborgcode.roa.usage.common.data.SkillStorageKey.ORIGINAL_ID;
import static io.cyborgcode.roa.usage.common.data.SkillStorageKey.SUBMISSION;
import static io.cyborgcode.roa.usage.db.assertions.SkillAssertions.rows;

/**
 * Removes invocation-owned fixtures using the database ring.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public final class DataCleanerFunctions {
   private DataCleanerFunctions() {
   }

   /** Removes verified identities and registered markers, including partially created fixtures. */
   public static void cleanOwnedSkills(SuperQuest quest) {
      for (SkillStorageKey key : List.of(ORIGINAL_ID, CONTROL_ID)) {
         Integer id = quest.getStorage().get(key, Integer.class);
         if (id != null) {
            quest
                  .use(RING_OF_DB)
                  .query(SkillQueries.DELETE_BY_ID.identified(id))
                  .queryAndValidate(SkillQueries.BY_ID.identified(id), rows(0));
         }
      }
      for (SkillStorageKey key : List.of(ORIGINAL_CREATION, CONTROL_CREATION, SUBMISSION)) {
         SkillDraft skill = quest.getStorage().get(key, SkillDraft.class);
         if (skill != null) {
            quest
                  .use(RING_OF_DB)
                  .query(SkillQueries.DELETE_OWNED.matching(skill.getName(), skill.getDescription()))
                  .queryAndValidate(SkillQueries.OWNED_REMAINDER.matching(skill.getName(), skill.getDescription()),
                        rows(0));
         }
      }
   }

   /** Removes captured location identities and names registered before creation in this quest. */
   public static void cleanOwnedLocations(SuperQuest quest) {
      for (LocationStorageKey key : LocationStorageKey.creationKeys()) {
         LocationDraft draft = quest.getStorage().get(key, LocationDraft.class);
         if (draft == null) {
            continue;
         }
         Integer id = quest.getStorage().get(key.identifierKey(), Integer.class);
         if (id != null) {
            quest
                  .use(RING_OF_DB)
                  .query(LocationQueries.DELETE_BY_ID.identified(id))
                  .queryAndValidate(LocationQueries.BY_ID.identified(id), rows(0));
         }
         quest
               .use(RING_OF_DB)
               .query(LocationQueries.DELETE_OWNED.named(draft.getName()))
               .queryAndValidate(LocationQueries.BY_NAME.named(draft.getName()), rows(0));
      }
   }
}
