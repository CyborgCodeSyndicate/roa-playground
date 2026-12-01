package io.cyborgcode.playground.ui;

import io.cyborgcode.playground.ui.elements.Screens;
import io.cyborgcode.playground.ui.elements.ButtonFields;
import io.cyborgcode.playground.ui.elements.InputFields;
import io.cyborgcode.playground.ui.elements.SkillDialog;
import io.cyborgcode.playground.ui.interceptor.OrangeRequests;
import io.cyborgcode.roa.framework.quest.SuperQuest;
import io.cyborgcode.roa.ui.components.interceptor.ApiResponse;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.ui.service.fluent.UiServiceFluent;
import io.cyborgcode.roa.ui.storage.StorageKeysUi;
import org.springframework.core.ParameterizedTypeReference;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.Dimension;

import java.util.List;

import static io.cyborgcode.roa.ui.config.UiConfigHolder.getUiConfig;

public final class AppUiService extends UiServiceFluent<AppUiService> {
    public AppUiService(SmartWebDriver driver, SuperQuest quest) {
        super(driver);
        this.quest = quest;
        postQuestSetupInitialization();
    }

    public AppUiService open(Screens screen) {
        getNavigation().navigate(getUiConfig().baseUrl() + screen.path());
        getDriver().manage().window().setSize(ChromeConfiguration.DESKTOP_SIZE);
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

    public AppUiService cancelSkillDeletion() {
        getDriver().waitUntilElementIsShown(SkillDialog.DIALOG, 10);
        getModalField().validateIsOpened(SkillDialog.DELETE_CONFIRMATION)
                .getModalField().close(SkillDialog.DELETE_CONFIRMATION);
        getDriver().waitUntilElementIsRemoved(SkillDialog.DIALOG, 10);
        return getModalField().validateIsClosed(SkillDialog.DELETE_CONFIRMATION);
    }

    public AppUiService awaitResponse(OrangeRequests request) {
        getDriver().getWait().until(driver -> {
            List<ApiResponse> responses = quest.getStorage().sub(StorageKeysUi.UI)
                    .get(StorageKeysUi.RESPONSES, new ParameterizedTypeReference<>() { });
            return responses != null && responses.stream().anyMatch(response ->
                    response.getUrl().startsWith(request.urlPrefix())
                            && "GET".equals(response.getMethod()) && response.getBody() != null);
        });
        return this;
    }
}
