package io.cyborgcode.playground.api;

import io.cyborgcode.roa.validator.core.AssertionType;

public enum SkillAssertionTypes implements AssertionType<SkillAssertionTypes> {
   MATCHES_CREATED_NAME;

   @Override
   public SkillAssertionTypes type() {
      return this;
   }

   @Override
   public Class<?> getSupportedType() {
      return String.class;
   }
}
