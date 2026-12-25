package io.cyborgcode.roa.usage.common.data.creator;

import io.cyborgcode.roa.usage.ui.model.LocationDraft;
import io.cyborgcode.roa.usage.ui.model.LocationScenario;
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

   /** Creates a unique group of synthetic location drafts without storing them. */
   public static LocationScenario locations() {
      String scope = UUID.randomUUID().toString().replace("-", "").substring(0, 12);
      return new LocationScenario(location(scope, "A", "United States", "Boston"),
            location(scope, "B", "United States", "Berlin"),
            location(scope, "C", "Germany", "Boston"),
            location(scope, "D", "Germany", "Berlin"));
   }

   private static LocationDraft location(String scope, String reference, String country, String city) {
      return LocationDraft.builder().name("SCRUM3-" + scope + "-" + reference)
            .country(country).city(city + "-" + scope).state("Massachusetts").zip("02108")
            .phone("+1-202-555-0101").fax("+1-202-555-0102").address("123 Automation Way")
            .notes("Synthetic location " + scope).build();
   }
}
