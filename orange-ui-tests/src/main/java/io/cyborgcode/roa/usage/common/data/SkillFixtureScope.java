package io.cyborgcode.roa.usage.common.data;

import io.cyborgcode.roa.framework.quest.SuperQuest;
import io.cyborgcode.roa.usage.ui.model.SkillScenario;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * Shares fixture ownership and the observation lease between the Skills ring and cleaner.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public final class SkillFixtureScope {
   private enum State {
      OWNED,
      MUTATION_GUARD
   }

   // The baseline observation must remain stable while sibling fixtures are mutated.
   private static final ReentrantReadWriteLock OBSERVATION = new ReentrantReadWriteLock(true);

   private SkillFixtureScope() {
   }

   /** Acquires a shared mutation lease and records the scenario for cleanup. */
   public static void own(SuperQuest quest, SkillScenario scenario) {
      OBSERVATION.readLock().lock();
      quest.getStorage().put(State.MUTATION_GUARD, false);
      quest.getStorage().put(State.OWNED, scenario);
   }

   /** Returns the scenario owned by this quest, if registered. */
   public static SkillScenario owned(SuperQuest quest) {
      return quest.getStorage().get(State.OWNED, SkillScenario.class);
   }

   /** Upgrades the shared lease to exclusive observation. */
   public static void observe(SuperQuest quest) {
      OBSERVATION.readLock().unlock();
      OBSERVATION.writeLock().lock();
      quest.getStorage().put(State.MUTATION_GUARD, true);
   }

   /** Releases the lease after cleanup finishes. */
   public static void release(SuperQuest quest) {
      if (quest.getStorage().get(State.MUTATION_GUARD, Boolean.class)) {
         OBSERVATION.writeLock().unlock();
      } else {
         OBSERVATION.readLock().unlock();
      }
   }
}
