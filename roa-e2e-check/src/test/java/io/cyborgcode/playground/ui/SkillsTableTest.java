package io.cyborgcode.playground.ui;

import static io.cyborgcode.playground.api.AppEndpoints.CREATE_SKILL;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.NAME;
import static io.cyborgcode.playground.base.Rings.RING_OF_UI;
import static io.cyborgcode.playground.ui.elements.Tables.SKILLS;
import static io.cyborgcode.playground.ui.elements.Tables.SKILL_DELETE;
import static io.cyborgcode.playground.ui.elements.Tables.SKILL_DESCRIPTION;
import static io.cyborgcode.playground.ui.elements.Tables.SKILL_EDIT;
import static io.cyborgcode.playground.ui.elements.Tables.SKILL_NAME;
import static io.cyborgcode.roa.api.storage.DataExtractorsApi.responseBodyExtraction;
import static io.cyborgcode.roa.ui.storage.DataExtractorsUi.tableRowExtractor;
import static io.cyborgcode.roa.ui.validator.TableAssertionTypes.ALL_CELLS_CLICKABLE;
import static io.cyborgcode.roa.ui.validator.TableAssertionTypes.ALL_CELLS_ENABLED;
import static io.cyborgcode.roa.ui.validator.TableAssertionTypes.ALL_ROWS_ARE_UNIQUE;
import static io.cyborgcode.roa.ui.validator.TableAssertionTypes.COLUMN_VALUES_ARE_UNIQUE;
import static io.cyborgcode.roa.ui.validator.TableAssertionTypes.EVERY_ROW_CONTAINS_VALUES;
import static io.cyborgcode.roa.ui.validator.TableAssertionTypes.NO_EMPTY_CELLS;
import static io.cyborgcode.roa.ui.validator.TableAssertionTypes.ROW_CONTAINS_VALUES;
import static io.cyborgcode.roa.ui.validator.TableAssertionTypes.ROW_NOT_EMPTY;
import static io.cyborgcode.roa.ui.validator.TableAssertionTypes.TABLE_DATA_MATCHES_EXPECTED;
import static io.cyborgcode.roa.ui.validator.TableAssertionTypes.TABLE_DOES_NOT_CONTAIN_ROW;
import static io.cyborgcode.roa.ui.validator.TableAssertionTypes.TABLE_NOT_EMPTY;
import static io.cyborgcode.roa.ui.validator.TableAssertionTypes.TABLE_ROW_COUNT;
import static io.cyborgcode.roa.ui.validator.UiTablesAssertionTarget.ROW_VALUES;
import static io.cyborgcode.roa.ui.validator.UiTablesAssertionTarget.TABLE_ELEMENTS;
import static io.cyborgcode.roa.ui.validator.UiTablesAssertionTarget.TABLE_VALUES;
import static org.junit.jupiter.api.Assertions.assertEquals;

import io.cyborgcode.playground.api.authentication.OrangeApiLogin;
import io.cyborgcode.playground.data.cleaner.DataCleaner;
import io.cyborgcode.playground.data.creator.DataCreator;
import io.cyborgcode.playground.data.test_data.Data;
import io.cyborgcode.playground.preconditions.Preconditions;
import io.cyborgcode.playground.ui.authentication.AdminCredentials;
import io.cyborgcode.playground.ui.authentication.OrangeUiLogin;
import io.cyborgcode.playground.ui.elements.ButtonFields;
import io.cyborgcode.playground.ui.elements.CheckboxFields;
import io.cyborgcode.playground.ui.elements.InputFields;
import io.cyborgcode.playground.ui.elements.Screens;
import io.cyborgcode.playground.ui.model.tables.SkillRow;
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
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

@UI
@API
class SkillsTableTest extends BaseQuest {
   @Test
   @Regression
   @Description(
         "Read both owned skills, project table and row values, and exercise edit and delete actions"
               + " from their cells.")
   @AuthenticateViaApi(
         credentials = AdminCredentials.class,
         type = OrangeApiLogin.class,
         cacheCredentials = true)
   @AuthenticateViaUi(
         credentials = AdminCredentials.class,
         type = OrangeUiLogin.class,
         cacheCredentials = true)
   @Journey(
         value = Preconditions.Data.CREATE_SKILL,
         journeyData = @JourneyData(DataCreator.Data.SKILL),
         order = 1)
   @Journey(
         value = Preconditions.Data.CREATE_SKILL,
         journeyData = @JourneyData(DataCreator.Data.SECOND_SKILL),
         order = 2)
   @Ripper(targets = DataCleaner.Data.OWNED_SKILLS)
   void skillsTable_readsAndActsOnOwnedRows(Quest quest) {
      List<String> names = Stream.of(name(1), name(2)).sorted().toList();
      String first = names.get(0);
      String second = names.get(1);
      String description = Data.testData().description();
      quest
            .use(RING_OF_UI)
            .open(Screens.SKILLS)
            .table()
            .readTable(SKILLS)
            .table()
            .validate(
                  SKILLS,
                  check(TABLE_VALUES, TABLE_NOT_EMPTY, true),
                  check(TABLE_VALUES, TABLE_ROW_COUNT, 2),
                  check(TABLE_VALUES, EVERY_ROW_CONTAINS_VALUES, List.of(description)),
                  check(TABLE_VALUES, TABLE_DOES_NOT_CONTAIN_ROW, List.of("No such test fixture")),
                  check(TABLE_VALUES, ALL_ROWS_ARE_UNIQUE, true),
                  check(TABLE_VALUES, NO_EMPTY_CELLS, false),
                  check(TABLE_VALUES, COLUMN_VALUES_ARE_UNIQUE, 1))
            .table()
            .readTable(SKILLS, SKILL_NAME, SKILL_DESCRIPTION)
            .table()
            .validate(
                  SKILLS,
                  check(
                        TABLE_VALUES,
                        TABLE_DATA_MATCHES_EXPECTED,
                        List.of(List.of(first, description), List.of(second, description))))
            .validate(() ->
                  assertEquals(
                        second, retrieve(tableRowExtractor(SKILLS, 1), SkillRow.class).getName().getText()))
            .table()
            .readTable(SKILLS, 2, 2)
            .validate(() -> assertEquals(second, row().getName().getText()))
            .table()
            .readTable(SKILLS, 1, 1, SKILL_NAME)
            .validate(() -> assertEquals(first, row().getName().getText()))
            .table()
            .readRow(SKILLS, 1)
            .table()
            .validate(
                  SKILLS,
                  check(ROW_VALUES, ROW_NOT_EMPTY, true),
                  check(ROW_VALUES, ROW_CONTAINS_VALUES, List.of(first, description)))
            .table()
            .readRow(SKILLS, List.of(second))
            .validate(() -> assertEquals(second, row(second).getName().getText()))
            .table()
            .readRow(SKILLS, 1, SKILL_NAME)
            .validate(() -> assertEquals(first, row().getName().getText()))
            .table()
            .readRow(SKILLS, List.of(second), SKILL_NAME, SKILL_DESCRIPTION)
            .validate(() -> assertEquals(description, row(second).getDescription().getText()))
            .table()
            .clickElementInCell(SKILLS, 1, SKILL_EDIT)
            .awaitSkillName(first)
            .input()
            .validateValue(InputFields.NAME, first)
            .button()
            .click(ButtonFields.CANCEL)
            .awaitSkillList()
            .table()
            .clickElementInCell(SKILLS, List.of(second), SkillRow.editAction())
            .awaitSkillName(second)
            .input()
            .validateValue(InputFields.NAME, second)
            .button()
            .click(ButtonFields.CANCEL)
            .awaitSkillList()
            .table()
            .readTable(SKILLS, SKILL_EDIT)
            .table()
            .validate(
                  SKILLS,
                  check(TABLE_ELEMENTS, ALL_CELLS_ENABLED, true),
                  check(TABLE_ELEMENTS, ALL_CELLS_CLICKABLE, true))
            .checkbox()
            .select(CheckboxFields.FIRST_SKILL)
            .checkbox()
            .validateIsSelected(CheckboxFields.FIRST_SKILL)
            .checkbox()
            .deSelect(CheckboxFields.FIRST_SKILL)
            .table()
            .clickElementInCell(SKILLS, List.of(first), SKILL_DELETE)
            .cancelSkillDeletion()
            .table()
            .clickElementInCell(SKILLS, 2, SkillRow.deleteAction())
            .cancelSkillDeletion()
            .table()
            .clickElementInCell(SKILLS, List.of(second), SKILL_DELETE, 1)
            .cancelSkillDeletion()
            .table()
            .clickElementInCell(SKILLS, 2, SKILL_EDIT, 1)
            .awaitSkillName(second)
            .button()
            .click(ButtonFields.CANCEL)
            .awaitSkillList()
            .drop()
            .complete();
   }

   private SkillRow row(String... indicator) {
      return retrieve(tableRowExtractor(SKILLS, indicator), SkillRow.class);
   }

   private String name(int index) {
      return retrieve(responseBodyExtraction(CREATE_SKILL, NAME.getJsonPath()), index, String.class);
   }

   private static Assertion check(
         UiTablesAssertionTarget target, TableAssertionTypes type, Object expected) {
      return Assertion.builder().target(target).type(type).expected(expected).soft(true).build();
   }
}
