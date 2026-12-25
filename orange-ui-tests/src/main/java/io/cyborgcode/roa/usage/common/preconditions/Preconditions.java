package io.cyborgcode.roa.usage.common.preconditions;

import io.cyborgcode.roa.framework.parameters.PreQuestJourney;
import io.cyborgcode.roa.framework.quest.SuperQuest;
import io.cyborgcode.roa.usage.ui.model.LocationScenario;
import io.cyborgcode.roa.usage.ui.model.SkillScenario;
import java.util.function.BiConsumer;

/**
 * Declares reusable test preconditions.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum Preconditions implements PreQuestJourney<Preconditions> {

   ORIGINAL_SKILL((quest, inputs) -> PreconditionFunctions.prepare(
         quest, (SkillScenario) inputs[0], false, true)),
   TARGET_AND_CONTROL((quest, inputs) -> PreconditionFunctions.prepare(
         quest, (SkillScenario) inputs[0], true, true)),
   CONTROL_SKILL((quest, inputs) -> PreconditionFunctions.prepare(
         quest, (SkillScenario) inputs[0], true, false)),
   LOCATION_A((quest, inputs) -> PreconditionFunctions.prepareLocations(
         quest, (LocationScenario) inputs[0], true, false)),
   LOCATION_B((quest, inputs) -> PreconditionFunctions.prepareLocations(
         quest, (LocationScenario) inputs[0], false, false)),
   LOCATIONS((quest, inputs) -> PreconditionFunctions.prepareLocations(
         quest, (LocationScenario) inputs[0], true, true));

   /**
    * Provides annotation-compatible names for the enclosing enum.
    *
    * @author Cyborg Code Syndicate 💍👨💻
    */
   public static final class Data {
      public static final String ORIGINAL_SKILL = "ORIGINAL_SKILL";
      public static final String TARGET_AND_CONTROL = "TARGET_AND_CONTROL";
      public static final String CONTROL_SKILL = "CONTROL_SKILL";
      public static final String LOCATION_A = "LOCATION_A";
      public static final String LOCATION_B = "LOCATION_B";
      public static final String LOCATIONS = "LOCATIONS";

      private Data() {
      }
   }

   private final BiConsumer<SuperQuest, Object[]> function;

   Preconditions(BiConsumer<SuperQuest, Object[]> function) {
      this.function = function;
   }

   @Override
   public BiConsumer<SuperQuest, Object[]> journey() {
      return function;
   }

   @Override
   public Preconditions enumImpl() {
      return this;
   }
}
