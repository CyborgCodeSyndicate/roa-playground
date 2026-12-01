package io.cyborgcode.playground.ui;

import io.cyborgcode.playground.ui.elements.Screens;
import io.cyborgcode.playground.ui.elements.ButtonFields;
import io.cyborgcode.playground.ui.elements.InputFields;
import io.cyborgcode.playground.ui.elements.SkillDialog;
import io.cyborgcode.playground.ui.elements.Tables;
import io.cyborgcode.playground.ui.interceptor.OrangeRequests;
import io.cyborgcode.playground.api.authentication.OrangeApiLogin;
import io.cyborgcode.playground.data.test_data.AdminCredentials;
import io.cyborgcode.roa.api.authentication.AuthenticationKey;
import io.cyborgcode.roa.framework.quest.SuperQuest;
import io.cyborgcode.roa.ui.components.interceptor.ApiResponse;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.ui.service.fluent.UiServiceFluent;
import io.cyborgcode.roa.ui.storage.StorageKeysUi;
import org.springframework.core.ParameterizedTypeReference;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.decorators.Decorated;

import java.util.List;
import java.util.Map;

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

    public AppUiService openAuthenticatedResponse(OrangeRequests request) {
        var credentials = new AdminCredentials();
        var key = new AuthenticationKey(credentials.username(), credentials.password(), OrangeApiLogin.class);
        var session = new OrangeApiLogin().getAuthentication(key);
        if (session == null) {
            throw new IllegalStateException("Initialize the OrangeHRM API session before browser interception.");
        }
        var chrome = (ChromeDriver) ((Decorated<?>) getDriver().getOriginal()).getOriginal();
        // rc-3 stores every CDP response in an unsynchronized history. Use one real JSON navigation.
        chrome.executeCdpCommand("Network.setBlockedURLs", Map.of("urls", List.of("*favicon.ico")));
        for (String pair : session.getValue().split("; ")) {
            String[] parts = pair.split("=", 2);
            try {
                var result = chrome.executeCdpCommand("Network.setCookie", Map.of(
                        "url", request.urlPrefix(), "path", "/", "name", parts[0], "value", parts[1]));
                if (Boolean.FALSE.equals(result.get("success"))) {
                    throw new IllegalStateException("Chrome rejected the OrangeHRM session.");
                }
            } catch (WebDriverException ignored) {
                // Selenium command diagnostics can contain the cookie value.
                throw new IllegalStateException("Chrome could not initialize the OrangeHRM session.");
            }
        }
        return getNavigation().navigate(request.urlPrefix());
    }

    public AppUiService awaitResponse(OrangeRequests request) {
        ApiResponse captured = getDriver().getWait().until(driver -> {
            List<ApiResponse> responses = quest.getStorage().sub(StorageKeysUi.UI)
                    .get(StorageKeysUi.RESPONSES, new ParameterizedTypeReference<>() { });
            return responses == null ? null : responses.stream()
                    .filter(response -> response.getUrl().startsWith(request.urlPrefix())
                            && "GET".equals(response.getMethod()) && response.getBody() != null)
                    .findFirst().orElse(null);
        });
        if (captured.getBody().startsWith("Error retrieving response body:")) {
            // responseReceived can arrive before the JSON document is available to the CDP body command.
            // Use the completed document from the same browser request and keep ROA's recorded status and URL.
            String body = getDriver().getWait().until(ExpectedConditions.visibilityOfElementLocated(
                    By.cssSelector("body > pre"))).getText();
            captured.setBody(body);
        }
        return this;
    }
}
