package io.cyborgcode.playground.service;

import io.cyborgcode.roa.framework.annotation.Ring;
import io.cyborgcode.roa.framework.chain.FluentService;
import io.cyborgcode.roa.ui.storage.StorageKeysUi;
import io.cyborgcode.playground.ui.elements.Tables;
import org.springframework.core.ParameterizedTypeReference;

import java.util.List;

import static io.cyborgcode.playground.base.Rings.RING_OF_UI;
import static io.cyborgcode.playground.data.constants.AssertionMessages.FILTER_PANEL_COLLAPSED;
import static io.cyborgcode.playground.data.constants.AssertionMessages.FILTER_PANEL_EXPANDED;
import static io.cyborgcode.playground.data.constants.AssertionMessages.FILTER_PANEL_TITLED;
import static io.cyborgcode.playground.data.constants.AssertionMessages.FIRST_ROW_UNTICKED;
import static io.cyborgcode.playground.data.constants.AssertionMessages.NO_DIALOG_BEFORE_DELETE;
import static io.cyborgcode.playground.data.constants.TestConstants.Pages.PIM_MODULE_PATH;
import static io.cyborgcode.playground.ui.elements.AccordionFields.EMPLOYEE_FILTER;
import static io.cyborgcode.playground.ui.elements.ButtonFields.DELETE_SELECTED_BUTTON;
import static io.cyborgcode.playground.ui.elements.ButtonFields.DELETE_SELECTED_OFFER;
import static io.cyborgcode.playground.ui.elements.ButtonFields.SEARCH_BUTTON;
import static io.cyborgcode.playground.ui.elements.CheckboxFields.FIRST_ROW_CHECKBOX;
import static io.cyborgcode.playground.ui.elements.InputFields.EMPLOYEE_ID_FILTER;
import static io.cyborgcode.playground.ui.elements.ListFields.MAIN_MENU;
import static io.cyborgcode.playground.ui.elements.ListFields.MAIN_MENU_TO_EMPLOYEE_LIST;
import static io.cyborgcode.playground.ui.elements.LoaderFields.TABLE_LOADER;
import static io.cyborgcode.playground.ui.elements.ModalFields.CANCEL_DELETE;
import static io.cyborgcode.playground.ui.elements.ModalFields.DELETE_CONFIRMATION;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * Domain service for the PIM Employee List page as a whole: reaching it from the side menu, its
 * collapsible filter panel and the selection of rows for a bulk delete.
 *
 * <p>Registered as the "Employee List" ring via {@code @Ring} and accessed with
 * {@code quest.use(RING_OF_EMPLOYEE_LIST)}. Finding, adding and deleting single employees stay in the
 * "Employees" ring ({@code RING_OF_EMPLOYEES}). Actions and validations are separate methods so tests
 * read as "do, then check".
 *
 * <p>Panel titles and menu texts are translated, so the menu item is chosen by the path it opens and the
 * filter panel's state is checked by how many panels are collapsed or expanded, not by their titles.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@Ring("Employee List")
public class EmployeeListService extends FluentService {

   private static final int LOADER_TIMEOUT_SECONDS = 10;
   private static final int ONE_PANEL = 1;

   /**
    * Opens the PIM module from the side menu and waits until the Employee List has loaded its rows.
    *
    * @return this service for chaining
    */
   public EmployeeListService openFromMainMenu() {
      quest
            .use(RING_OF_UI)
            .list().select(MAIN_MENU_TO_EMPLOYEE_LIST, PIM_MODULE_PATH)
            .loader().waitToBeRemoved(TABLE_LOADER, LOADER_TIMEOUT_SECONDS);
      return this;
   }

   public EmployeeListService validatePimModuleOpen() {
      quest
            .use(RING_OF_UI)
            .list().validateIsSelected(MAIN_MENU, true, PIM_MODULE_PATH)
            .loader().validateIsHidden(TABLE_LOADER, true);
      return this;
   }

   public EmployeeListService collapseFilters() {
      quest
            .use(RING_OF_UI)
            .accordion().collapse(EMPLOYEE_FILTER);
      return this;
   }

   public EmployeeListService expandFilters() {
      quest
            .use(RING_OF_UI)
            .accordion().expand(EMPLOYEE_FILTER);
      return this;
   }

   public EmployeeListService validateFiltersCollapsed() {
      quest
            .use(RING_OF_UI)
            .accordion().getCollapsed(EMPLOYEE_FILTER)
            .validate(() -> assertEquals(ONE_PANEL, storedPanels().size(), FILTER_PANEL_COLLAPSED));
      return this;
   }

   /**
    * Checks the filter panel is expanded, and reads its title with {@code getTitle}. The title is
    * translated, so only its presence is checked.
    *
    * @return this service for chaining
    */
   public EmployeeListService validateFiltersExpanded() {
      quest
            .use(RING_OF_UI)
            .accordion().getExpanded(EMPLOYEE_FILTER)
            .validate(() -> assertEquals(ONE_PANEL, storedPanels().size(), FILTER_PANEL_EXPANDED))
            .accordion().getTitle(EMPLOYEE_FILTER)
            .validate(() -> assertFalse(storedValue(EMPLOYEE_FILTER, String.class).isBlank(), FILTER_PANEL_TITLED));
      return this;
   }

   /**
    * Searches the open Employee List by Employee Id through its filter panel, without reloading the page,
    * and reads the listed rows.
    *
    * @param employeeId the Employee Id to search for
    * @return this service for chaining
    */
   public EmployeeListService searchOpenListByEmployeeId(String employeeId) {
      quest
            .use(RING_OF_UI)
            .input().insert(EMPLOYEE_ID_FILTER, employeeId)
            .button().click(SEARCH_BUTTON)
            .table().readTable(Tables.EMPLOYEES);
      return this;
   }

   /**
    * Ticks the checkbox of the first listed employee, typically after filtering the list to one employee.
    *
    * @return this service for chaining
    */
   public EmployeeListService selectFirstListedEmployee() {
      quest
            .use(RING_OF_UI)
            .checkbox().select(FIRST_ROW_CHECKBOX);
      return this;
   }

   public EmployeeListService validateFirstListedEmployeeSelected() {
      quest
            .use(RING_OF_UI)
            .checkbox().validateIsSelected(FIRST_ROW_CHECKBOX, true)
            .button().validateIsVisible(DELETE_SELECTED_OFFER, true);
      return this;
   }

   public EmployeeListService deselectFirstListedEmployee() {
      quest
            .use(RING_OF_UI)
            .checkbox().deSelect(FIRST_ROW_CHECKBOX);
      return this;
   }

   /**
    * Checks that no row is ticked any more: the first row's checkbox, read with {@code isSelected}, is
    * unticked and the Delete Selected button, shown only for ticked rows, is gone.
    *
    * @return this service for chaining
    */
   public EmployeeListService validateNoEmployeeSelected() {
      quest
            .use(RING_OF_UI)
            .checkbox().isSelected(FIRST_ROW_CHECKBOX)
            .validate(() -> assertFalse(storedValue(FIRST_ROW_CHECKBOX, Boolean.class), FIRST_ROW_UNTICKED))
            .button().validateIsHidden(DELETE_SELECTED_OFFER, true);
      return this;
   }

   /**
    * Clicks Delete Selected, which asks for confirmation in a dialog; first checks with {@code isOpened}
    * that no dialog is open yet.
    *
    * @return this service for chaining
    */
   public EmployeeListService requestDeleteOfSelected() {
      quest
            .use(RING_OF_UI)
            .modal().isOpened(DELETE_CONFIRMATION)
            .validate(() -> assertFalse(storedValue(DELETE_CONFIRMATION, Boolean.class), NO_DIALOG_BEFORE_DELETE))
            .button().click(DELETE_SELECTED_BUTTON);
      return this;
   }

   public EmployeeListService validateDeleteConfirmationOpen() {
      quest
            .use(RING_OF_UI)
            .modal().validateIsOpened(DELETE_CONFIRMATION);
      return this;
   }

   public EmployeeListService cancelDelete() {
      quest
            .use(RING_OF_UI)
            .modal().click(CANCEL_DELETE);
      return this;
   }

   /**
    * Closes the delete confirmation with the dialog's × button instead of Cancel.
    *
    * @return this service for chaining
    */
   public EmployeeListService closeDeleteConfirmation() {
      quest
            .use(RING_OF_UI)
            .modal().close(DELETE_CONFIRMATION);
      return this;
   }

   public EmployeeListService validateDeleteConfirmationClosed() {
      quest
            .use(RING_OF_UI)
            .modal().validateIsClosed(DELETE_CONFIRMATION);
      return this;
   }

   /**
    * The panel titles the last {@code getCollapsed} or {@code getExpanded} call stored for the filter panel.
    */
   private List<String> storedPanels() {
      return quest.getStorage().sub(StorageKeysUi.UI)
            .get(EMPLOYEE_FILTER, new ParameterizedTypeReference<>() {
            });
   }

   private <T> T storedValue(Enum<?> element, Class<T> type) {
      return quest.getStorage().sub(StorageKeysUi.UI).get(element, type);
   }

}
