package io.cyborgcode.roa.usage.common.service;

import com.jayway.jsonpath.JsonPath;
import io.cyborgcode.roa.db.query.QueryResponse;
import io.cyborgcode.roa.db.storage.StorageKeysDb;
import io.cyborgcode.roa.db.validator.DbAssertionTarget;
import io.cyborgcode.roa.framework.annotation.Ring;
import io.cyborgcode.roa.framework.chain.FluentService;
import io.cyborgcode.roa.framework.retry.RetryConditionImpl;
import io.cyborgcode.roa.ui.components.interceptor.ApiResponse;
import io.cyborgcode.roa.ui.storage.StorageKeysUi;
import io.cyborgcode.roa.usage.common.data.SkillFixtureScope;
import io.cyborgcode.roa.usage.common.data.test_data.Data;
import io.cyborgcode.roa.usage.db.extractors.SkillPaths;
import io.cyborgcode.roa.usage.db.queries.SkillQueries;
import io.cyborgcode.roa.usage.ui.elements.AlertFields;
import io.cyborgcode.roa.usage.ui.elements.ButtonFields;
import io.cyborgcode.roa.usage.ui.elements.InputFields;
import io.cyborgcode.roa.usage.ui.elements.Tables;
import io.cyborgcode.roa.usage.ui.interceptor.RequestsInterceptor;
import io.cyborgcode.roa.usage.ui.model.Screens;
import io.cyborgcode.roa.usage.ui.model.SkillDraft;
import io.cyborgcode.roa.usage.ui.model.SkillScenario;
import io.cyborgcode.roa.usage.ui.model.tables.SkillRow;
import io.cyborgcode.roa.validator.core.Assertion;
import io.cyborgcode.roa.validator.core.AssertionTypes;
import java.net.URI;
import java.time.Duration;
import java.util.List;
import org.springframework.core.ParameterizedTypeReference;

import static io.cyborgcode.roa.ui.config.UiConfigHolder.getUiConfig;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_DB;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_UI;
import static io.cyborgcode.roa.usage.db.assertions.SkillAssertions.rows;
import static io.cyborgcode.roa.usage.db.assertions.SkillAssertions.value;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Skills flows composed exclusively from ROA UI and DB rings.
 */
@Ring("OrangeHRM Skills")
public class SkillsService extends FluentService {
   private enum State {
      ORIGINAL_ID,
      CONTROL_ID,
      BASELINE
   }

   private static final Duration RESPONSE_WAIT = Duration.ofSeconds(5);
   private static final Duration POLL_INTERVAL = Duration.ofMillis(100);
   private static final int BASELINE_CAPACITY = 500;

   /** Acquires the shared mutation lease and records the owned scenario. */
   public SkillsService own(SkillScenario scenario) {
      SkillFixtureScope.own(quest, scenario);
      return this;
   }

   /** Creates a unique fixture and verifies its stored state. */
   public SkillsService prepare(SkillDraft skill) {
      quest
            .use(RING_OF_DB)
            .queryAndValidate(SkillQueries.BY_NAME.named(skill.getName()), rows(0))
            .query(SkillQueries.INSERT_SKILL.matching(skill.getName(), skill.getDescription()));
      int id = identifier(skill);
      var owned = SkillFixtureScope.owned(quest);
      quest.getStorage().put(
            skill.getName().equals(owned.original().getName()) ? State.ORIGINAL_ID : State.CONTROL_ID, id);
      verifyStored(skill, id);
      return this;
   }

   /** Navigates to the Skills list. */
   public SkillsService openList() {
      quest
            .use(RING_OF_UI)
            .browser().navigate(getUiConfig().baseUrl() + Screens.SKILLS.path());
      return this;
   }

   /** Opens the add form and submits the skill. */
   public SkillsService add(SkillDraft skill) {
      openList();
      quest
            .use(RING_OF_UI)
            .button().click(ButtonFields.ADD);
      return submit(skill);
   }

   /** Submits the supplied skill values through the form. */
   public SkillsService submit(SkillDraft skill) {
      quest
            .use(RING_OF_UI)
            .insertion().insertData(skill)
            .button().click(ButtonFields.SAVE);
      return this;
   }

   /** Checks the successful save notification. */
   public SkillsService verifySuccess() {
      quest
            .use(RING_OF_UI)
            .alert().validateIsVisible(AlertFields.SUCCESS, true);
      return this;
   }

   /** Checks the intercepted creation response and stored skill. */
   public SkillsService verifyCreationResponse(SkillDraft skill) {
      int id = mutationResponse("POST", null, skill);
      quest.getStorage().put(State.ORIGINAL_ID, id);
      return verifyStored(skill, id);
   }

   /** Checks the intercepted update response and retained identity. */
   public SkillsService verifyUpdateResponse(SkillDraft skill) {
      int originalId = quest.getStorage().get(State.ORIGINAL_ID, Integer.class);
      assertEquals(originalId, mutationResponse("PUT", originalId, skill), "Update preserves the skill identity");
      return verifyStored(skill, originalId);
   }

   private int mutationResponse(String method, Integer id, SkillDraft skill) {
      URI endpoint = URI.create(getUiConfig().baseUrl() + RequestsInterceptor.SKILLS.getEndpointSubString()
            + (id == null ? "" : "/" + id));
      retryUntil(new RetryConditionImpl<List<ApiResponse>>(
            service -> mutationResponses(method, endpoint),
            responses -> responses.size() == 1
                  && responses.get(0).getBody() != null), RESPONSE_WAIT, POLL_INTERVAL, this);
      var responses = mutationResponses(method, endpoint);
      assertEquals(1, responses.size(), "One response for this exact mutation and endpoint");
      var response = responses.get(0);
      assertTrue(response.getStatus() >= 200 && response.getStatus() < 300, "Mutation response must be successful");
      var body = JsonPath.parse(response.getBody());
      assertEquals(skill.getName(), body.read("$.data.name", String.class));
      assertEquals(skill.getDescription(), body.read("$.data.description", String.class));
      Number returnedId = body.read("$.data.id", Number.class);
      assertTrue(returnedId != null && returnedId.intValue() > 0, "Mutation response identifies a skill");
      return returnedId.intValue();
   }

   private List<ApiResponse> mutationResponses(String method, URI endpoint) {
      List<ApiResponse> responses = quest.getStorage().sub(StorageKeysUi.UI)
            .get(StorageKeysUi.RESPONSES, new ParameterizedTypeReference<>() {
            });
      return (responses == null ? List.<ApiResponse>of() : responses).stream()
            .filter(response -> method.equals(response.getMethod()))
            .filter(response -> endpoint.equals(URI.create(response.getUrl()))).toList();
   }

   /** Checks the database values for the expected identifier. */
   public SkillsService verifyStored(SkillDraft skill, int id) {
      quest
            .use(RING_OF_DB)
            .queryAndValidate(SkillQueries.BY_ID.identified(id), rows(1),
                  value(SkillPaths.ID, id), value(SkillPaths.NAME, skill.getName()),
                  value(SkillPaths.DESCRIPTION, skill.getDescription()))
            .queryAndValidate(SkillQueries.BY_NAME.named(skill.getName()), rows(1), value(SkillPaths.ID, id));
      return this;
   }

   /** Checks the stored control skill against its expected values. */
   public SkillsService verifyControlUnchanged(SkillDraft skill) {
      int id = quest.getStorage().get(State.CONTROL_ID, Integer.class);
      return verifyStored(skill, id);
   }

   private int identifier(SkillDraft skill) {
      quest
            .use(RING_OF_DB)
            .queryAndValidate(SkillQueries.BY_NAME.named(skill.getName()), rows(1));
      QueryResponse result = quest.getStorage().sub(StorageKeysDb.DB).get(SkillQueries.BY_NAME, QueryResponse.class);
      return ((Number) JsonPath.read(result.getRows(), SkillPaths.ID.path())).intValue();
   }

   /** Checks the matching Skills list rows. */
   public SkillsService verifyListed(SkillDraft skill, int expectedCount) {
      openList();
      retryUntil(new RetryConditionImpl<Long>(service -> {
         quest
               .use(RING_OF_UI)
               .table().readTable(Tables.SKILLS, SkillRow.Fields.NAME, SkillRow.Fields.DESCRIPTION);
         List<SkillRow> records = quest.getStorage().sub(StorageKeysUi.UI)
               .get(Tables.SKILLS, new ParameterizedTypeReference<>() {
               });
         return records.stream().filter(row -> skill.getName().equals(row.getName().getText())).count();
      }, count -> count == expectedCount), RESPONSE_WAIT, POLL_INTERVAL, this);
      return this;
   }

   /** Opens the matching skill and verifies the form values. */
   public SkillsService reopen(SkillDraft skill) {
      openList();
      quest
            .use(RING_OF_UI)
            .table().clickElementInCell(Tables.SKILLS, List.of(skill.getName()), SkillRow.Fields.EDIT);
      return verifyForm(skill);
   }

   /** Checks the values displayed on the skill form. */
   public SkillsService verifyForm(SkillDraft skill) {
      retryUntil(new RetryConditionImpl<List<String>>(service -> {
         quest
               .use(RING_OF_UI)
               .input().getValue(InputFields.NAME)
               .input().getValue(InputFields.DESCRIPTION);
         return List.of(quest.getStorage().sub(StorageKeysUi.UI).get(InputFields.NAME, String.class),
               quest.getStorage().sub(StorageKeysUi.UI).get(InputFields.DESCRIPTION, String.class));
      }, values -> values.equals(List.of(skill.getName(), skill.getDescription()))),
            RESPONSE_WAIT, POLL_INTERVAL, this);
      quest
            .use(RING_OF_UI)
            .input().validateValue(InputFields.NAME, skill.getName())
            .input().validateValue(InputFields.DESCRIPTION, skill.getDescription());
      return this;
   }

   /** Opens the matching skill for editing. */
   public SkillsService edit(SkillDraft original) {
      quest.getStorage().put(State.ORIGINAL_ID, identifier(original));
      return reopen(original);
   }

   /** Checks required-name validation and absence of the attempted record. */
   public SkillsService verifyMissingName(SkillDraft attempted) {
      quest
            .use(RING_OF_UI)
            .input().validateErrorMessage(InputFields.NAME, Data.testData().skillRequiredMessage())
            .input().validateIsEnabled(InputFields.NAME)
            .input().validateValue(InputFields.DESCRIPTION, attempted.getDescription());
      quest
            .use(RING_OF_DB)
            .queryAndValidate(SkillQueries.BY_DESCRIPTION.described(attempted.getDescription()),
                  rows(0));
      return this;
   }

   /** Checks duplicate-name validation and the original stored skill. */
   public SkillsService verifyDuplicate(SkillDraft original) {
      quest
            .use(RING_OF_UI)
            .input().validateErrorMessage(InputFields.NAME, Data.testData().skillDuplicateMessage());
      int originalId = quest.getStorage().get(State.ORIGINAL_ID, Integer.class);
      return verifyStored(original, originalId);
   }

   /** Acquires the exclusive observation lease and snapshots existing skills. */
   public SkillsService snapshotExisting() {
      SkillFixtureScope.observe(quest);
      quest
            .use(RING_OF_DB)
            .queryAndValidate(SkillQueries.BASELINE,
                  Assertion.builder().target(DbAssertionTarget.NUMBER_ROWS).key("numRows")
                        .type(AssertionTypes.LESS_THAN).expected(BASELINE_CAPACITY + 1).build());
      quest.getStorage().put(State.BASELINE,
            quest.getStorage().sub(StorageKeysDb.DB).get(SkillQueries.BASELINE, QueryResponse.class));
      return this;
   }

   /** Checks that all baseline identifiers and digests are retained. */
   public SkillsService verifyExistingUnchanged() {
      QueryResponse baseline = quest.getStorage().get(State.BASELINE, QueryResponse.class);
      quest
            .use(RING_OF_DB)
            .queryAndValidate(SkillQueries.BASELINE,
                  Assertion.builder().target(DbAssertionTarget.QUERY_RESULT).key(SkillPaths.RECORDS.path())
                        .type(AssertionTypes.CONTAINS_ALL).expected(baseline.getRows()).build());
      return this;
   }

   /** Deletes the matching skill through the UI. */
   public SkillsService delete(SkillDraft target) {
      quest.getStorage().put(State.ORIGINAL_ID, identifier(target));
      openList();
      quest
            .use(RING_OF_UI)
            .table().clickElementInCell(Tables.SKILLS, List.of(target.getName()), SkillRow.Fields.DELETE)
            .button().click(ButtonFields.CONFIRM_DELETE);
      return this;
   }

   /** Checks that the target is absent from the list and database. */
   public SkillsService verifyDeleted(SkillDraft target) {
      int id = quest.getStorage().get(State.ORIGINAL_ID, Integer.class);
      verifyListed(target, 0);
      quest
            .use(RING_OF_DB)
            .queryAndValidate(SkillQueries.BY_ID.identified(id), rows(0))
            .queryAndValidate(SkillQueries.BY_NAME.named(target.getName()), rows(0));
      return this;
   }

   /** Checks that the previous name is absent. */
   public SkillsService verifyOldNameAbsent(SkillDraft original) {
      quest
            .use(RING_OF_DB)
            .queryAndValidate(SkillQueries.BY_NAME.named(original.getName()), rows(0));
      return this;
   }

}
