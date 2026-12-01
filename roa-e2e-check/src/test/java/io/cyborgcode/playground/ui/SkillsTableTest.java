package io.cyborgcode.playground.ui;

import io.cyborgcode.playground.api.authentication.OrangeApiLogin;
import io.cyborgcode.playground.data.cleaner.DataCleaner;
import io.cyborgcode.playground.data.creator.DataCreator;
import io.cyborgcode.playground.data.test_data.AdminCredentials;
import io.cyborgcode.playground.data.test_data.SkillData;
import io.cyborgcode.playground.preconditions.Preconditions;
import io.cyborgcode.playground.ui.authentication.OrangeUiLogin;
import io.cyborgcode.playground.ui.elements.ButtonFields;
import io.cyborgcode.playground.ui.elements.CheckboxFields;
import io.cyborgcode.playground.ui.elements.InputFields;
import io.cyborgcode.playground.ui.elements.Screens;
import io.cyborgcode.playground.ui.model.SkillRow;
import io.cyborgcode.roa.api.annotations.API;
import io.cyborgcode.roa.api.annotations.AuthenticateViaApi;
import io.cyborgcode.roa.framework.annotation.Journey;
import io.cyborgcode.roa.framework.annotation.JourneyData;
import io.cyborgcode.roa.framework.annotation.Regression;
import io.cyborgcode.roa.framework.annotation.Ripper;
import io.cyborgcode.roa.framework.base.BaseQuest;
import io.cyborgcode.roa.framework.quest.Quest;
import io.cyborgcode.roa.ui.annotations.AuthenticateViaUi;
import io.cyborgcode.roa.ui.annotations.UI;
import io.cyborgcode.roa.ui.validator.TableAssertionTypes;
import io.cyborgcode.roa.ui.validator.UiTablesAssertionTarget;
import io.cyborgcode.roa.validator.core.Assertion;
import io.qameta.allure.Description;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.Stream;

import static io.cyborgcode.playground.api.AppEndpoints.CREATE_SKILL;
import static io.cyborgcode.playground.api.ResponsePaths.NAME;
import static io.cyborgcode.playground.base.Rings.RING_OF_UI;
import static io.cyborgcode.playground.ui.elements.Tables.*;
import static io.cyborgcode.roa.api.storage.DataExtractorsApi.responseBodyExtraction;
import static io.cyborgcode.roa.ui.storage.DataExtractorsUi.tableRowExtractor;
import static io.cyborgcode.roa.ui.validator.TableAssertionTypes.*;
import static io.cyborgcode.roa.ui.validator.UiTablesAssertionTarget.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

@UI
@API
class SkillsTableTest extends BaseQuest {
    @Test
    @Regression
    @Description("Read both owned skills, project table and row values, and exercise edit and delete actions from their cells.")
    @AuthenticateViaApi(credentials = AdminCredentials.class, type = OrangeApiLogin.class, cacheCredentials = true)
    @AuthenticateViaUi(credentials = AdminCredentials.class, type = OrangeUiLogin.class, cacheCredentials = true)
    @Journey(value = Preconditions.Data.CREATE_SKILL, journeyData = @JourneyData(DataCreator.Data.SKILL), order = 1)
    @Journey(value = Preconditions.Data.CREATE_SKILL, journeyData = @JourneyData(DataCreator.Data.SECOND_SKILL), order = 2)
    @Ripper(targets = DataCleaner.Data.OWNED_SKILLS)
    void skillsTable_readsAndActsOnOwnedRows(Quest quest) {
        List<String> names = Stream.of(name(1), name(2)).sorted().toList();
        String first = names.get(0);
        String second = names.get(1);
        String description = SkillData.config().description();
        quest.use(RING_OF_UI).open(Screens.SKILLS)
                .getTable().readTable(SKILLS)
                .getTable().validate(SKILLS,
                        check(TABLE_VALUES, TABLE_NOT_EMPTY, true),
                        check(TABLE_VALUES, TABLE_ROW_COUNT, 2),
                        check(TABLE_VALUES, EVERY_ROW_CONTAINS_VALUES, List.of(description)),
                        check(TABLE_VALUES, TABLE_DOES_NOT_CONTAIN_ROW, List.of("No such test fixture")),
                        check(TABLE_VALUES, ALL_ROWS_ARE_UNIQUE, true),
                        check(TABLE_VALUES, NO_EMPTY_CELLS, false),
                        check(TABLE_VALUES, COLUMN_VALUES_ARE_UNIQUE, 1))
                .getTable().readTable(SKILLS, SKILL_NAME, SKILL_DESCRIPTION)
                .getTable().validate(SKILLS, check(TABLE_VALUES, TABLE_DATA_MATCHES_EXPECTED,
                        List.of(List.of(first, description), List.of(second, description))))
                .validate(() -> assertEquals(second, retrieve(tableRowExtractor(SKILLS, 1), SkillRow.class)
                        .getName().getText()))
                .getTable().readTable(SKILLS, 2, 2)
                .validate(() -> assertEquals(second, row().getName().getText()))
                .getTable().readTable(SKILLS, 1, 1, SKILL_NAME)
                .validate(() -> assertEquals(first, row().getName().getText()))
                .getTable().readRow(SKILLS, 1)
                .getTable().validate(SKILLS,
                        check(ROW_VALUES, ROW_NOT_EMPTY, true),
                        check(ROW_VALUES, ROW_CONTAINS_VALUES, List.of(first, description)))
                .getTable().readRow(SKILLS, List.of(second))
                .validate(() -> assertEquals(second, row(second).getName().getText()))
                .getTable().readRow(SKILLS, 1, SKILL_NAME)
                .validate(() -> assertEquals(first, row().getName().getText()))
                .getTable().readRow(SKILLS, List.of(second), SKILL_NAME, SKILL_DESCRIPTION)
                .validate(() -> assertEquals(description, row(second).getDescription().getText()))
                .getTable().clickElementInCell(SKILLS, 1, SKILL_EDIT)
                .awaitSkillName(first)
                .getInputField().validateValue(InputFields.NAME, first)
                .getButtonField().click(ButtonFields.CANCEL)
                .awaitSkillList()
                .getTable().clickElementInCell(SKILLS, List.of(second), SkillRow.editAction())
                .awaitSkillName(second)
                .getInputField().validateValue(InputFields.NAME, second)
                .getButtonField().click(ButtonFields.CANCEL)
                .awaitSkillList()
                .getTable().readTable(SKILLS, SKILL_EDIT)
                .getTable().validate(SKILLS, check(TABLE_ELEMENTS, ALL_CELLS_ENABLED, true),
                        check(TABLE_ELEMENTS, ALL_CELLS_CLICKABLE, true))
                .getCheckboxField().select(CheckboxFields.FIRST_SKILL)
                .getCheckboxField().validateIsSelected(CheckboxFields.FIRST_SKILL)
                .getCheckboxField().deSelect(CheckboxFields.FIRST_SKILL)
                .getTable().clickElementInCell(SKILLS, List.of(first), SKILL_DELETE)
                .cancelSkillDeletion()
                .getTable().clickElementInCell(SKILLS, 2, SkillRow.deleteAction())
                .cancelSkillDeletion()
                .getTable().clickElementInCell(SKILLS, List.of(second), SKILL_DELETE, 1)
                .cancelSkillDeletion()
                .getTable().clickElementInCell(SKILLS, 2, SKILL_EDIT, 1)
                .awaitSkillName(second)
                .getButtonField().click(ButtonFields.CANCEL)
                .awaitSkillList()
                .drop().complete();
    }

    private SkillRow row(String... indicator) {
        return retrieve(tableRowExtractor(SKILLS, indicator), SkillRow.class);
    }

    private String name(int index) {
        return retrieve(responseBodyExtraction(CREATE_SKILL, NAME.path()), index, String.class);
    }

    private static Assertion check(UiTablesAssertionTarget target, TableAssertionTypes type, Object expected) {
        return Assertion.builder().target(target).type(type).expected(expected).soft(true).build();
    }
}
