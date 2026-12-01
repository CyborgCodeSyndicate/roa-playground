package io.cyborgcode.playground.db;

import io.cyborgcode.playground.api.dto.SkillDraft;
import io.cyborgcode.playground.data.cleaner.DataCleaner;
import io.cyborgcode.playground.data.creator.DataCreator;
import io.cyborgcode.playground.data.test_data.SkillData;
import io.cyborgcode.playground.db.hooks.SkillDbHooks;
import io.cyborgcode.roa.db.annotations.DB;
import io.cyborgcode.roa.db.annotations.DbHook;
import io.cyborgcode.roa.db.query.QueryResponse;
import io.cyborgcode.roa.db.retry.RetryConditionDb;
import io.cyborgcode.roa.db.storage.StorageKeysDb;
import io.cyborgcode.roa.framework.annotation.Craft;
import io.cyborgcode.roa.framework.annotation.Regression;
import io.cyborgcode.roa.framework.annotation.Ripper;
import io.cyborgcode.roa.framework.base.BaseQuest;
import io.cyborgcode.roa.framework.quest.Quest;
import io.qameta.allure.Description;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;

import static io.cyborgcode.playground.base.Rings.*;
import static io.cyborgcode.playground.db.DbAssertions.*;
import static io.cyborgcode.playground.db.SkillQueries.*;
import static io.cyborgcode.roa.framework.hooks.HookExecution.*;
import static io.cyborgcode.roa.validator.core.AssertionTypes.CONTAINS_ALL;
import static org.junit.jupiter.api.Assertions.assertEquals;

@DB
@DbHook(when = BEFORE, type = SkillDbHooks.Data.SEED, arguments = SkillDbHooks.FIXTURE_KEY)
@DbHook(when = AFTER, type = SkillDbHooks.Data.CLEAN)
class SkillsDatabaseTest extends BaseQuest {
    @Test
    @Regression
    @Description("Read the hook-owned skill and exercise insert, update, read and delete on a separate test-owned row.")
    @Ripper(targets = DataCleaner.Data.OWNED_DB_SKILL)
    void skillRow_roundTripsUpdatesAndDeletes(Quest quest, @Craft(model = DataCreator.Data.SKILL) SkillDraft skill) {
        String fromHook = hookData(SkillDbHooks.FIXTURE_KEY, String.class);
        String updated = SkillData.config().updatedDescription();
        quest.use(RING_OF_SKILLS).own(skill).drop()
                .use(RING_OF_DB)
                .queryAndValidate(FIND.named(fromHook), rows(1), value(DESCRIPTION_PATH, SkillDbHooks.FIXTURE_DESCRIPTION))
                .queryAndValidate(ADD.namedWithDescription(skill.name(), skill.description()), updated(1))
                .retryUntil(RetryConditionDb.queryReturnsRows(FIND.named(skill.name())),
                        Duration.ofSeconds(6), Duration.ofMillis(200))
                .query(FIND.named(skill.name()))
                .validate(retrieve(StorageKeysDb.DB, FIND, QueryResponse.class),
                        rows(1), value(NAME_PATH, skill.name()), value(DESCRIPTION_PATH, skill.description()),
                        columns("$", CONTAINS_ALL, List.of("id", "name", "description")))
                .queryAndValidate(UPDATE.namedWithDescription(skill.name(), updated), updated(1))
                .retryUntil(RetryConditionDb.queryReturnsValueForField(FIND.named(skill.name()), DESCRIPTION_PATH, updated),
                        Duration.ofSeconds(6), Duration.ofMillis(200))
                .query(FIND.named(skill.name()), DESCRIPTION_PATH, String.class)
                .validate(() -> assertEquals(updated, retrieve(StorageKeysDb.DB, FIND, String.class)))
                .queryAndValidate(REMOVE.named(skill.name()), updated(1))
                .queryAndValidate(FIND.named(skill.name()), rows(0))
                .drop().complete();
    }
}
