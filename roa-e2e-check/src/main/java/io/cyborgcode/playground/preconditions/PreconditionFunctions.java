package io.cyborgcode.playground.preconditions;

import static io.cyborgcode.playground.base.Rings.RING_OF_SKILLS;
import static io.cyborgcode.roa.framework.storage.StorageKeysTest.PRE_ARGUMENTS;

import io.cyborgcode.playground.data.creator.DataCreator;
import io.cyborgcode.playground.data.creator.DataCreatorFunctions;
import io.cyborgcode.playground.data.creator.EmployeeFixture;
import io.cyborgcode.playground.data.creator.EmployeePair;
import io.cyborgcode.playground.ui.model.SkillDraft;
import io.cyborgcode.roa.framework.parameters.Late;
import io.cyborgcode.roa.framework.quest.SuperQuest;

/** Reusable preparation steps registered by the journey enum. */
public final class PreconditionFunctions {
   private PreconditionFunctions() {}

   public static void createSkill(SuperQuest quest, Object[] data) {
      quest.use(RING_OF_SKILLS).create((SkillDraft) data[0]);
   }

   public static void createUnnamedFixture(SuperQuest quest, Object[] data) {
      quest.use(RING_OF_SKILLS).create(DataCreatorFunctions.newSkill());
   }

   public static void createEmployees(SuperQuest quest, Object[] data) {
      EmployeeFixture.create(quest, (EmployeePair) data[0]);
   }

   public static void prepareDbSkill(SuperQuest quest, Object[] data) {
      SkillDraft skill = (SkillDraft) ((Late<?>) data[0]).create();
      quest.getStorage().sub(PRE_ARGUMENTS).put(DataCreator.SKILL, skill);
      quest.use(RING_OF_SKILLS).prepareDbSkill(skill);
   }
}
