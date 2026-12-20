package io.cyborgcode.roa.usage.common.data.creator;

import io.cyborgcode.roa.usage.ui.model.SkillDraft;
import io.cyborgcode.roa.usage.ui.model.SkillScenario;
import java.util.UUID;

/**
 * Pure factories for invocation-owned Skills inputs.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public final class DataCreatorFunctions {
   private DataCreatorFunctions() {
   }

   /** Creates an isolated set of skill fixtures. */
   public static SkillScenario skills() {
      return new SkillScenario(skill(), skill(), skill());
   }

   private static SkillDraft skill() {
      var marker = UUID.randomUUID().toString();
      return SkillDraft.builder().name("SCRUM2-" + marker).description("Owned skill " + marker).build();
   }
}
