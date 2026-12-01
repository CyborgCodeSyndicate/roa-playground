package io.cyborgcode.playground.data.creator;

import io.cyborgcode.playground.api.AppEndpoints;
import io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths;
import io.cyborgcode.playground.data.test_data.Data;
import io.cyborgcode.playground.ui.interceptor.OrangeRequests;
import io.cyborgcode.playground.ui.model.SkillDraft;
import io.cyborgcode.roa.api.storage.DataExtractorsApi;
import io.cyborgcode.roa.framework.quest.QuestHolder;
import io.cyborgcode.roa.ui.storage.DataExtractorsUi;
import java.util.UUID;

/** Factories for owned fixtures and deferred data. */
public final class DataCreatorFunctions {
   private DataCreatorFunctions() {}

   public static SkillDraft newSkill() {
      return SkillDraft.builder()
            .name("ROA-" + UUID.randomUUID())
            .description(Data.testData().description())
            .build();
   }

   public static String lateDescription() {
      String previous =
            QuestHolder.get()
                  .getStorage()
                  .get(
                        DataExtractorsApi.responseBodyExtraction(
                              AppEndpoints.GET_SKILL, ApiResponsesJsonPaths.NAME.getJsonPath()),
                        String.class);
      return Data.testData().updatedDescription() + " " + previous;
   }

   public static Integer interceptedTotal() {
      return QuestHolder.get()
            .getStorage()
            .get(
                  DataExtractorsUi.responseBodyExtraction(
                        OrangeRequests.SKILLS.urlPrefix(), OrangeRequests.TOTAL_PATH),
                  Integer.class);
   }

   public static EmployeePair employees() {
      String id = UUID.randomUUID().toString().substring(0, 8);
      String given = "Roa" + id;
      return new EmployeePair(
            new EmployeePair.Employee(given, "Able", id + "A"),
            new EmployeePair.Employee(given, "Baker", id + "B"));
   }
}
