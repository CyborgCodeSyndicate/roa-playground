package io.cyborgcode.playground.db;

import static io.cyborgcode.playground.base.Rings.RING_OF_DB;
import static io.cyborgcode.playground.base.Rings.RING_OF_SKILLS;
import static io.cyborgcode.playground.db.DbAssertions.columns;
import static io.cyborgcode.playground.db.DbAssertions.rows;
import static io.cyborgcode.playground.db.DbAssertions.updated;
import static io.cyborgcode.playground.db.DbAssertions.value;
import static io.cyborgcode.playground.db.extractors.DbResponsesJsonPaths.DESCRIPTION_PATH;
import static io.cyborgcode.playground.db.extractors.DbResponsesJsonPaths.NAME_PATH;
import static io.cyborgcode.playground.db.queries.SkillQueries.ADD;
import static io.cyborgcode.playground.db.queries.SkillQueries.FIND;
import static io.cyborgcode.playground.db.queries.SkillQueries.REMOVE;
import static io.cyborgcode.playground.db.queries.SkillQueries.UPDATE;
import static io.cyborgcode.roa.framework.hooks.HookExecution.AFTER;
import static io.cyborgcode.roa.framework.hooks.HookExecution.BEFORE;
import static io.cyborgcode.roa.framework.storage.StorageKeysTest.PRE_ARGUMENTS;
import static io.cyborgcode.roa.validator.core.AssertionTypes.CONTAINS_ALL;
import static org.junit.jupiter.api.Assertions.assertEquals;

import io.cyborgcode.playground.data.cleaner.DataCleaner;
import io.cyborgcode.playground.data.creator.DataCreator;
import io.cyborgcode.playground.data.test_data.Data;
import io.cyborgcode.playground.db.hooks.SkillDbHooks;
import io.cyborgcode.playground.preconditions.Preconditions;
import io.cyborgcode.playground.ui.model.SkillDraft;
import io.cyborgcode.roa.db.annotations.DB;
import io.cyborgcode.roa.db.annotations.DbHook;
import io.cyborgcode.roa.db.query.QueryResponse;
import io.cyborgcode.roa.db.retry.RetryConditionDb;
import io.cyborgcode.roa.db.storage.StorageKeysDb;
import io.cyborgcode.roa.framework.annotation.Craft;
import io.cyborgcode.roa.framework.annotation.Journey;
import io.cyborgcode.roa.framework.annotation.JourneyData;
import io.cyborgcode.roa.framework.annotation.Regression;
import io.cyborgcode.roa.framework.annotation.Ripper;
import io.cyborgcode.roa.framework.base.BaseQuest;
import io.cyborgcode.roa.framework.quest.Quest;
import io.qameta.allure.Description;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.Test;

@DB
@DbHook(when = BEFORE, type = SkillDbHooks.Data.SEED, arguments = SkillDbHooks.FIXTURE_KEY)
@DbHook(when = AFTER, type = SkillDbHooks.Data.CLEAN)
class SkillsDatabaseTest extends BaseQuest {
   @Test
   @Regression
   @Description(
         "Read the hook-owned skill and exercise insert, update, read and delete on a separate"
               + " test-owned row.")
   @Ripper(targets = DataCleaner.Data.OWNED_DB_SKILL)
   void skillRow_roundTripsUpdatesAndDeletes(
         Quest quest, @Craft(model = DataCreator.Data.SKILL) SkillDraft skill) {
      String fromHook = hookData(SkillDbHooks.FIXTURE_KEY, String.class);
      String updated = Data.testData().updatedDescription();
      quest
            .use(RING_OF_SKILLS)
            .own(skill)
            .drop()
            .use(RING_OF_DB)
            .queryAndValidate(
                  FIND.named(fromHook),
                  rows(1),
                  value(DESCRIPTION_PATH.getJsonPath(), SkillDbHooks.FIXTURE_DESCRIPTION))
            .queryAndValidate(
                  ADD.namedWithDescription(skill.getName(), skill.getDescription()), updated(1))
            .retryUntil(
                  RetryConditionDb.queryReturnsRows(FIND.named(skill.getName())),
                  Duration.ofSeconds(6),
                  Duration.ofMillis(200))
            .query(FIND.named(skill.getName()))
            .validate(
                  retrieve(StorageKeysDb.DB, FIND, QueryResponse.class),
                  rows(1),
                  value(NAME_PATH.getJsonPath(), skill.getName()),
                  value(DESCRIPTION_PATH.getJsonPath(), skill.getDescription()),
                  columns("$", CONTAINS_ALL, List.of("id", "name", "description")))
            .queryAndValidate(UPDATE.namedWithDescription(skill.getName(), updated), updated(1))
            .retryUntil(
                  RetryConditionDb.queryReturnsValueForField(
                        FIND.named(skill.getName()), DESCRIPTION_PATH.getJsonPath(), updated),
                  Duration.ofSeconds(6),
                  Duration.ofMillis(200))
            .query(FIND.named(skill.getName()), DESCRIPTION_PATH.getJsonPath(), String.class)
            .validate(() -> assertEquals(updated, retrieve(StorageKeysDb.DB, FIND, String.class)))
            .validate(soft -> {
               String stored = retrieve(StorageKeysDb.DB, FIND, String.class);
               soft.assertThat(stored).isEqualTo(updated).isNotEqualTo(skill.getDescription());
            })
            .queryAndValidate(REMOVE.named(skill.getName()), updated(1))
            .queryAndValidate(FIND.named(skill.getName()), rows(0))
            .drop()
            .complete();
   }

   @Test
   @Regression
   @Description(
         "The DB journey creates and validates an isolated skill and exposes the typed journey input.")
   @Journey(
         value = Preconditions.Data.PREPARE_DB_SKILL,
         journeyData = @JourneyData(value = DataCreator.Data.SKILL, late = true))
   @Ripper(targets = DataCleaner.Data.OWNED_DB_SKILL)
   void databaseJourney_exposesItsPersistedInput(Quest quest) {
      SkillDraft skill = retrieve(PRE_ARGUMENTS, DataCreator.SKILL, SkillDraft.class);
      quest
            .use(RING_OF_DB)
            .queryAndValidate(
                  FIND.named(skill.getName()),
                  rows(1),
                  value(DESCRIPTION_PATH.getJsonPath(), skill.getDescription()))
            .drop()
            .complete();
   }
}
