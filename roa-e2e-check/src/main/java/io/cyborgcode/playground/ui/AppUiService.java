package io.cyborgcode.playground.ui;

import io.cyborgcode.playground.ui.elements.Screens;
import io.cyborgcode.playground.ui.elements.ButtonFields;
import io.cyborgcode.playground.ui.elements.InputFields;
import io.cyborgcode.playground.ui.elements.SkillDialog;
import io.cyborgcode.playground.ui.elements.Tables;
import io.cyborgcode.roa.framework.quest.SuperQuest;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.ui.service.fluent.UiServiceFluent;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.util.List;

import static io.cyborgcode.roa.ui.config.UiConfigHolder.getUiConfig;

public final class AppUiService extends UiServiceFluent<AppUiService> {
    public static final Dimension DESKTOP_SIZE = new Dimension(1600, 1100);

    public AppUiService(SmartWebDriver driver, SuperQuest quest) {
        super(driver);
        this.quest = quest;
        postQuestSetupInitialization();
    }

    public AppUiService open(Screens screen) {
        getNavigation().navigate(getUiConfig().baseUrl() + screen.path());
        getDriver().manage().window().setSize(DESKTOP_SIZE);
        return this;
    }

    public AppUiService openMobile(Screens screen) {
        open(screen);
        getDriver().manage().window().setSize(new Dimension(515, 900));
        return getNavigation().refresh();
    }

    public AppUiService awaitScreen(Screens screen) {
        getDriver().getWait().until(ExpectedConditions.urlContains(screen.path()));
        return this;
    }

    public AppUiService awaitSkillList() {
        awaitScreen(Screens.SKILLS);
        getDriver().getWait().until(ExpectedConditions.visibilityOfElementLocated(ButtonFields.ADD.locator()));
        return this;
    }

    public AppUiService awaitSkillName(String name) {
        getDriver().getWait().until(ExpectedConditions.textToBePresentInElementValue(InputFields.NAME.locator(), name));
        return this;
    }

    public AppUiService awaitEmployeeIds(List<String> expected, boolean exactResults) {
        By cells = By.cssSelector(Tables.CARD_ROWS + " > " + Tables.ID_CELL);
        getDriver().getWait().until(ExpectedConditions.refreshed(driver -> {
            var ids = driver.findElements(cells).stream().map(WebElement::getText)
                    .filter(id -> exactResults || expected.contains(id)).toList();
            return ids.equals(expected);
        }));
        return this;
    }

    public AppUiService cancelSkillDeletion() {
        getDriver().getWait().until(ExpectedConditions.elementToBeClickable(SkillDialog.CANCEL));
        getModalField().validateIsOpened(SkillDialog.DELETE_CONFIRMATION)
                .getModalField().close(SkillDialog.DELETE_CONFIRMATION);
        getDriver().getWait().until(ExpectedConditions.invisibilityOfElementLocated(SkillDialog.DIALOG));
        return getModalField().validateIsClosed(SkillDialog.DELETE_CONFIRMATION);
    }

}
