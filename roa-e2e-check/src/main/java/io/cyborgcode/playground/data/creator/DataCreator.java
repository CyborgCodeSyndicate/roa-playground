package io.cyborgcode.playground.data.creator;

import io.cyborgcode.roa.framework.parameters.DataForge;
import io.cyborgcode.roa.framework.parameters.Late;

public enum DataCreator implements DataForge<DataCreator> {
   SKILL(DataCreatorFunctions::newSkill),
   SECOND_SKILL(DataCreatorFunctions::newSkill),
   LATE_SKILL_DESCRIPTION(DataCreatorFunctions::lateDescription),
   INTERCEPTED_SKILL_NAME(DataCreatorFunctions::interceptedSkillName),
   EMPLOYEES(DataCreatorFunctions::employees);

   public static final class Data {
      public static final String SKILL = "SKILL";
      public static final String SECOND_SKILL = "SECOND_SKILL";
      public static final String LATE_SKILL_DESCRIPTION = "LATE_SKILL_DESCRIPTION";
      public static final String INTERCEPTED_SKILL_NAME = "INTERCEPTED_SKILL_NAME";
      public static final String EMPLOYEES = "EMPLOYEES";

      private Data() {}
   }

   private final Late<Object> factory;

   DataCreator(Late<Object> factory) {
      this.factory = factory;
   }

   @Override
   public Late<Object> dataCreator() {
      return factory;
   }

   @Override
   public DataCreator enumImpl() {
      return this;
   }
}
