package io.cyborgcode.playground.service;

import io.cyborgcode.playground.api.dto.SkillDraft;
import io.cyborgcode.playground.api.dto.SkillIds;
import io.cyborgcode.playground.api.dto.SkillResponse;
import io.cyborgcode.playground.db.SkillQueries;
import io.cyborgcode.playground.ui.elements.ButtonFields;
import io.cyborgcode.playground.ui.elements.AlertFields;
import io.cyborgcode.playground.ui.elements.Screens;
import io.cyborgcode.roa.api.storage.StorageKeysApi;
import io.cyborgcode.roa.framework.annotation.Ring;
import io.cyborgcode.roa.framework.chain.FluentService;
import io.restassured.response.Response;

import java.util.List;

import static io.cyborgcode.playground.api.ApiAssertions.status;
import static io.cyborgcode.playground.api.AppEndpoints.*;
import static io.cyborgcode.playground.api.ResponsePaths.ITEM_NAMES;
import static io.cyborgcode.playground.base.Rings.RING_OF_API;
import static io.cyborgcode.playground.base.Rings.RING_OF_DB;
import static io.cyborgcode.playground.db.DbAssertions.rows;
import static io.cyborgcode.playground.base.Rings.RING_OF_UI;
import static org.apache.http.HttpStatus.SC_OK;
import static org.junit.jupiter.api.Assertions.assertFalse;

@Ring("OrangeHRM skills")
public class SkillRing extends FluentService {
    private enum State {
        OWNED_SKILL
    }

    public SkillRing own(SkillDraft skill) {
        quest.getStorage().put(State.OWNED_SKILL, skill.name());
        return this;
    }

    public SkillRing create(SkillDraft skill) {
        own(skill);
        quest.use(RING_OF_API).requestAndValidate(CREATE_SKILL, skill, status(SC_OK));
        return this;
    }

    public SkillRing createViaUi(SkillDraft skill) {
        own(skill);
        quest.use(RING_OF_UI)
                .open(Screens.SKILLS)
                .getButtonField().click(ButtonFields.ADD)
                .getInsertionService().insertData(skill)
                .getButtonField().click(ButtonFields.SAVE)
                .getAlertField().validateValue(AlertFields.SAVED, "Success")
                .awaitScreen(Screens.SKILLS);
        return this;
    }

    public SkillRing cleanOwnedSkills() {
        List<String> names = quest.getStorage().getAllByClass(State.OWNED_SKILL, String.class);
        if (names != null) {
            names.stream().distinct().forEach(this::deleteByName);
        }
        return this;
    }

    public SkillRing cleanOwnedDbSkills() {
        List<String> names = quest.getStorage().getAllByClass(State.OWNED_SKILL, String.class);
        if (names != null) {
            var db = quest.use(RING_OF_DB);
            for (String name : names) {
                db.query(SkillQueries.REMOVE.named(name))
                        .queryAndValidate(SkillQueries.FIND.named(name), rows(0));
            }
        }
        return this;
    }

    private void deleteByName(String name) {
        var api = quest.use(RING_OF_API);
        var matching = LIST_SKILLS.withQueryParam(NAME_FILTER, name).withQueryParam(LIMIT, 20);
        api.requestAndValidate(matching, status(SC_OK));
        Response response = quest.getStorage().sub(StorageKeysApi.API).get(LIST_SKILLS, Response.class);
        List<SkillResponse.Skill> results = response.jsonPath().getList("data", SkillResponse.Skill.class);
        List<Integer> ids = results.stream().filter(skill -> skill.name().equals(name))
                .map(SkillResponse.Skill::id).toList();
        if (!ids.isEmpty()) {
            api.requestAndValidate(DELETE_SKILLS, new SkillIds(ids), status(SC_OK))
                    .requestAndValidate(matching, status(SC_OK));
            assertFalse(quest.getStorage().sub(StorageKeysApi.API).get(LIST_SKILLS, Response.class)
                    .jsonPath().getList(ITEM_NAMES.path(), String.class).contains(name),
                    "The owned skill was still listed after cleanup: " + name);
        }
    }
}
