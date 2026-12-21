package io.cyborgcode.roa.usage.common.data.test_data;

import org.aeonbits.owner.ConfigCache;

/**
 * Convenience accessor for test data configuration.
 *
 * <p>Provides a static factory method to retrieve the singleton {@link DataProperties} instance,
 * which is backed by the OWNER library's {@link ConfigCache}, so configuration is loaded once and
 * reused across all test executions.
 *
 * <pre>{@code
 * String username = Data.testData().username();
 * }</pre>
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public final class Data {

   private Data() {
   }

   public static DataProperties testData() {
      return ConfigCache.getOrCreate(DataProperties.class);
   }

}
