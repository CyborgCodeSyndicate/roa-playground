package io.cyborgcode.playground.service;

import io.cyborgcode.roa.framework.annotation.Ring;
import io.cyborgcode.roa.framework.chain.FluentService;
import io.cyborgcode.roa.ui.storage.StorageKeysUi;
import io.cyborgcode.playground.ui.elements.RadioFields;
import io.cyborgcode.playground.ui.model.PersonalDetails;

import static io.cyborgcode.playground.base.Rings.RING_OF_UI;
import static io.cyborgcode.playground.data.constants.AssertionMessages.GENDER_KEPT_AFTER_RELOAD;
import static io.cyborgcode.playground.ui.elements.ButtonFields.SAVE_PERSONAL_DETAILS_BUTTON;
import static io.cyborgcode.playground.ui.elements.InputFields.LICENSE_NUMBER_FIELD;
import static io.cyborgcode.playground.ui.elements.InputFields.OTHER_ID_FIELD;
import static io.cyborgcode.playground.ui.elements.TabFields.PERSONAL_DETAILS_TAB;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * Domain service for the Personal Details tab of an employee in the PIM module.
 *
 * <p>Registered as the "Personal Details" ring via {@code @Ring} and accessed with
 * {@code quest.use(RING_OF_PERSONAL_DETAILS)}. It changes and saves fields of the Personal Details
 * form and checks them after a reload, delegating element interaction to the UI ring
 * ({@code RING_OF_UI}). Actions and validations are separate methods so tests read as "do, then check".
 *
 * <p>The flows expect the browser to be on an employee's Personal Details, as left by
 * {@code EmployeeService.addEmployee} or the {@code EMPLOYEE_PRECONDITION} journey.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@Ring("Personal Details")
public class PersonalDetailsService extends FluentService {

   public PersonalDetailsService updatePersonalDetails(PersonalDetails details) {
      quest
            .use(RING_OF_UI)
            .insertion().insertData(details)
            .button().click(SAVE_PERSONAL_DETAILS_BUTTON);
      return this;
   }

   public PersonalDetailsService validatePersonalDetailsAfterReload(PersonalDetails details) {
      quest
            .use(RING_OF_UI)
            .browser().refresh()
            .input().validateValue(OTHER_ID_FIELD, details.getOtherId(), true)
            .input().validateValue(LICENSE_NUMBER_FIELD, details.getLicenseNumber(), true);
      return this;
   }

   /**
    * Chooses a gender and saves the Personal Details form.
    *
    * @param gender the radio button of the gender to choose
    * @return this service for chaining
    */
   public PersonalDetailsService updateGender(RadioFields gender) {
      quest
            .use(RING_OF_UI)
            .radio().select(gender)
            .button().click(SAVE_PERSONAL_DETAILS_BUTTON);
      return this;
   }

   /**
    * Reloads the page and checks that it reopened on Personal Details with the saved gender chosen and the
    * other gender not chosen. {@code getSelected} returns the label of the chosen radio button, or an empty
    * text when it is not chosen; the label is translated, so only its presence is checked.
    *
    * @param saved     the radio button of the saved gender
    * @param notChosen the radio button of the other gender
    * @return this service for chaining
    */
   public PersonalDetailsService validateGenderAfterReload(RadioFields saved, RadioFields notChosen) {
      quest
            .use(RING_OF_UI)
            .browser().refresh()
            .tab().validateIsSelected(PERSONAL_DETAILS_TAB, true)
            .radio().validateIsSelected(saved, true)
            .radio().validateIsNotSelected(notChosen, true)
            .radio().getSelected(saved)
            .validate(() -> assertFalse(chosenLabel(saved).isBlank(), GENDER_KEPT_AFTER_RELOAD));
      return this;
   }

   private String chosenLabel(RadioFields gender) {
      return quest.getStorage().sub(StorageKeysUi.UI).get(gender, String.class);
   }

}
