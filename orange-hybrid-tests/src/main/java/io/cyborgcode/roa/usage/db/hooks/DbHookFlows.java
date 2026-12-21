package io.cyborgcode.roa.usage.db.hooks;

import io.cyborgcode.roa.db.hooks.DbHookFlow;
import io.cyborgcode.roa.db.service.DatabaseService;
import org.apache.logging.log4j.util.TriConsumer;

import java.util.Map;

/**
 * Registry of database hook flows for the OrangeHRM test suite.
 *
 * <p>Each enum constant represents a database operation that {@code @DbHook} runs once for a test
 * class, before or after its tests. The underlying {@link TriConsumer} receives the
 * {@link DatabaseService}, the hook storage and the annotation's arguments. Values a hook stores
 * are read in tests with {@code hookData(key, type)}.
 *
 * <ul>
 *   <li>{@link #LOAD_SEED_USER} — loads the seeded ESS user and its employee, stored under
 *       {@link Data#SEED_USER_KEY}
 *   <li>{@link #LOAD_JOB_CATEGORIES} — loads the names of all job categories, stored as a {@code String[]}
 *       under {@link Data#JOB_CATEGORIES_KEY}
 * </ul>
 *
 * <p>Values that differ per environment, such as the seeded records, are read inside the hook from the
 * typed {@code Data.testData()} methods.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum DbHookFlows implements DbHookFlow<DbHookFlows> {
   LOAD_SEED_USER((service, storage, args) -> DbHookFunctions.loadSeedUser(service, storage)),
   LOAD_JOB_CATEGORIES((service, storage, args) -> DbHookFunctions.loadJobCategories(service, storage));

   public static final class Data {

      public static final String LOAD_SEED_USER = "LOAD_SEED_USER";
      public static final String LOAD_JOB_CATEGORIES = "LOAD_JOB_CATEGORIES";
      public static final String SEED_USER_KEY = "SEED_USER";
      public static final String JOB_CATEGORIES_KEY = "JOB_CATEGORIES";

      private Data() {
      }

   }

   private final TriConsumer<DatabaseService, Map<Object, Object>, String[]> flow;

   DbHookFlows(final TriConsumer<DatabaseService, Map<Object, Object>, String[]> flow) {
      this.flow = flow;
   }

   @Override
   public TriConsumer<DatabaseService, Map<Object, Object>, String[]> flow() {
      return flow;
   }

   @Override
   public DbHookFlows enumImpl() {
      return this;
   }

}
