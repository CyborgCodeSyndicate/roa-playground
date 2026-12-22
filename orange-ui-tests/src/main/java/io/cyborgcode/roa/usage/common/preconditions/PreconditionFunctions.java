package io.cyborgcode.roa.usage.common.preconditions;

import io.cyborgcode.roa.framework.quest.SuperQuest;
import io.cyborgcode.roa.usage.ui.model.SkillScenario;

import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_SKILLS;
import static io.cyborgcode.roa.usage.common.data.SkillStorageKey.CONTROL_CREATION;
import static io.cyborgcode.roa.usage.common.data.SkillStorageKey.CONTROL_ID;
import static io.cyborgcode.roa.usage.common.data.SkillStorageKey.ORIGINAL_CREATION;
import static io.cyborgcode.roa.usage.common.data.SkillStorageKey.ORIGINAL_ID;

/**
 * Prepares the invocation-owned Skills fixtures for journeys.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public final class PreconditionFunctions {
   private PreconditionFunctions() {
   }

   /** Registers ownership before preparing the requested fixtures. */
   public static void prepare(SuperQuest quest, SkillScenario scenario,
                              boolean control, boolean original) {
      var skills = quest
            .use(RING_OF_SKILLS);
      if (original) {
         skills.prepare(scenario.original(), ORIGINAL_CREATION, ORIGINAL_ID);
      }
      if (control) {
         skills.prepare(scenario.control(), CONTROL_CREATION, CONTROL_ID);
      }
   }
}
