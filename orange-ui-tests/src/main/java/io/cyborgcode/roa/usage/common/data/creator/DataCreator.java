package io.cyborgcode.roa.usage.common.data.creator;

import io.cyborgcode.roa.framework.parameters.DataForge;
import io.cyborgcode.roa.framework.parameters.Late;

/**
 * Declares test data creators.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum DataCreator implements DataForge<DataCreator> {

   SKILLS(DataCreatorFunctions::skills),
   LOCATIONS(DataCreatorFunctions::locations);

   /**
    * Provides annotation-compatible names for the enclosing enum.
    *
    * @author Cyborg Code Syndicate 💍👨💻
    */
   public static final class Data {
      public static final String SKILLS = "SKILLS";
      public static final String LOCATIONS = "LOCATIONS";

      private Data() {
      }
   }

   private final Late<Object> createDataFunction;

   DataCreator(final Late<Object> createDataFunction) {
      this.createDataFunction = createDataFunction;
   }

   @Override
   public Late<Object> dataCreator() {
      return createDataFunction;
   }

   @Override
   public DataCreator enumImpl() {
      return this;
   }
}
