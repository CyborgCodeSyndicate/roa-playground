package io.cyborgcode.playground.preconditions;

import io.cyborgcode.roa.framework.parameters.PreQuestJourney;
import io.cyborgcode.roa.framework.quest.SuperQuest;
import java.util.function.BiConsumer;

public enum Preconditions implements PreQuestJourney<Preconditions> {
   CREATE_SKILL(PreconditionFunctions::createSkill),
   CREATE_UNNAMED_FIXTURE(PreconditionFunctions::createUnnamedFixture),
   CREATE_EMPLOYEES(PreconditionFunctions::createEmployees),
   PREPARE_DB_SKILL(PreconditionFunctions::prepareDbSkill);

   public static final class Data {
      public static final String CREATE_SKILL = "CREATE_SKILL";
      public static final String CREATE_UNNAMED_FIXTURE = "CREATE_UNNAMED_FIXTURE";
      public static final String CREATE_EMPLOYEES = "CREATE_EMPLOYEES";
      public static final String PREPARE_DB_SKILL = "PREPARE_DB_SKILL";

      private Data() {}
   }

   private final BiConsumer<SuperQuest, Object[]> action;

   Preconditions(BiConsumer<SuperQuest, Object[]> action) {
      this.action = action;
   }

   @Override
   public BiConsumer<SuperQuest, Object[]> journey() {
      return action;
   }

   @Override
   public Preconditions enumImpl() {
      return this;
   }
}
