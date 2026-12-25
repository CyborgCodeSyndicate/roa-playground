package io.cyborgcode.roa.usage.common.service;

import com.jayway.jsonpath.JsonPath;
import io.cyborgcode.roa.db.query.QueryResponse;
import io.cyborgcode.roa.db.storage.StorageKeysDb;
import io.cyborgcode.roa.framework.annotation.Ring;
import io.cyborgcode.roa.framework.chain.FluentService;
import io.cyborgcode.roa.framework.retry.RetryConditionImpl;
import io.cyborgcode.roa.ui.components.interceptor.ApiResponse;
import io.cyborgcode.roa.ui.storage.StorageKeysUi;
import io.cyborgcode.roa.usage.common.data.LocationStorageKey;
import io.cyborgcode.roa.usage.db.extractors.LocationPaths;
import io.cyborgcode.roa.usage.db.queries.LocationQueries;
import io.cyborgcode.roa.usage.ui.elements.ButtonFields;
import io.cyborgcode.roa.usage.ui.elements.InputFields;
import io.cyborgcode.roa.usage.ui.elements.SelectFields;
import io.cyborgcode.roa.usage.ui.elements.Tables;
import io.cyborgcode.roa.usage.ui.interceptor.RequestsInterceptor;
import io.cyborgcode.roa.usage.ui.model.LocationDraft;
import io.cyborgcode.roa.usage.ui.model.Screens;
import io.cyborgcode.roa.usage.ui.model.tables.LocationRow;
import java.net.URI;
import java.time.Duration;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import org.springframework.core.ParameterizedTypeReference;

import static io.cyborgcode.roa.ui.config.UiConfigHolder.getUiConfig;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_DB;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_UI;
import static io.cyborgcode.roa.usage.common.data.LocationStorageKey.A_CREATION;
import static io.cyborgcode.roa.usage.db.assertions.LocationAssertions.stored;
import static io.cyborgcode.roa.usage.db.assertions.SkillAssertions.rows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Location administration flows using the UI and DB rings. */
@Ring("OrangeHRM Locations")
public class LocationsService extends FluentService {
   private static final String UNSELECTED = "-- Select --";
   private static final Duration WAIT = Duration.ofSeconds(8);
   private static final Duration POLL = Duration.ofMillis(150);

   private LocationStorageKey registeredKey(LocationDraft draft) {
      for (LocationStorageKey key : LocationStorageKey.creationKeys()) {
         LocationDraft registered = quest.getStorage().get(key, LocationDraft.class);
         if (registered != null && registered.getName().equals(draft.getName())) {
            return key;
         }
      }
      throw new IllegalStateException("Location was not registered in this quest: " + draft.getName());
   }

   private int capturedId(LocationDraft draft) {
      Integer id = quest.getStorage().get(registeredKey(draft).identifierKey(), Integer.class);
      assertNotNull(id, "Missing captured identifier for " + draft.getName());
      return id;
   }

   private void register(LocationDraft draft, LocationStorageKey creationKey) {
      assertNull(quest.getStorage().get(creationKey, LocationDraft.class), "Location creation slot already used");
      quest
            .use(RING_OF_DB)
            .queryAndValidate(LocationQueries.BY_NAME.named(draft.getName()), rows(0));
      quest.getStorage().put(creationKey, draft);
   }

   private int captureId(LocationDraft draft) {
      LocationStorageKey identifierKey = registeredKey(draft).identifierKey();
      quest
            .use(RING_OF_DB)
            .queryAndValidate(LocationQueries.BY_NAME.named(draft.getName()), rows(1));
      QueryResponse response = quest.getStorage().sub(StorageKeysDb.DB)
            .get(LocationQueries.BY_NAME, QueryResponse.class);
      int id = ((Number) JsonPath.read(response.getRows(), LocationPaths.ID.path())).intValue();
      assertTrue(id > 0, "Captured location identifier must be positive");
      quest.getStorage().put(identifierKey, id);
      return id;
   }

   /** Creates the requested scenario fixture in its dedicated Quest storage slot. */
   public LocationsService prepare(LocationDraft draft, LocationStorageKey creationKey) {
      register(draft, creationKey);
      quest
            .use(RING_OF_DB)
            .query(LocationQueries.INSERT_LOCATION.matching(draft));
      captureId(draft);
      return verifyStored(draft);
   }

   /** Opens the location listing with fresh filters. */
   public LocationsService openList() {
      quest
            .use(RING_OF_UI)
            .browser().navigate(getUiConfig().baseUrl() + Screens.LOCATIONS.path());
      return this;
   }

   /** Opens the add form and registers ownership before attempting creation. */
   public LocationsService add(LocationDraft draft) {
      if (!draft.getName().isEmpty()) {
         register(draft, A_CREATION);
      }
      openList();
      quest
            .use(RING_OF_UI)
            .button().click(ButtonFields.ADD);
      return fill(draft);
   }

   /** Fills the complete form and validates the displayed country. */
   public LocationsService fill(LocationDraft draft) {
      quest
            .use(RING_OF_UI)
            .insertion().insertData(draft)
            .select().validateSelectedOptions(SelectFields.LOCATION_COUNTRY, draft.getCountry());
      return this;
   }

   /** Saves the current location form. */
   public LocationsService save() {
      quest
            .use(RING_OF_UI)
            .button().click(ButtonFields.SAVE);
      return this;
   }

   /** Saves valid changes and waits for the application to return to the list. */
   public LocationsService saveChanges() {
      save();
      quest
            .use(RING_OF_UI)
            .button().validateIsVisible(ButtonFields.LOCATION_SEARCH, true);
      return this;
   }

   /** Cancels unsaved form changes. */
   public LocationsService cancelEdit() {
      quest
            .use(RING_OF_UI)
            .button().click(ButtonFields.LOCATION_CANCEL);
      return this;
   }

   /** Verifies every saved or retained form value. */
   public LocationsService verifyForm(LocationDraft draft) {
      quest
            .use(RING_OF_UI)
            .input().validateValue(InputFields.LOCATION_NAME, draft.getName())
            .input().validateValue(InputFields.LOCATION_CITY, draft.getCity())
            .input().validateValue(InputFields.LOCATION_STATE, draft.getState())
            .input().validateValue(InputFields.LOCATION_ZIP, draft.getZip())
            .input().validateValue(InputFields.LOCATION_PHONE, draft.getPhone())
            .input().validateValue(InputFields.LOCATION_FAX, draft.getFax())
            .input().validateValue(InputFields.LOCATION_ADDRESS, draft.getAddress())
            .input().validateValue(InputFields.LOCATION_NOTES, draft.getNotes())
            .select().validateSelectedOptions(SelectFields.LOCATION_COUNTRY, draft.getCountry());
      return this;
   }

   /** Checks inline required-name validation and preserved input. */
   public LocationsService verifyMissingName(LocationDraft draft) {
      quest
            .use(RING_OF_UI)
            .input().validateErrorMessage(InputFields.LOCATION_NAME, "general.required")
            .input().validateIsEnabled(InputFields.LOCATION_NAME);
      return verifyForm(draft);
   }

   /** Searches with a new set of filters. */
   public LocationsService search(String name, String city, String country) {
      openList();
      quest
            .use(RING_OF_UI)
            .input().insert(InputFields.LOCATION_NAME, name)
            .input().insert(InputFields.LOCATION_CITY, city);
      if (country != null) {
         selectCountry(country);
      }
      return submitSearch();
   }

   /** Changes just the country filter and verifies the chosen value. */
   public LocationsService selectCountry(String country) {
      quest
            .use(RING_OF_UI)
            .select().selectOption(SelectFields.LOCATION_COUNTRY, country)
            .select().validateSelectedOptions(SelectFields.LOCATION_COUNTRY, country);
      return this;
   }

   /** Submits the current filters. */
   public LocationsService submitSearch() {
      quest
            .use(RING_OF_UI)
            .button().click(ButtonFields.LOCATION_SEARCH);
      return this;
   }

   /** Resets all filters and verifies their displayed state. */
   public LocationsService reset() {
      quest
            .use(RING_OF_UI)
            .button().click(ButtonFields.LOCATION_RESET)
            .input().validateValue(InputFields.LOCATION_NAME, "")
            .input().validateValue(InputFields.LOCATION_CITY, "")
            .select().validateSelectedOptions(SelectFields.LOCATION_COUNTRY, UNSELECTED);
      return this;
   }

   /** Sets the city filter on the existing screen and searches. */
   public LocationsService searchCity(String city) {
      quest
            .use(RING_OF_UI)
            .input().insert(InputFields.LOCATION_CITY, city);
      return submitSearch();
   }

   /** Compares all displayed row values, including multiplicity and unexpected rows. */
   public LocationsService verifyRows(LocationDraft... expected) {
      var expectedRows = Arrays.stream(expected).map(DisplayRow::fromDraft)
            .sorted(Comparator.comparing(DisplayRow::name)).toList();
      retryUntil(new RetryConditionImpl<List<DisplayRow>>(ignored -> displayedRows(),
            expectedRows::equals), WAIT, POLL, this);
      assertEquals(expectedRows, displayedRows(), "Exact displayed location rows");
      return this;
   }

   private List<DisplayRow> displayedRows() {
      quest
            .use(RING_OF_UI)
            .table().readTable(Tables.LOCATIONS, LocationRow.Fields.NAME, LocationRow.Fields.CITY,
                  LocationRow.Fields.COUNTRY, LocationRow.Fields.PHONE);
      List<LocationRow> result = quest.getStorage().sub(StorageKeysUi.UI)
            .get(Tables.LOCATIONS, new ParameterizedTypeReference<>() {});
      return result.stream().map(DisplayRow::fromRow).sorted(Comparator.comparing(DisplayRow::name)).toList();
   }

   private record DisplayRow(String name, String city, String country, String phone) {
      static DisplayRow fromDraft(LocationDraft draft) {
         return new DisplayRow(draft.getName(), draft.getCity(), draft.getCountry(), draft.getPhone());
      }

      static DisplayRow fromRow(LocationRow row) {
         return new DisplayRow(row.getName().getText(), row.getCity().getText(),
               row.getCountry().getText(), row.getPhone().getText());
      }
   }

   /** Finds the named location, checks the unique result, and opens the form. */
   public LocationsService reopen(LocationDraft draft) {
      search(draft.getName(), "", null);
      verifyRows(draft);
      quest
            .use(RING_OF_UI)
            .table().clickElementInCell(Tables.LOCATIONS, List.of(draft.getName()), LocationRow.Fields.EDIT);
      return verifyForm(draft);
   }

   /** Selects only the already verified target rows and opens the deletion dialog. */
   public LocationsService selectForDeletion(LocationDraft... targets) {
      verifyRows(targets);
      for (LocationDraft target : targets) {
         quest
               .use(RING_OF_UI)
               .table().clickElementInCell(Tables.LOCATIONS, List.of(target.getName()), LocationRow.Fields.SELECT);
      }
      quest
            .use(RING_OF_UI)
            .button().click(ButtonFields.LOCATION_DELETE_SELECTED);
      return this;
   }

   /** Cancels the selected-row deletion. */
   public LocationsService cancelDeletion() {
      quest
            .use(RING_OF_UI)
            .button().click(ButtonFields.LOCATION_CANCEL_DELETE);
      return this;
   }

   /** Confirms the selected-row deletion. */
   public LocationsService confirmDeletion() {
      quest
            .use(RING_OF_UI)
            .button().click(ButtonFields.CONFIRM_DELETE);
      return this;
   }

   /** Validates the creation response and matches its identity to the stored row. */
   public LocationsService verifyCreated(LocationDraft draft) {
      retryUntil(new RetryConditionImpl<List<ApiResponse>>(ignored -> creationResponses(),
            responses -> responses.size() == 1 && responses.get(0).getBody() != null), WAIT, POLL, this);
      var responses = creationResponses();
      assertEquals(1, responses.size(), "One location creation response");
      var response = responses.get(0);
      assertTrue(response.getStatus() >= 200 && response.getStatus() < 300, "Location creation succeeds");
      var body = JsonPath.parse(response.getBody());
      int id = ((Number) body.read("$.data.id")).intValue();
      assertTrue(id > 0, "Response identifies the created location");
      assertEquals(id, captureId(draft), "Response and stored record identify the same location");
      assertEquals(draft.getName(), body.read("$.data.name", String.class));
      assertEquals(draft.countryCode(), body.read("$.data.country.countryCode", String.class));
      assertEquals(draft.getCity(), body.read("$.data.city", String.class));
      assertEquals(draft.getState(), body.read("$.data.province", String.class));
      assertEquals(draft.getZip(), body.read("$.data.zipCode", String.class));
      assertEquals(draft.getPhone(), body.read("$.data.phone", String.class));
      assertEquals(draft.getFax(), body.read("$.data.fax", String.class));
      assertEquals(draft.getAddress(), body.read("$.data.address", String.class));
      assertEquals(draft.getNotes(), body.read("$.data.note", String.class));
      return verifyStored(draft);
   }

   private List<ApiResponse> creationResponses() {
      URI endpoint = URI.create(getUiConfig().baseUrl() + RequestsInterceptor.LOCATIONS.getEndpointSubString());
      List<ApiResponse> responses = quest.getStorage().sub(StorageKeysUi.UI)
            .get(StorageKeysUi.RESPONSES, new ParameterizedTypeReference<>() {});
      return (responses == null ? List.<ApiResponse>of() : responses).stream()
            .filter(response -> "POST".equals(response.getMethod()))
            .filter(response -> endpoint.equals(URI.create(response.getUrl()))).toList();
   }

   /** Verifies all persisted values against the original captured identifier. */
   public LocationsService verifyStored(LocationDraft... drafts) {
      for (LocationDraft draft : drafts) {
         int id = capturedId(draft);
         quest
               .use(RING_OF_DB)
               .queryAndValidate(LocationQueries.BY_ID.identified(id), stored(draft, id))
               .queryAndValidate(LocationQueries.BY_NAME.named(draft.getName()), stored(draft, id));
      }
      return this;
   }

   /** Verifies the identified stored locations no longer exist. */
   public LocationsService verifyDeleted(LocationDraft... drafts) {
      for (LocationDraft draft : drafts) {
         int id = capturedId(draft);
         quest
               .use(RING_OF_DB)
               .queryAndValidate(LocationQueries.BY_ID.identified(id), rows(0))
               .queryAndValidate(LocationQueries.BY_NAME.named(draft.getName()), rows(0));
      }
      return this;
   }
}
