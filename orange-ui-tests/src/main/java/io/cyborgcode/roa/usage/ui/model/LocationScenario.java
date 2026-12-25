package io.cyborgcode.roa.usage.ui.model;

/**
 * Related synthetic locations sharing one invocation's unique scope.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public record LocationScenario(LocationDraft a, LocationDraft b, LocationDraft c, LocationDraft d) {
   /** Returns A with the intended edits applied. */
   public LocationDraft editedA() {
      return a.withCountry(c.getCountry()).withCity(d.getCity()).withNotes(a.getNotes() + " edited");
   }
}
