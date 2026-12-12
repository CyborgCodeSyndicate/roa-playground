package io.cyborgcode.playground.service;

import io.cyborgcode.roa.framework.annotation.Ring;
import io.cyborgcode.roa.framework.chain.FluentService;
import io.cyborgcode.roa.ui.storage.StorageKeysUi;

import static io.cyborgcode.playground.base.Rings.RING_OF_UI;
import static io.cyborgcode.playground.data.constants.AssertionMessages.FIRST_NAME_CLEARED;
import static io.cyborgcode.playground.data.constants.AssertionMessages.FIRST_NAME_ERROR_SHOWN;
import static io.cyborgcode.playground.data.constants.AssertionMessages.FIRST_NAME_HOLDS_TYPED_VALUE;
import static io.cyborgcode.playground.data.constants.AssertionMessages.LOGIN_DETAILS_START_OFF;
import static io.cyborgcode.playground.data.constants.TestConstants.Pages.ADD_EMPLOYEE_PATH;
import static io.cyborgcode.playground.ui.elements.ButtonFields.SAVE_BUTTON;
import static io.cyborgcode.playground.ui.elements.InputFields.FIRST_NAME_FIELD;
import static io.cyborgcode.playground.ui.elements.InputFields.LOGIN_USERNAME_FIELD;
import static io.cyborgcode.playground.ui.elements.ToggleFields.CREATE_LOGIN_DETAILS_TOGGLE;
import static io.cyborgcode.roa.ui.config.UiConfigHolder.getUiConfig;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * Domain service for the Add Employee form before anything is saved.
 *
 * <p>Registered as the "Add Employee Form" ring via {@code @Ring} and accessed with
 * {@code quest.use(RING_OF_ADD_EMPLOYEE_FORM)}. It covers how the form's fields behave while being filled
 * in: reading back, clearing and required-field errors of the first name, and switching the Create Login
 * Details toggle on and off. Saving an employee stays in the "Employees" ring ({@code RING_OF_EMPLOYEES}).
 *
 * <p>Values read from the form ({@code getValue}, {@code getErrorMessage}) are stored by ROA under the
 * element and read back from the UI storage. Error texts are translated, so only their presence is checked.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@Ring("Add Employee Form")
public class AddEmployeeFormService extends FluentService {

   private static final String EMPTY = "";

   public AddEmployeeFormService openForm() {
      quest
            .use(RING_OF_UI)
            .browser().navigate(getUiConfig().baseUrl() + ADD_EMPLOYEE_PATH);
      return this;
   }

   public AddEmployeeFormService typeFirstName(String firstName) {
      quest
            .use(RING_OF_UI)
            .input().insert(FIRST_NAME_FIELD, firstName);
      return this;
   }

   public AddEmployeeFormService validateFirstNameHolds(String firstName) {
      quest
            .use(RING_OF_UI)
            .input().validateIsEnabled(FIRST_NAME_FIELD, true)
            .input().getValue(FIRST_NAME_FIELD)
            .validate(() -> assertEquals(firstName, storedValue(), FIRST_NAME_HOLDS_TYPED_VALUE));
      return this;
   }

   public AddEmployeeFormService clearFirstName() {
      quest
            .use(RING_OF_UI)
            .input().clear(FIRST_NAME_FIELD);
      return this;
   }

   /**
    * Checks that Save stays enabled: the form does not block saving with an empty required field, it
    * flags the field once Save is clicked.
    *
    * @return this service for chaining
    */
   public AddEmployeeFormService validateSaveEnabled() {
      quest
            .use(RING_OF_UI)
            .button().validateIsEnabled(SAVE_BUTTON);
      return this;
   }

   public AddEmployeeFormService submit() {
      quest
            .use(RING_OF_UI)
            .button().click(SAVE_BUTTON);
      return this;
   }

   /**
    * Checks that the cleared first name is empty and shows an error below the field.
    *
    * @return this service for chaining
    */
   public AddEmployeeFormService validateFirstNameRequired() {
      quest
            .use(RING_OF_UI)
            .input().getValue(FIRST_NAME_FIELD)
            .validate(() -> assertEquals(EMPTY, storedValue(), FIRST_NAME_CLEARED))
            .input().getErrorMessage(FIRST_NAME_FIELD)
            .validate(() -> assertFalse(storedValue().isBlank(), FIRST_NAME_ERROR_SHOWN));
      return this;
   }

   /**
    * Reads the Create Login Details switch with {@code isActivated} and checks it starts off.
    *
    * @return this service for chaining
    */
   public AddEmployeeFormService validateLoginDetailsStartOff() {
      quest
            .use(RING_OF_UI)
            .toggle().isActivated(CREATE_LOGIN_DETAILS_TOGGLE)
            .validate(() -> assertFalse(storedLoginDetailsState(), LOGIN_DETAILS_START_OFF));
      return this;
   }

   public AddEmployeeFormService switchLoginDetailsOn() {
      quest
            .use(RING_OF_UI)
            .toggle().activate(CREATE_LOGIN_DETAILS_TOGGLE);
      return this;
   }

   public AddEmployeeFormService switchLoginDetailsOff() {
      quest
            .use(RING_OF_UI)
            .toggle().deactivate(CREATE_LOGIN_DETAILS_TOGGLE);
      return this;
   }

   /**
    * Checks that Create Login Details is on and its username field can be filled in.
    *
    * @return this service for chaining
    */
   public AddEmployeeFormService validateLoginDetailsOn() {
      quest
            .use(RING_OF_UI)
            .toggle().validateIsActivated(CREATE_LOGIN_DETAILS_TOGGLE, true)
            .input().validateIsEnabled(LOGIN_USERNAME_FIELD, true);
      return this;
   }

   public AddEmployeeFormService validateLoginDetailsOff() {
      quest
            .use(RING_OF_UI)
            .toggle().validateIsDeactivated(CREATE_LOGIN_DETAILS_TOGGLE, true);
      return this;
   }

   private String storedValue() {
      return quest.getStorage().sub(StorageKeysUi.UI).get(FIRST_NAME_FIELD, String.class);
   }

   private boolean storedLoginDetailsState() {
      return quest.getStorage().sub(StorageKeysUi.UI).get(CREATE_LOGIN_DETAILS_TOGGLE, Boolean.class);
   }

}
