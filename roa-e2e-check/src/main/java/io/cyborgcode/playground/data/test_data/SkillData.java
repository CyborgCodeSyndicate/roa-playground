package io.cyborgcode.playground.data.test_data;

import io.cyborgcode.roa.framework.data.StaticDataProvider;
import java.util.Map;

public final class SkillData implements StaticDataProvider {
   public static final String DESCRIPTION = "skill.description";
   public static final String UPDATED_DESCRIPTION = "skill.updated.description";
   public static final String REQUIRED_MESSAGE = "skill.required.message";

   @Override
   public Map<String, Object> staticTestData() {
      return Map.of(
            DESCRIPTION,
            Data.testData().description(),
            UPDATED_DESCRIPTION,
            Data.testData().updatedDescription());
   }
}
