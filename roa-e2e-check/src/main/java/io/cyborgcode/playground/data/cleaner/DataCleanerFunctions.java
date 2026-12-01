package io.cyborgcode.playground.data.cleaner;

import static io.cyborgcode.playground.base.Rings.RING_OF_SKILLS;

import io.cyborgcode.playground.data.creator.EmployeeFixture;
import io.cyborgcode.roa.framework.quest.SuperQuest;

/** Cleanup flows for resources owned by the active Quest. */
public final class DataCleanerFunctions {
   private DataCleanerFunctions() {}

   public static void cleanSkills(SuperQuest quest) {
      quest.use(RING_OF_SKILLS).cleanOwnedSkills();
   }

   public static void cleanDbSkills(SuperQuest quest) {
      quest.use(RING_OF_SKILLS).cleanOwnedDbSkills();
   }

   public static void cleanEmployees(SuperQuest quest) {
      EmployeeFixture.clean(quest);
   }
}
