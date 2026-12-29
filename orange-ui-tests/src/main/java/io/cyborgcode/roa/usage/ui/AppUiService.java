package io.cyborgcode.roa.usage.ui;

import static io.cyborgcode.roa.ui.config.UiConfigHolder.getUiConfig;

import io.cyborgcode.roa.framework.quest.SuperQuest;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.ui.service.fluent.ButtonServiceFluent;
import io.cyborgcode.roa.ui.service.fluent.InputServiceFluent;
import io.cyborgcode.roa.ui.service.fluent.InsertionServiceFluent;
import io.cyborgcode.roa.ui.service.fluent.InterceptorServiceFluent;
import io.cyborgcode.roa.ui.service.fluent.NavigationServiceFluent;
import io.cyborgcode.roa.ui.service.fluent.SelectServiceFluent;
import io.cyborgcode.roa.ui.service.fluent.UiServiceFluent;
import io.cyborgcode.roa.ui.service.fluent.ValidationServiceFluent;
import io.cyborgcode.roa.ui.service.tables.TableServiceFluent;
import io.cyborgcode.roa.usage.ui.elements.Pages;
import io.cyborgcode.roa.usage.ui.functions.SharedUiFunctions;

public class AppUiService extends UiServiceFluent<AppUiService> {

    public AppUiService(SmartWebDriver driver, SuperQuest quest) {
        super(driver);
        this.quest = quest;
        postQuestSetupInitialization();
    }

    public InputServiceFluent<AppUiService> input() {
        return getInputField();
    }

    public TableServiceFluent<AppUiService> table() {
        return getTable();
    }

    public ButtonServiceFluent<AppUiService> button() {
        return getButtonField();
    }

    public SelectServiceFluent<AppUiService> select() {
        return getSelectField();
    }

    public InterceptorServiceFluent<AppUiService> interceptor() {
        return getInterceptor();
    }

    public InsertionServiceFluent<AppUiService> insertion() {
        return getInsertionService();
    }

    public NavigationServiceFluent<AppUiService> browser() {
        return getNavigation();
    }

    public ValidationServiceFluent<AppUiService> validate() {
        return getValidation();
    }

    /** Opens a page in a desktop window. */
    public AppUiService open(Pages page) {
        getNavigation().navigate(getUiConfig().baseUrl() + page.path());
        SharedUiFunctions.useDesktopWindow(getDriver());
        return this;
    }

    /** Checks the title of the page; validateTextInField misses it behind the empty text node before it. */
    public AppUiService validateHeading(String expected) {
        String heading = SharedUiFunctions.headingOf(getDriver());
        validate(soft -> soft.assertThat(heading).as("Heading of the page").isEqualTo(expected));
        return this;
    }
}
