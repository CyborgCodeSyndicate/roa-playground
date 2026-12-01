package io.cyborgcode.playground.ui;

import static io.cyborgcode.playground.base.Rings.RING_OF_UI;

import io.cyborgcode.playground.api.authentication.OrangeApiLogin;
import io.cyborgcode.playground.data.cleaner.DataCleaner;
import io.cyborgcode.playground.data.creator.DataCreator;
import io.cyborgcode.playground.data.creator.EmployeeFixture;
import io.cyborgcode.playground.preconditions.Preconditions;
import io.cyborgcode.playground.ui.authentication.AdminCredentials;
import io.cyborgcode.playground.ui.authentication.OrangeUiLogin;
import io.cyborgcode.playground.ui.elements.ButtonFields;
import io.cyborgcode.playground.ui.elements.Screens;
import io.cyborgcode.playground.ui.elements.SelectFields;
import io.cyborgcode.roa.api.annotations.API;
import io.cyborgcode.roa.api.annotations.AuthenticateViaApi;
import io.cyborgcode.roa.framework.annotation.Journey;
import io.cyborgcode.roa.framework.annotation.JourneyData;
import io.cyborgcode.roa.framework.annotation.Regression;
import io.cyborgcode.roa.framework.annotation.Ripper;
import io.cyborgcode.roa.framework.base.BaseQuest;
import io.cyborgcode.roa.framework.quest.Quest;
import io.cyborgcode.roa.framework.quest.QuestHolder;
import io.cyborgcode.roa.ui.annotations.AuthenticateViaUi;
import io.cyborgcode.roa.ui.annotations.UI;
import io.qameta.allure.Description;
import org.junit.jupiter.api.Test;

@UI
@API
class WorkShiftSelectTest extends BaseQuest {
   @Test
   @Regression
   @Description(
         "The work shift autocomplete retains both independently selected, test-owned employees.")
   @AuthenticateViaUi(
         credentials = AdminCredentials.class,
         type = OrangeUiLogin.class,
         cacheCredentials = true)
   @AuthenticateViaApi(
         credentials = AdminCredentials.class,
         type = OrangeApiLogin.class,
         cacheCredentials = true)
   @Journey(
         value = Preconditions.Data.CREATE_EMPLOYEES,
         journeyData = @JourneyData(DataCreator.Data.EMPLOYEES))
   @Ripper(targets = DataCleaner.Data.OWNED_EMPLOYEES)
   void workShiftEmployees_retainsBothSelectedOptions(Quest quest) {
      var pair = EmployeeFixture.owned(QuestHolder.get());
      String first = pair.getFirst().displayName();
      String second = pair.getSecond().displayName();
      quest
            .use(RING_OF_UI)
            .open(Screens.ADD_WORK_SHIFT)
            .select()
            .selectOptions(SelectFields.WORK_SHIFT_EMPLOYEES, first, second)
            .select()
            .validateSelectedOptions(SelectFields.WORK_SHIFT_EMPLOYEES, first, second)
            .button()
            .click(ButtonFields.CANCEL)
            .drop()
            .complete();
   }
}
