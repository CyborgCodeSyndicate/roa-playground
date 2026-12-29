package io.cyborgcode.playground.data.test_data;

import org.aeonbits.owner.ConfigCache;

/** Provides the environment's typed test data. */
public final class Data {
   private Data() {}

   public static DataProperties testData() {
      return ConfigCache.getOrCreate(DataProperties.class);
   }
}
