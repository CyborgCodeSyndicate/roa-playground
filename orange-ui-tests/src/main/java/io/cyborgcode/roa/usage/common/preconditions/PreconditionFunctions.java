package io.cyborgcode.roa.usage.common.preconditions;

import io.cyborgcode.roa.framework.quest.SuperQuest;
import io.cyborgcode.roa.usage.ui.model.LocationScenario;
import io.cyborgcode.roa.usage.ui.model.SkillScenario;

import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_LOCATIONS;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_SKILLS;
import static io.cyborgcode.roa.usage.common.data.LocationStorageKey.A_CREATION;
import static io.cyborgcode.roa.usage.common.data.LocationStorageKey.B_CREATION;
import static io.cyborgcode.roa.usage.common.data.LocationStorageKey.C_CREATION;
import static io.cyborgcode.roa.usage.common.data.LocationStorageKey.D_CREATION;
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

   /** Prepares only the locations needed by the scenario. */
   public static void prepareLocations(SuperQuest quest, LocationScenario scenario, boolean a, boolean all) {
      var locations = quest
            .use(RING_OF_LOCATIONS);
      if (all) {
         locations
               .prepare(scenario.a(), A_CREATION)
               .prepare(scenario.b(), B_CREATION)
               .prepare(scenario.c(), C_CREATION)
               .prepare(scenario.d(), D_CREATION);
      } else if (a) {
         locations.prepare(scenario.a(), A_CREATION);
      } else {
         locations.prepare(scenario.b(), B_CREATION);
      }
   }
}
