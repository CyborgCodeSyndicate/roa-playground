package io.cyborgcode.roa.usage.common.service;

import static io.cyborgcode.roa.ui.config.UiConfigHolder.getUiConfig;
import static io.cyborgcode.roa.usage.api.ApiAssertions.status;
import static io.cyborgcode.roa.usage.api.AppEndpoints.DELETE_SKILLS;
import static io.cyborgcode.roa.usage.api.AppEndpoints.LIMIT;
import static io.cyborgcode.roa.usage.api.AppEndpoints.LIST_SKILLS;
import static io.cyborgcode.roa.usage.api.AppEndpoints.NAME_FILTER;
import static io.cyborgcode.roa.usage.api.extractors.ApiResponsesJsonPaths.ITEM_IDS;
import static io.cyborgcode.roa.usage.api.extractors.ApiResponsesJsonPaths.ITEM_NAMES;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_API;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_UI;
import static org.apache.http.HttpStatus.SC_OK;

import io.cyborgcode.roa.api.storage.StorageKeysApi;
import io.cyborgcode.roa.framework.annotation.Ring;
import io.cyborgcode.roa.framework.chain.FluentService;
import io.cyborgcode.roa.usage.api.dto.request.SkillIds;
import io.cyborgcode.roa.usage.ui.elements.ButtonFields;
import io.cyborgcode.roa.usage.ui.elements.Screens;
import io.cyborgcode.roa.usage.ui.model.SkillDraft;
import io.restassured.response.Response;
import java.util.List;
import java.util.stream.IntStream;

@Ring("OrangeHRM skills")
public class SkillRing extends FluentService {

    private static final int CLEANUP_PAGE_SIZE = 20;

    private enum State {
        OWNED_SKILL
    }

    /** Creates the skill through the UI form and records it for cleanup. */
    public SkillRing createViaUi(SkillDraft skill) {
        quest.getStorage().put(State.OWNED_SKILL, skill.getName());
        quest.use(RING_OF_UI)
                .browser().navigate(getUiConfig().baseUrl() + Screens.SKILLS.path())
                .button().click(ButtonFields.ADD_SKILL)
                .insertion().insertData(skill)
                .button().click(ButtonFields.SAVE_SKILL);
        return this;
    }

    /** Deletes through the API every skill recorded by this test, tolerating one already gone. */
    public SkillRing cleanOwnedSkills() {
        List<String> names = quest.getStorage().getAllByClass(State.OWNED_SKILL, String.class);
        if (names != null) {
            names.stream().distinct().forEach(this::deleteByName);
        }
        return this;
    }

    private void deleteByName(String name) {
        var api = quest.use(RING_OF_API);
        var matching = LIST_SKILLS.withQueryParam(NAME_FILTER, name).withQueryParam(LIMIT, CLEANUP_PAGE_SIZE);
        api.requestAndValidate(matching, status(SC_OK));
        Response listed = quest.getStorage().sub(StorageKeysApi.API).get(LIST_SKILLS, Response.class);
        List<String> names = listed.jsonPath().getList(ITEM_NAMES.getJsonPath(), String.class);
        List<Integer> ids = listed.jsonPath().getList(ITEM_IDS.getJsonPath(), Integer.class);
        List<Integer> owned = IntStream.range(0, names.size())
                .filter(index -> names.get(index).equals(name))
                .mapToObj(ids::get)
                .toList();
        if (!owned.isEmpty()) {
            api.requestAndValidate(DELETE_SKILLS, new SkillIds(owned), status(SC_OK));
        }
    }
}
