package io.cyborgcode.roa.usage;

import io.cyborgcode.roa.db.annotations.DB;
import io.cyborgcode.roa.framework.annotation.Craft;
import io.cyborgcode.roa.framework.annotation.Journey;
import io.cyborgcode.roa.framework.annotation.JourneyData;
import io.cyborgcode.roa.framework.annotation.Regression;
import io.cyborgcode.roa.framework.annotation.Ripper;
import io.cyborgcode.roa.framework.base.BaseQuest;
import io.cyborgcode.roa.framework.quest.Quest;
import io.cyborgcode.roa.ui.annotations.AuthenticateViaUi;
import io.cyborgcode.roa.ui.annotations.InterceptRequests;
import io.cyborgcode.roa.ui.annotations.UI;
import io.cyborgcode.roa.usage.common.data.cleaner.DataCleaner;
import io.cyborgcode.roa.usage.common.data.creator.DataCreator;
import io.cyborgcode.roa.usage.common.preconditions.Preconditions;
import io.cyborgcode.roa.usage.ui.authentication.AdminCredentials;
import io.cyborgcode.roa.usage.ui.authentication.OrangeUiLogin;
import io.cyborgcode.roa.usage.ui.interceptor.RequestsInterceptor;
import io.cyborgcode.roa.usage.ui.model.SkillScenario;
import io.qameta.allure.Description;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;

import static io.cyborgcode.roa.framework.storage.StorageKeysTest.PRE_ARGUMENTS;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_SKILLS;

@UI
@DB
@Execution(ExecutionMode.CONCURRENT)
class SkillsTest extends BaseQuest {
   @Test
   @Regression
   @Description(
         "SCRUM-2-S01 / AC1: an empty skill name leaves the form correctable and all existing records unchanged.")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = OrangeUiLogin.class)
   @Journey(value = Preconditions.Data.CONTROL_SKILL, journeyData = @JourneyData(DataCreator.Data.SKILLS))
   @Ripper(targets = DataCleaner.Data.OWNED_SKILLS)
   void emptyName_preservesExistingSkills(Quest quest) {
      var scenario = retrieve(PRE_ARGUMENTS, DataCreator.SKILLS, SkillScenario.class);
      quest
            .use(RING_OF_SKILLS)
            .snapshotExisting()
            .add(scenario.original().withName(""))
            .verifyMissingName(scenario.original())
            .verifyExistingUnchanged()
            .complete();
   }

   @Test
   @Regression
   @Description(
         "SCRUM-2-S02 / AC2: creation agrees across the UI response, unique list row, reopened form and database.")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = OrangeUiLogin.class)
   @InterceptRequests(requestUrlSubStrings = RequestsInterceptor.Data.SKILLS)
   @Ripper(targets = DataCleaner.Data.OWNED_SKILLS)
   void createSkill_persistsSubmittedValues(Quest quest,
      @Craft(model = DataCreator.Data.SKILLS) SkillScenario scenario) {
      quest
            .use(RING_OF_SKILLS)
            .own(scenario)
            .add(scenario.original())
            .verifySuccess()
            .verifyCreationResponse(scenario.original())
            .verifyListed(scenario.original(), 1)
            .reopen(scenario.original())
            .complete();
   }

   @Test
   @Regression
   @Description(
         "SCRUM-2-S03 / AC3: a duplicate name is rejected without replacing the original identity or description.")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = OrangeUiLogin.class)
   @Journey(value = Preconditions.Data.ORIGINAL_SKILL, journeyData = @JourneyData(DataCreator.Data.SKILLS))
   @Ripper(targets = DataCleaner.Data.OWNED_SKILLS)
   void duplicateName_preservesOriginalSkill(Quest quest) {
      var scenario = retrieve(PRE_ARGUMENTS, DataCreator.SKILLS, SkillScenario.class);
      quest
            .use(RING_OF_SKILLS)
            .add(scenario.replacement().withName(scenario.original().getName()))
            .verifyDuplicate(scenario.original())
            .complete();
   }

   @Test
   @Regression
   @Description(
         "SCRUM-2-S04 / AC4: editing preserves the original identifier and updates response, list, form and storage.")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = OrangeUiLogin.class)
   @InterceptRequests(requestUrlSubStrings = RequestsInterceptor.Data.SKILLS)
   @Journey(value = Preconditions.Data.ORIGINAL_SKILL, journeyData = @JourneyData(DataCreator.Data.SKILLS))
   @Ripper(targets = DataCleaner.Data.OWNED_SKILLS)
   void editSkill_preservesIdentityAndUpdatesValues(Quest quest) {
      var scenario = retrieve(PRE_ARGUMENTS, DataCreator.SKILLS, SkillScenario.class);
      quest
            .use(RING_OF_SKILLS)
            .edit(scenario.original())
            .submit(scenario.replacement())
            .verifySuccess()
            .verifyUpdateResponse(scenario.replacement())
            .verifyOldNameAbsent(scenario.original())
            .verifyListed(scenario.replacement(), 1)
            .reopen(scenario.replacement())
            .complete();
   }

   @Test
   @Regression
   @Description(
         "SCRUM-2-S05 / AC5: confirming deletion removes only the owned unassigned target and preserves a control.")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = OrangeUiLogin.class)
   @Journey(value = Preconditions.Data.TARGET_AND_CONTROL, journeyData = @JourneyData(DataCreator.Data.SKILLS))
   @Ripper(targets = DataCleaner.Data.OWNED_SKILLS)
   void deleteSkill_preservesControlSkill(Quest quest) {
      var scenario = retrieve(PRE_ARGUMENTS, DataCreator.SKILLS, SkillScenario.class);
      quest
            .use(RING_OF_SKILLS)
            .delete(scenario.original())
            .verifySuccess()
            .verifyDeleted(scenario.original())
            .verifyListed(scenario.control(), 1)
            .verifyControlUnchanged(scenario.control())
            .complete();
   }
}
