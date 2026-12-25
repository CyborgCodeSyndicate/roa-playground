package io.cyborgcode.roa.usage;

import io.cyborgcode.roa.db.annotations.DB;
import io.cyborgcode.roa.framework.annotation.Craft;
import io.cyborgcode.roa.framework.annotation.Journey;
import io.cyborgcode.roa.framework.annotation.JourneyData;
import io.cyborgcode.roa.framework.annotation.Regression;
import io.cyborgcode.roa.framework.annotation.Ripper;
import io.cyborgcode.roa.framework.base.BaseQuest;
import io.cyborgcode.roa.framework.quest.Quest;
import io.cyborgcode.roa.ui.annotations.AuthenticateViaUi;
import io.cyborgcode.roa.ui.annotations.InterceptRequests;
import io.cyborgcode.roa.ui.annotations.UI;
import io.cyborgcode.roa.usage.common.data.cleaner.DataCleaner;
import io.cyborgcode.roa.usage.common.data.creator.DataCreator;
import io.cyborgcode.roa.usage.common.preconditions.Preconditions;
import io.cyborgcode.roa.usage.ui.authentication.AdminCredentials;
import io.cyborgcode.roa.usage.ui.authentication.OrangeUiLogin;
import io.cyborgcode.roa.usage.ui.interceptor.RequestsInterceptor;
import io.cyborgcode.roa.usage.ui.model.LocationScenario;
import io.qameta.allure.Description;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;

import static io.cyborgcode.roa.framework.storage.StorageKeysTest.PRE_ARGUMENTS;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_LOCATIONS;

@UI
@DB
@Execution(ExecutionMode.CONCURRENT)
class LocationsTest extends BaseQuest {
   @Test
   @Regression
   @Description("SCRUM3-S01: Create complete location and verify response, stored values, list and form.")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = OrangeUiLogin.class)
   @InterceptRequests(requestUrlSubStrings = RequestsInterceptor.Data.LOCATIONS)
   @Ripper(targets = DataCleaner.Data.OWNED_LOCATIONS)
   void createLocation_persistsCompleteValues(Quest quest,
         @Craft(model = DataCreator.Data.LOCATIONS) LocationScenario scenario) {
      quest
            .use(RING_OF_LOCATIONS)
            .add(scenario.a())
            .save()
            .verifyCreated(scenario.a())
            .reopen(scenario.a())
            .complete();
   }

   @Test
   @Regression
   @Description("SCRUM3-S02: Missing Name shows required validation and retains form values.")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = OrangeUiLogin.class)
   void emptyName_retainsEnteredValues(Quest quest,
         @Craft(model = DataCreator.Data.LOCATIONS) LocationScenario scenario) {
      quest
            .use(RING_OF_LOCATIONS)
            .add(scenario.a().withName(""))
            .save()
            .verifyMissingName(scenario.a().withName(""))
            .complete();
   }

   @Test
   @Regression
   @Description("SCRUM3-S03: Exact Name finds B once with expected values.")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = OrangeUiLogin.class)
   @Journey(value = Preconditions.Data.LOCATION_B, journeyData = @JourneyData(DataCreator.Data.LOCATIONS))
   @Ripper(targets = DataCleaner.Data.OWNED_LOCATIONS)
   void exactName_returnsOneMatchingLocation(Quest quest) {
      var scenario = retrieve(PRE_ARGUMENTS, DataCreator.LOCATIONS, LocationScenario.class);
      quest
            .use(RING_OF_LOCATIONS)
            .search(scenario.b().getName(), "", null)
            .verifyRows(scenario.b())
            .complete();
   }

   @Test
   @Regression
   @Description("SCRUM3-S04: Nonexistent unique Name produces no displayed records.")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = OrangeUiLogin.class)
   void nonexistentName_returnsNoLocations(Quest quest,
         @Craft(model = DataCreator.Data.LOCATIONS) LocationScenario scenario) {
      quest
            .use(RING_OF_LOCATIONS)
            .search(scenario.a().getName(), "", null)
            .verifyRows()
            .complete();
   }

   @Test
   @Regression
   @Description("SCRUM3-S05: City filter finds A and C only with their row values.")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = OrangeUiLogin.class)
   @Journey(value = Preconditions.Data.LOCATIONS, journeyData = @JourneyData(DataCreator.Data.LOCATIONS))
   @Ripper(targets = DataCleaner.Data.OWNED_LOCATIONS)
   void cityFilter_returnsBothCountries(Quest quest) {
      var scenario = retrieve(PRE_ARGUMENTS, DataCreator.LOCATIONS, LocationScenario.class);
      quest
            .use(RING_OF_LOCATIONS)
            .search("", scenario.a().getCity(), null)
            .verifyRows(scenario.a(), scenario.c())
            .complete();
   }

   @Test
   @Regression
   @Description("SCRUM3-S06: City and country filters combine, changing only country.")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = OrangeUiLogin.class)
   @Journey(value = Preconditions.Data.LOCATIONS, journeyData = @JourneyData(DataCreator.Data.LOCATIONS))
   @Ripper(targets = DataCleaner.Data.OWNED_LOCATIONS)
   void cityAndCountry_filtersConjunctively(Quest quest) {
      var scenario = retrieve(PRE_ARGUMENTS, DataCreator.LOCATIONS, LocationScenario.class);
      quest
            .use(RING_OF_LOCATIONS)
            .search("", scenario.a().getCity(), scenario.a().getCountry())
            .verifyRows(scenario.a())
            .selectCountry(scenario.c().getCountry())
            .submitSearch()
            .verifyRows(scenario.c())
            .complete();
   }

   @Test
   @Regression
   @Description("SCRUM3-S07: Reset clears all filters following an empty result.")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = OrangeUiLogin.class)
   @Journey(value = Preconditions.Data.LOCATIONS, journeyData = @JourneyData(DataCreator.Data.LOCATIONS))
   @Ripper(targets = DataCleaner.Data.OWNED_LOCATIONS)
   void resetFilters_clearsPreviousRestrictions(Quest quest) {
      var scenario = retrieve(PRE_ARGUMENTS, DataCreator.LOCATIONS, LocationScenario.class);
      quest
            .use(RING_OF_LOCATIONS)
            .search(scenario.a().getName(), scenario.b().getCity(), scenario.c().getCountry())
            .verifyRows()
            .reset()
            .searchCity(scenario.a().getCity())
            .verifyRows(scenario.a(), scenario.c())
            .complete();
   }

   @Test
   @Regression
   @Description("SCRUM3-S08: Saved edit preserves A identity and other locations.")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = OrangeUiLogin.class)
   @Journey(value = Preconditions.Data.LOCATIONS, journeyData = @JourneyData(DataCreator.Data.LOCATIONS))
   @Ripper(targets = DataCleaner.Data.OWNED_LOCATIONS)
   void saveEdit_retainsIdentityAndControls(Quest quest) {
      var scenario = retrieve(PRE_ARGUMENTS, DataCreator.LOCATIONS, LocationScenario.class);
      quest
            .use(RING_OF_LOCATIONS)
            .reopen(scenario.a())
            .fill(scenario.editedA())
            .saveChanges()
            .reopen(scenario.editedA())
            .verifyStored(scenario.editedA())
            .search("", scenario.a().getCity(), scenario.a().getCountry())
            .verifyRows()
            .search("", scenario.d().getCity(), scenario.d().getCountry())
            .verifyRows(scenario.editedA(), scenario.d())
            .reopen(scenario.b())
            .reopen(scenario.c())
            .reopen(scenario.d())
            .complete();
   }

   @Test
   @Regression
   @Description("SCRUM3-S09: Cancelled edit preserves A and original filtering.")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = OrangeUiLogin.class)
   @Journey(value = Preconditions.Data.LOCATION_A, journeyData = @JourneyData(DataCreator.Data.LOCATIONS))
   @Ripper(targets = DataCleaner.Data.OWNED_LOCATIONS)
   void cancelEdit_preservesOriginalLocation(Quest quest) {
      var scenario = retrieve(PRE_ARGUMENTS, DataCreator.LOCATIONS, LocationScenario.class);
      quest
            .use(RING_OF_LOCATIONS)
            .reopen(scenario.a())
            .fill(scenario.editedA())
            .cancelEdit()
            .reopen(scenario.a())
            .search("", scenario.a().getCity(), scenario.a().getCountry())
            .verifyRows(scenario.a())
            .search("", scenario.editedA().getCity(), scenario.editedA().getCountry())
            .verifyRows()
            .complete();
   }

   @Test
   @Regression
   @Description("SCRUM3-S10: Cancelled multi-row deletion retains targets and controls.")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = OrangeUiLogin.class)
   @Journey(value = Preconditions.Data.LOCATIONS, journeyData = @JourneyData(DataCreator.Data.LOCATIONS))
   @Ripper(targets = DataCleaner.Data.OWNED_LOCATIONS)
   void cancelDeletion_preservesSelectedAndControlLocations(Quest quest) {
      var scenario = retrieve(PRE_ARGUMENTS, DataCreator.LOCATIONS, LocationScenario.class);
      quest
            .use(RING_OF_LOCATIONS)
            .search("", scenario.a().getCity(), null)
            .selectForDeletion(scenario.a(), scenario.c())
            .cancelDeletion()
            .search("", scenario.a().getCity(), null)
            .verifyRows(scenario.a(), scenario.c())
            .reopen(scenario.b())
            .reopen(scenario.d())
            .complete();
   }

   @Test
   @Regression
   @Description("SCRUM3-S11: Confirmed deletion removes A and C, preserving B and D.")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = OrangeUiLogin.class)
   @Journey(value = Preconditions.Data.LOCATIONS, journeyData = @JourneyData(DataCreator.Data.LOCATIONS))
   @Ripper(targets = DataCleaner.Data.OWNED_LOCATIONS)
   void confirmDeletion_removesOnlySelectedLocations(Quest quest) {
      var scenario = retrieve(PRE_ARGUMENTS, DataCreator.LOCATIONS, LocationScenario.class);
      quest
            .use(RING_OF_LOCATIONS)
            .search("", scenario.a().getCity(), null)
            .selectForDeletion(scenario.a(), scenario.c())
            .confirmDeletion()
            .search("", scenario.a().getCity(), null)
            .verifyRows()
            .verifyDeleted(scenario.a(), scenario.c())
            .search("", scenario.b().getCity(), null)
            .verifyRows(scenario.b(), scenario.d())
            .verifyStored(scenario.b(), scenario.d())
            .complete();
   }

}
