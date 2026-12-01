package io.cyborgcode.playground.data.cleaner;

import io.cyborgcode.roa.framework.parameters.DataRipper;
import io.cyborgcode.roa.framework.quest.SuperQuest;
import java.util.function.Consumer;

public enum DataCleaner implements DataRipper<DataCleaner> {
   OWNED_SKILLS(DataCleanerFunctions::cleanSkills),
   OWNED_DB_SKILL(DataCleanerFunctions::cleanDbSkills),
   OWNED_EMPLOYEES(DataCleanerFunctions::cleanEmployees);

   public static final class Data {
      public static final String OWNED_SKILLS = "OWNED_SKILLS";
      public static final String OWNED_DB_SKILL = "OWNED_DB_SKILL";
      public static final String OWNED_EMPLOYEES = "OWNED_EMPLOYEES";

      private Data() {}
   }

   private final Consumer<SuperQuest> action;

   DataCleaner(Consumer<SuperQuest> action) {
      this.action = action;
   }

   @Override
   public Consumer<SuperQuest> eliminate() {
      return action;
   }

   @Override
   public DataCleaner enumImpl() {
      return this;
   }
}
