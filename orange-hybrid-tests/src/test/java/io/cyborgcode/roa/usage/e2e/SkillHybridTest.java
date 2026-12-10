package io.cyborgcode.roa.usage.e2e;

import static io.cyborgcode.roa.usage.api.ApiAssertions.body;
import static io.cyborgcode.roa.usage.api.ApiAssertions.status;
import static io.cyborgcode.roa.usage.api.AppEndpoints.LIST_SKILLS;
import static io.cyborgcode.roa.usage.api.AppEndpoints.NAME_FILTER;
import static io.cyborgcode.roa.usage.api.extractors.ApiResponsesJsonPaths.ITEM_DESCRIPTIONS;
import static io.cyborgcode.roa.usage.api.extractors.ApiResponsesJsonPaths.ITEM_NAMES;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_API;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_SKILLS;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;
import static org.apache.http.HttpStatus.SC_OK;

import io.cyborgcode.roa.api.annotations.API;
import io.cyborgcode.roa.framework.annotation.Craft;
import io.cyborgcode.roa.framework.annotation.Ripper;
import io.cyborgcode.roa.framework.annotation.Smoke;
import io.cyborgcode.roa.framework.base.BaseQuest;
import io.cyborgcode.roa.framework.quest.Quest;
import io.cyborgcode.roa.ui.annotations.AuthenticateViaUi;
import io.cyborgcode.roa.ui.annotations.UI;
import io.cyborgcode.roa.usage.api.authentication.BrowserSessionAuthentication;
import io.cyborgcode.roa.usage.common.data.cleaner.DataCleaner;
import io.cyborgcode.roa.usage.common.data.creator.DataCreator;
import io.cyborgcode.roa.usage.ui.authentication.AdminCredentials;
import io.cyborgcode.roa.usage.ui.authentication.OrangeUiLogin;
import io.cyborgcode.roa.usage.ui.model.SkillDraft;
import io.qameta.allure.Description;
import java.util.List;
import org.junit.jupiter.api.Test;

@UI
@API
class SkillHybridTest extends BaseQuest {

    @Test
    @Smoke
    @Description("A skill saved through the OrangeHRM UI form is returned by the REST API with the same "
            + "name and description, using the browser session of the UI login.")
    @AuthenticateViaUi(
            credentials = AdminCredentials.class,
            type = OrangeUiLogin.class,
            cacheCredentials = true)
    @Ripper(targets = DataCleaner.Data.OWNED_SKILLS)
    void skillCreatedInUi_isReturnedByApi(
            Quest quest, @Craft(model = DataCreator.Data.SKILL) SkillDraft skill) {
        var credentials = new AdminCredentials();
        quest
                .use(RING_OF_SKILLS)
                .createViaUi(skill)
                .drop()
                .use(RING_OF_API)
                .authenticate(credentials.username(), credentials.password(), BrowserSessionAuthentication.class)
                .requestAndValidate(
                        LIST_SKILLS.withQueryParam(NAME_FILTER, skill.getName()),
                        status(SC_OK),
                        body(ITEM_NAMES, IS, List.of(skill.getName())),
                        body(ITEM_DESCRIPTIONS, IS, List.of(skill.getDescription())))
                .drop()
                .complete();
    }
}
