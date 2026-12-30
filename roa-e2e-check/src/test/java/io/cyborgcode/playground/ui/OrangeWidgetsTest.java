package io.cyborgcode.playground.ui;

import static io.cyborgcode.playground.base.Rings.RING_OF_UI;

import io.cyborgcode.playground.ui.authentication.AdminCredentials;
import io.cyborgcode.playground.ui.authentication.OrangeUiLogin;
import io.cyborgcode.playground.ui.elements.AccordionFields;
import io.cyborgcode.playground.ui.elements.ButtonFields;
import io.cyborgcode.playground.ui.elements.LoaderFields;
import io.cyborgcode.playground.ui.elements.Screens;
import io.cyborgcode.playground.ui.elements.TabFields;
import io.cyborgcode.roa.framework.annotation.Regression;
import io.cyborgcode.roa.framework.base.BaseQuest;
import io.cyborgcode.roa.framework.quest.Quest;
import io.cyborgcode.roa.ui.annotations.AuthenticateViaUi;
import io.cyborgcode.roa.ui.annotations.UI;
import io.qameta.allure.Description;
import org.junit.jupiter.api.Test;

@UI
class OrangeWidgetsTest extends BaseQuest {
   @Test
   @Regression
   @Description("The leave list filter can be collapsed and expanded while the list is loading.")
   @AuthenticateViaUi(
         credentials = AdminCredentials.class,
         type = OrangeUiLogin.class,
         cacheCredentials = true)
   void leaveFilters_canBeCollapsedAndReopened(Quest quest) {
      quest
            .use(RING_OF_UI)
            .open(Screens.LEAVE_LIST)
            .loader()
            .waitToBeRemoved(LoaderFields.FORM, 10)
            .loader()
            .validateIsHidden(LoaderFields.FORM)
            .accordion()
            .collapse(AccordionFields.LEAVE_FILTER)
            .button()
            .validateIsHidden(ButtonFields.LEAVE_SEARCH)
            .accordion()
            .expand(AccordionFields.LEAVE_FILTER)
            .button()
            .validateIsVisible(ButtonFields.LEAVE_SEARCH)
            .drop()
            .complete();
   }

   @Test
   @Regression
   @Description(
         "The mobile Buzz view switches the active tab from newsfeed to anniversaries and back.")
   @AuthenticateViaUi(
         credentials = AdminCredentials.class,
         type = OrangeUiLogin.class,
         cacheCredentials = true)
   void mobileBuzz_switchesBetweenPanels(Quest quest) {
      quest
            .use(RING_OF_UI)
            .openMobile(Screens.BUZZ)
            .tab()
            .validateIsSelected(TabFields.NEWSFEED)
            .tab()
            .click(TabFields.ANNIVERSARIES)
            .tab()
            .validateIsSelected(TabFields.ANNIVERSARIES)
            .tab()
            .validateIsNotSelected(TabFields.NEWSFEED)
            .tab()
            .click(TabFields.NEWSFEED)
            .tab()
            .validateIsSelected(TabFields.NEWSFEED)
            .drop()
            .complete();
   }
}
