package io.cyborgcode.playground.service;

import static io.cyborgcode.playground.api.ApiAssertions.status;
import static io.cyborgcode.playground.api.AppEndpoints.CREATE_SKILL;
import static io.cyborgcode.playground.api.AppEndpoints.DELETE_SKILLS;
import static io.cyborgcode.playground.api.AppEndpoints.GET_SKILL;
import static io.cyborgcode.playground.api.AppEndpoints.ID;
import static io.cyborgcode.playground.api.AppEndpoints.LIMIT;
import static io.cyborgcode.playground.api.AppEndpoints.LIST_SKILLS;
import static io.cyborgcode.playground.api.AppEndpoints.NAME_FILTER;
import static io.cyborgcode.playground.api.AppEndpoints.UPDATE_SKILL;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.DESCRIPTION;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.ITEM_NAMES;
import static io.cyborgcode.playground.base.Rings.RING_OF_API;
import static io.cyborgcode.playground.base.Rings.RING_OF_DB;
import static io.cyborgcode.playground.base.Rings.RING_OF_UI;
import static io.cyborgcode.playground.db.DbAssertions.rows;
import static org.apache.http.HttpStatus.SC_OK;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.cyborgcode.playground.api.dto.request.SkillIds;
import io.cyborgcode.playground.api.dto.response.SkillResponse;
import io.cyborgcode.playground.db.queries.SkillQueries;
import io.cyborgcode.playground.ui.elements.AlertFields;
import io.cyborgcode.playground.ui.elements.ButtonFields;
import io.cyborgcode.playground.ui.elements.Screens;
import io.cyborgcode.playground.ui.model.SkillDraft;
import io.cyborgcode.roa.api.storage.StorageKeysApi;
import io.cyborgcode.roa.framework.annotation.Ring;
import io.cyborgcode.roa.framework.chain.FluentService;
import io.cyborgcode.roa.framework.retry.RetryConditionImpl;
import io.restassured.response.Response;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Predicate;

@Ring("OrangeHRM skills")
public class SkillRing extends FluentService {
   private enum State {
      OWNED_SKILL
   }

   public SkillRing own(SkillDraft skill) {
      quest.getStorage().put(State.OWNED_SKILL, skill.getName());
      return this;
   }

   public SkillRing create(SkillDraft skill) {
      own(skill);
      quest.use(RING_OF_API).requestAndValidate(CREATE_SKILL, skill, status(SC_OK));
      return this;
   }

   public SkillRing createViaUi(SkillDraft skill) {
      own(skill);
      quest
            .use(RING_OF_UI)
            .open(Screens.SKILLS)
            .button()
            .click(ButtonFields.ADD)
            .insertion()
            .insertData(skill)
            .button()
            .click(ButtonFields.SAVE)
            .alert()
            .validateIsVisible(AlertFields.SAVED, true);
      return this;
   }

   public SkillRing prepareDbSkill(SkillDraft skill) {
      own(skill);
      quest
            .use(RING_OF_DB)
            .queryAndValidate(
                  SkillQueries.ADD.namedWithDescription(skill.getName(), skill.getDescription()),
                  io.cyborgcode.playground.db.DbAssertions.updated(1))
            .queryAndValidate(SkillQueries.FIND.named(skill.getName()), rows(1));
      return this;
   }

   public SkillRing cleanOwnedSkills() {
      List<String> names = quest.getStorage().getAllByClass(State.OWNED_SKILL, String.class);
      if (names != null) {
         names.stream().distinct().forEach(this::deleteByName);
      }
      return this;
   }

   public SkillRing waitForDescriptionEdit(int id, SkillDraft original, String edited) {
      var probes = new AtomicInteger();
      var read = GET_SKILL.withPathParam(ID, id);
      var update = UPDATE_SKILL.withPathParam(ID, id);
      var condition =
            new RetryConditionImpl<String>(
                  service -> {
                     quest.use(RING_OF_API).requestAndValidate(read, status(SC_OK));
                     Response observed =
                           quest.getStorage().sub(StorageKeysApi.API).get(GET_SKILL, Response.class);
                     String description = observed.jsonPath().getString(DESCRIPTION.getJsonPath());
                     if (probes.incrementAndGet() == 1) {
                        assertEquals(
                              original.getDescription(),
                              description,
                              "The first poll should see the original value.");
                        quest
                              .use(RING_OF_API)
                              .requestAndValidate(update, original.withDescription(edited), status(SC_OK));
                     }
                     return description;
                  },
                  Predicate.isEqual(edited));
      quest.use(RING_OF_API).retryUntil(condition, Duration.ofSeconds(8), Duration.ofMillis(200));
      assertTrue(probes.get() > 1, "The condition must be checked again after the edit.");
      return this;
   }

   public SkillRing cleanOwnedDbSkills() {
      List<String> names = quest.getStorage().getAllByClass(State.OWNED_SKILL, String.class);
      if (names != null) {
         for (String name : names) {
            quest
                  .use(RING_OF_DB)
                  .query(SkillQueries.REMOVE.named(name))
                  .queryAndValidate(SkillQueries.FIND.named(name), rows(0));
         }
      }
      return this;
   }

   private void deleteByName(String name) {
      var api = quest.use(RING_OF_API);
      var matching = LIST_SKILLS.withQueryParam(NAME_FILTER, name).withQueryParam(LIMIT, 20);
      api.requestAndValidate(matching, status(SC_OK));
      Response response = quest.getStorage().sub(StorageKeysApi.API).get(LIST_SKILLS, Response.class);
      List<SkillResponse.Skill> results =
            response.jsonPath().getList("data", SkillResponse.Skill.class);
      List<Integer> ids =
            results.stream()
                  .filter(skill -> skill.getName().equals(name))
                  .map(SkillResponse.Skill::getId)
                  .toList();
      if (!ids.isEmpty()) {
         api.requestAndValidate(DELETE_SKILLS, new SkillIds(ids), status(SC_OK))
               .requestAndValidate(matching, status(SC_OK));
         assertFalse(
               quest
                     .getStorage()
                     .sub(StorageKeysApi.API)
                     .get(LIST_SKILLS, Response.class)
                     .jsonPath()
                     .getList(ITEM_NAMES.getJsonPath(), String.class)
                     .contains(name),
               "The owned skill was still listed after cleanup: " + name);
      }
   }
}
