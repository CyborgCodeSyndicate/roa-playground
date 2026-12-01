package io.cyborgcode.playground.ui;

import static io.cyborgcode.playground.base.Rings.RING_OF_DB;
import static io.cyborgcode.playground.base.Rings.RING_OF_UI;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.cyborgcode.playground.db.queries.SkillQueries;
import io.cyborgcode.playground.ui.authentication.AdminCredentials;
import io.cyborgcode.playground.ui.authentication.OrangeUiLogin;
import io.cyborgcode.playground.ui.elements.ButtonFields;
import io.cyborgcode.playground.ui.elements.NavigationList;
import io.cyborgcode.playground.ui.elements.RadioFields;
import io.cyborgcode.playground.ui.elements.Screens;
import io.cyborgcode.playground.ui.elements.SelectFields;
import io.cyborgcode.playground.ui.elements.ToggleFields;
import io.cyborgcode.roa.db.annotations.DB;
import io.cyborgcode.roa.db.storage.StorageKeysDb;
import io.cyborgcode.roa.framework.annotation.Regression;
import io.cyborgcode.roa.framework.base.BaseQuest;
import io.cyborgcode.roa.framework.quest.Quest;
import io.cyborgcode.roa.ui.annotations.AuthenticateViaUi;
import io.cyborgcode.roa.ui.annotations.UI;
import io.cyborgcode.roa.ui.util.strategy.Strategy;
import io.qameta.allure.Description;
import java.util.List;
import org.junit.jupiter.api.Test;

@UI
@DB
class OrangeControlsTest extends BaseQuest {
   @Test
   @Regression
   @Description(
         "Choose a country by strategy and by its label, then return to the previously visited"
               + " dashboard.")
   @AuthenticateViaUi(
         credentials = AdminCredentials.class,
         type = OrangeUiLogin.class,
         cacheCredentials = true)
   void locationCountry_selectsAndStoresOptions(Quest quest) {
      quest
            .use(RING_OF_DB)
            .query(SkillQueries.COUNTRY_COUNT, "$[0].country_count", Integer.class)
            .drop();
      int countryRows = retrieve(StorageKeysDb.DB, SkillQueries.COUNTRY_COUNT, Integer.class);
      quest
            .use(RING_OF_UI)
            .open(Screens.ADD_LOCATION)
            .select()
            .validateAvailableOptions(SelectFields.COUNTRY, countryRows + 1)
            .select()
            .getAvailableOptions(SelectFields.COUNTRY)
            .validate(() ->
                  assertTrue(
                        DefaultStorage.retrieve(SelectFields.COUNTRY, List.class).contains("Canada")))
            .select()
            .selectOptions(SelectFields.COUNTRY, Strategy.FIRST)
            .select()
            .validateSelectedOptions(SelectFields.COUNTRY, "Afghanistan")
            .select()
            .validateIsOptionEnabled(SelectFields.COUNTRY, "Canada")
            .select()
            .selectOption(SelectFields.COUNTRY, "Canada")
            .select()
            .validateSelectedOptions(SelectFields.COUNTRY, "Canada")
            .browser()
            .back()
            .awaitScreen(Screens.DASHBOARD)
            .browser()
            .forward()
            .awaitScreen(Screens.ADD_LOCATION)
            .browser()
            .refresh()
            .select()
            .validateSelectedOptions(SelectFields.COUNTRY, "-- Select --")
            .browser()
            .openNewTab()
            .browser()
            .switchToWindow("OrangeHRM")
            .awaitScreen(Screens.ADD_LOCATION)
            .browser()
            .switchToNewTab()
            .open(Screens.DASHBOARD)
            .browser()
            .closeCurrentTab()
            .awaitScreen(Screens.ADD_LOCATION)
            .drop()
            .complete();
   }

   @Test
   @Regression
   @Description(
         "Changing an unsaved leave-type setting switches the selected radio and the navigation list"
               + " remains usable.")
   @AuthenticateViaUi(
         credentials = AdminCredentials.class,
         type = OrangeUiLogin.class,
         cacheCredentials = true)
   void leaveTypeForm_changesRadioAndCanReturnThroughMenu(Quest quest) {
      quest
            .use(RING_OF_UI)
            .open(Screens.ADD_LEAVE_TYPE)
            .radio()
            .validateIsSelected(RadioFields.ENTITLEMENT_NO)
            .radio()
            .select(RadioFields.ENTITLEMENT_YES)
            .radio()
            .validateIsSelected(RadioFields.ENTITLEMENT_YES)
            .radio()
            .validateIsNotSelected(RadioFields.ENTITLEMENT_NO)
            .button()
            .click(ButtonFields.CANCEL)
            .awaitScreen(Screens.LEAVE_TYPES)
            .list()
            .select(NavigationList.MAIN, Screens.DASHBOARD.path())
            .awaitScreen(Screens.DASHBOARD)
            .list()
            .validateIsSelected(NavigationList.MAIN, Screens.DASHBOARD.path())
            .drop()
            .complete();
   }

   @Test
   @Regression
   @Description(
         "The create-login toggle on the add employee form can be enabled and disabled without"
               + " creating an employee.")
   @AuthenticateViaUi(
         credentials = AdminCredentials.class,
         type = OrangeUiLogin.class,
         cacheCredentials = true)
   void addEmployeeLoginToggle_canBeReversedBeforeSaving(Quest quest) {
      quest
            .use(RING_OF_UI)
            .open(Screens.ADD_EMPLOYEE)
            .toggle()
            .validateIsDeactivated(ToggleFields.CREATE_LOGIN)
            .toggle()
            .activate(ToggleFields.CREATE_LOGIN)
            .toggle()
            .validateIsActivated(ToggleFields.CREATE_LOGIN)
            .toggle()
            .deactivate(ToggleFields.CREATE_LOGIN)
            .toggle()
            .validateIsDeactivated(ToggleFields.CREATE_LOGIN)
            .button()
            .click(ButtonFields.CANCEL)
            .drop()
            .complete();
   }
}
