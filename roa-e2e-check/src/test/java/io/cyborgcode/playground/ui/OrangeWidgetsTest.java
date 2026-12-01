package io.cyborgcode.playground.ui;

import io.cyborgcode.playground.ui.elements.*;
import io.cyborgcode.playground.data.test_data.AdminCredentials;
import io.cyborgcode.playground.ui.authentication.OrangeUiLogin;
import io.cyborgcode.roa.framework.annotation.Regression;
import io.cyborgcode.roa.framework.base.BaseQuest;
import io.cyborgcode.roa.framework.quest.Quest;
import io.cyborgcode.roa.ui.annotations.AuthenticateViaUi;
import io.cyborgcode.roa.ui.annotations.UI;
import io.qameta.allure.Description;
import org.junit.jupiter.api.Test;

import static io.cyborgcode.playground.base.Rings.RING_OF_UI;

@UI
class OrangeWidgetsTest extends BaseQuest {
    @Test
    @Regression
    @Description("The leave list filter can be collapsed and expanded while the list is loading.")
    @AuthenticateViaUi(credentials = AdminCredentials.class, type = OrangeUiLogin.class, cacheCredentials = true)
    void leaveFilters_canBeCollapsedAndReopened(Quest quest) {
        quest.use(RING_OF_UI).open(Screens.LEAVE_LIST)
                .getLoaderField().waitToBeRemoved(LoaderFields.FORM, 10)
                .getLoaderField().validateIsHidden(LoaderFields.FORM)
                .getAccordionField().collapse(AccordionFields.LEAVE_FILTER)
                .getButtonField().validateIsHidden(ButtonFields.LEAVE_SEARCH)
                .getAccordionField().expand(AccordionFields.LEAVE_FILTER)
                .getButtonField().validateIsVisible(ButtonFields.LEAVE_SEARCH)
                .drop().complete();
    }

    @Test
    @Regression
    @Description("The mobile Buzz view switches the active tab from newsfeed to anniversaries and back.")
    @AuthenticateViaUi(credentials = AdminCredentials.class, type = OrangeUiLogin.class, cacheCredentials = true)
    void mobileBuzz_switchesBetweenPanels(Quest quest) {
        quest.use(RING_OF_UI).openMobile(Screens.BUZZ)
                .getTabField().validateIsSelected(TabFields.NEWSFEED)
                .getTabField().click(TabFields.ANNIVERSARIES)
                .getTabField().validateIsSelected(TabFields.ANNIVERSARIES)
                .getTabField().validateIsNotSelected(TabFields.NEWSFEED)
                .getTabField().click(TabFields.NEWSFEED)
                .getTabField().validateIsSelected(TabFields.NEWSFEED)
                .drop().complete();
    }
}
