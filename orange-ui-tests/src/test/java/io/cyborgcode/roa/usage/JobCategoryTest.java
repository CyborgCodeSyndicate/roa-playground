package io.cyborgcode.roa.usage;

import static io.cyborgcode.roa.db.validator.DbAssertionTarget.NUMBER_ROWS;
import static io.cyborgcode.roa.framework.storage.StorageKeysTest.PRE_ARGUMENTS;
import static io.cyborgcode.roa.ui.validator.TableAssertionTypes.ROW_CONTAINS_VALUES;
import static io.cyborgcode.roa.ui.validator.TableAssertionTypes.TABLE_DOES_NOT_CONTAIN_ROW;
import static io.cyborgcode.roa.ui.validator.UiTablesAssertionTarget.ROW_VALUES;
import static io.cyborgcode.roa.ui.validator.UiTablesAssertionTarget.TABLE_VALUES;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_DB;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_UI;
import static io.cyborgcode.roa.usage.db.queries.JobCategoryQueries.JOB_CATEGORIES_WITHOUT_NAME;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;

import io.cyborgcode.roa.db.annotations.DB;
import io.cyborgcode.roa.framework.annotation.Craft;
import io.cyborgcode.roa.framework.annotation.Journey;
import io.cyborgcode.roa.framework.annotation.JourneyData;
import io.cyborgcode.roa.framework.annotation.Ripper;
import io.cyborgcode.roa.framework.base.BaseQuest;
import io.cyborgcode.roa.framework.quest.Quest;
import io.cyborgcode.roa.ui.annotations.AuthenticateViaUi;
import io.cyborgcode.roa.ui.annotations.UI;
import io.cyborgcode.roa.usage.common.data.cleaner.DataCleaner;
import io.cyborgcode.roa.usage.common.data.creator.DataCreator;
import io.cyborgcode.roa.usage.common.preconditions.Preconditions;
import io.cyborgcode.roa.usage.ui.authentication.AdminCredentials;
import io.cyborgcode.roa.usage.ui.authentication.AppUiLogin;
import io.cyborgcode.roa.usage.ui.elements.ButtonFields;
import io.cyborgcode.roa.usage.ui.elements.InputFields;
import io.cyborgcode.roa.usage.ui.elements.Pages;
import io.cyborgcode.roa.usage.ui.elements.Tables;
import io.cyborgcode.roa.usage.ui.model.JobCategory;
import io.cyborgcode.roa.validator.core.Assertion;
import io.qameta.allure.Description;
import java.util.List;
import org.junit.jupiter.api.Test;

@UI
@DB
class JobCategoryTest extends BaseQuest {

    @Test
    @Description("SCRUM-11 (1): a job category that was added is shown in the list")
    @AuthenticateViaUi(credentials = AdminCredentials.class, type = AppUiLogin.class, cacheCredentials = true)
    @Ripper(targets = {DataCleaner.Data.DELETE_OWN_JOB_CATEGORIES})
    void addCategory_showsItInTheList(Quest quest,
            @Craft(model = DataCreator.Data.NEW_JOB_CATEGORY) JobCategory category) {
        quest
                .use(RING_OF_UI)
                .open(Pages.JOB_CATEGORIES)
                .button().click(ButtonFields.ADD_JOB_CATEGORY_BUTTON)
                .input().insert(InputFields.JOB_CATEGORY_NAME_FIELD, category.name())
                .button().click(ButtonFields.SAVE_JOB_CATEGORY_BUTTON)
                .table().readRow(Tables.JOB_CATEGORIES, List.of(category.name()))
                .table().validate(Tables.JOB_CATEGORIES,
                        Assertion.builder().target(ROW_VALUES).type(ROW_CONTAINS_VALUES)
                                .expected(List.of(category.name())).build())
                .complete();
    }

    @Test
    @Description("SCRUM-11 (2): saving a job category without a name shows Required, stays on the page and saves nothing")
    @AuthenticateViaUi(credentials = AdminCredentials.class, type = AppUiLogin.class, cacheCredentials = true)
    void saveWithoutName_showsRequiredAndSavesNothing(Quest quest) {
        quest
                .use(RING_OF_UI)
                .open(Pages.JOB_CATEGORIES)
                .button().click(ButtonFields.ADD_JOB_CATEGORY_BUTTON)
                .button().click(ButtonFields.SAVE_JOB_CATEGORY_BUTTON)
                .input().validateErrorMessage(InputFields.JOB_CATEGORY_NAME_FIELD, "Required", true)
                .validateHeading("Add Job Category")
                .drop()
                .use(RING_OF_DB)
                .queryAndValidate(JOB_CATEGORIES_WITHOUT_NAME,
                        Assertion.builder().target(NUMBER_ROWS).key("numRows").type(IS).expected(0).soft(true).build())
                .complete();
    }

    @Test
    @Description("SCRUM-11 (3): a job category that was deleted and confirmed is no longer in the list")
    @AuthenticateViaUi(credentials = AdminCredentials.class, type = AppUiLogin.class, cacheCredentials = true)
    @Journey(value = Preconditions.Data.JOB_CATEGORY_EXISTS,
            journeyData = {@JourneyData(DataCreator.Data.NEW_JOB_CATEGORY)})
    @Ripper(targets = {DataCleaner.Data.DELETE_OWN_JOB_CATEGORIES})
    void deleteCategory_removesItFromTheList(Quest quest) {
        JobCategory category = retrieve(PRE_ARGUMENTS, DataCreator.NEW_JOB_CATEGORY, JobCategory.class);
        quest
                .use(RING_OF_UI)
                .open(Pages.JOB_CATEGORIES)
                .table().clickElementInCell(Tables.JOB_CATEGORIES, List.of(category.name()), Tables.JOB_CATEGORY_DELETE)
                .button().click(ButtonFields.CONFIRM_DELETE_BUTTON)
                .table().readTable(Tables.JOB_CATEGORIES, Tables.JOB_CATEGORY_NAME)
                .table().validate(Tables.JOB_CATEGORIES,
                        Assertion.builder().target(TABLE_VALUES).type(TABLE_DOES_NOT_CONTAIN_ROW)
                                .expected(List.of(category.name())).build())
                .complete();
    }
}
