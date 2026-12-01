package io.cyborgcode.playground.ui;

import io.cyborgcode.playground.data.test_data.AdminCredentials;
import io.cyborgcode.playground.db.SkillQueries;
import io.cyborgcode.playground.ui.authentication.OrangeUiLogin;
import io.cyborgcode.playground.ui.elements.ButtonFields;
import io.cyborgcode.playground.ui.elements.NavigationList;
import io.cyborgcode.playground.ui.elements.RadioFields;
import io.cyborgcode.playground.ui.elements.Screens;
import io.cyborgcode.playground.ui.elements.SelectFields;
import io.cyborgcode.playground.ui.elements.ToggleFields;
import io.cyborgcode.roa.framework.annotation.Regression;
import io.cyborgcode.roa.db.annotations.DB;
import io.cyborgcode.roa.db.storage.StorageKeysDb;
import io.cyborgcode.roa.framework.base.BaseQuest;
import io.cyborgcode.roa.framework.quest.Quest;
import io.cyborgcode.roa.ui.annotations.AuthenticateViaUi;
import io.cyborgcode.roa.ui.annotations.UI;
import io.cyborgcode.roa.ui.util.strategy.Strategy;
import io.qameta.allure.Description;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.cyborgcode.playground.base.Rings.RING_OF_UI;
import static io.cyborgcode.playground.base.Rings.RING_OF_DB;
import static org.junit.jupiter.api.Assertions.assertTrue;

@UI
@DB
class OrangeControlsTest extends BaseQuest {
    @Test
    @Regression
    @Description("Choose a country by strategy and by its label, then return to the previously visited dashboard.")
    @AuthenticateViaUi(credentials = AdminCredentials.class, type = OrangeUiLogin.class, cacheCredentials = true)
    void locationCountry_selectsAndStoresOptions(Quest quest) {
        quest.use(RING_OF_DB).query(SkillQueries.COUNTRY_COUNT, "$[0].country_count", Integer.class).drop();
        int countryRows = retrieve(StorageKeysDb.DB, SkillQueries.COUNTRY_COUNT, Integer.class);
        quest.use(RING_OF_UI).open(Screens.ADD_LOCATION)
                .getSelectField().validateAvailableOptions(SelectFields.COUNTRY, countryRows + 1)
                .getSelectField().getAvailableOptions(SelectFields.COUNTRY)
                .validate(() -> assertTrue(DefaultStorage.retrieve(SelectFields.COUNTRY, List.class).contains("Canada")))
                .getSelectField().selectOptions(SelectFields.COUNTRY, Strategy.FIRST)
                .getSelectField().validateSelectedOptions(SelectFields.COUNTRY, "Afghanistan")
                .getSelectField().validateIsOptionEnabled(SelectFields.COUNTRY, "Canada")
                .getSelectField().selectOption(SelectFields.COUNTRY, "Canada")
                .getSelectField().validateSelectedOptions(SelectFields.COUNTRY, "Canada")
                .getNavigation().back()
                .awaitScreen(Screens.DASHBOARD)
                .getNavigation().forward()
                .awaitScreen(Screens.ADD_LOCATION)
                .getNavigation().refresh()
                .getSelectField().validateSelectedOptions(SelectFields.COUNTRY, "-- Select --")
                .getNavigation().openNewTab()
                .getNavigation().switchToWindow("OrangeHRM")
                .awaitScreen(Screens.ADD_LOCATION)
                .getNavigation().switchToNewTab()
                .open(Screens.DASHBOARD)
                .getNavigation().closeCurrentTab()
                .awaitScreen(Screens.ADD_LOCATION)
                .drop().complete();
    }

    @Test
    @Regression
    @Description("Changing an unsaved leave-type setting switches the selected radio and the navigation list remains usable.")
    @AuthenticateViaUi(credentials = AdminCredentials.class, type = OrangeUiLogin.class, cacheCredentials = true)
    void leaveTypeForm_changesRadioAndCanReturnThroughMenu(Quest quest) {
        quest.use(RING_OF_UI).open(Screens.ADD_LEAVE_TYPE)
                .getRadioField().validateIsSelected(RadioFields.ENTITLEMENT_NO)
                .getRadioField().select(RadioFields.ENTITLEMENT_YES)
                .getRadioField().validateIsSelected(RadioFields.ENTITLEMENT_YES)
                .getRadioField().validateIsNotSelected(RadioFields.ENTITLEMENT_NO)
                .getButtonField().click(ButtonFields.CANCEL)
                .awaitScreen(Screens.LEAVE_TYPES)
                .getListField().select(NavigationList.MAIN, Screens.DASHBOARD.path())
                .awaitScreen(Screens.DASHBOARD)
                .getListField().validateIsSelected(NavigationList.MAIN, Screens.DASHBOARD.path())
                .drop().complete();
    }

    @Test
    @Regression
    @Description("The create-login toggle on the add employee form can be enabled and disabled without creating an employee.")
    @AuthenticateViaUi(credentials = AdminCredentials.class, type = OrangeUiLogin.class, cacheCredentials = true)
    void addEmployeeLoginToggle_canBeReversedBeforeSaving(Quest quest) {
        quest.use(RING_OF_UI).open(Screens.ADD_EMPLOYEE)
                .getToggleField().validateIsDeactivated(ToggleFields.CREATE_LOGIN)
                .getToggleField().activate(ToggleFields.CREATE_LOGIN)
                .getToggleField().validateIsActivated(ToggleFields.CREATE_LOGIN)
                .getToggleField().deactivate(ToggleFields.CREATE_LOGIN)
                .getToggleField().validateIsDeactivated(ToggleFields.CREATE_LOGIN)
                .getButtonField().click(ButtonFields.CANCEL)
                .drop().complete();
    }
}
