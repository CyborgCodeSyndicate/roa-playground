package io.cyborgcode.roa.usage.common.data.cleaner;

import io.cyborgcode.roa.framework.parameters.DataRipper;
import io.cyborgcode.roa.framework.quest.SuperQuest;
import java.util.function.Consumer;

/**
 * Declares fixture cleanup targets.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum DataCleaner implements DataRipper<DataCleaner> {

   OWNED_SKILLS(DataCleanerFunctions::cleanOwnedSkills),
   OWNED_LOCATIONS(DataCleanerFunctions::cleanOwnedLocations);

   /**
    * Provides annotation-compatible names for the enclosing enum.
    *
    * @author Cyborg Code Syndicate 💍👨💻
    */
   public static final class Data {
      public static final String OWNED_SKILLS = "OWNED_SKILLS";
      public static final String OWNED_LOCATIONS = "OWNED_LOCATIONS";

      private Data() {
      }
   }

   private final Consumer<SuperQuest> cleanUpFunction;

   DataCleaner(Consumer<SuperQuest> cleanUpFunction) {
      this.cleanUpFunction = cleanUpFunction;
   }

   @Override
   public Consumer<SuperQuest> eliminate() {
      return cleanUpFunction;
   }

   @Override
   public DataCleaner enumImpl() {
      return this;
   }
}
