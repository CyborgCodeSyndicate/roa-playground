package io.cyborgcode.playground.ui;

import io.cyborgcode.roa.framework.quest.SuperQuest;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.ui.service.fluent.AccordionServiceFluent;
import io.cyborgcode.roa.ui.service.fluent.AlertServiceFluent;
import io.cyborgcode.roa.ui.service.fluent.ButtonServiceFluent;
import io.cyborgcode.roa.ui.service.fluent.CheckboxServiceFluent;
import io.cyborgcode.roa.ui.service.fluent.InputServiceFluent;
import io.cyborgcode.roa.ui.service.fluent.InsertionServiceFluent;
import io.cyborgcode.roa.ui.service.fluent.InterceptorServiceFluent;
import io.cyborgcode.roa.ui.service.fluent.LinkServiceFluent;
import io.cyborgcode.roa.ui.service.fluent.ListServiceFluent;
import io.cyborgcode.roa.ui.service.fluent.LoaderServiceFluent;
import io.cyborgcode.roa.ui.service.fluent.ModalServiceFluent;
import io.cyborgcode.roa.ui.service.fluent.NavigationServiceFluent;
import io.cyborgcode.roa.ui.service.fluent.RadioServiceFluent;
import io.cyborgcode.roa.ui.service.fluent.SelectServiceFluent;
import io.cyborgcode.roa.ui.service.fluent.TabServiceFluent;
import io.cyborgcode.roa.ui.service.fluent.ToggleServiceFluent;
import io.cyborgcode.roa.ui.service.fluent.UiServiceFluent;
import io.cyborgcode.roa.ui.service.fluent.ValidationServiceFluent;
import io.cyborgcode.roa.ui.service.tables.TableServiceFluent;

/**
 * Application-specific UI service facade for OrangeHRM.
 *
 * <p>This class extends {@link UiServiceFluent} to provide a type-safe, fluent API for interacting
 * with UI elements via Selenium. It acts as the "UI ring" in the ROA framework and is accessed via
 * {@code quest.use(Rings.RING_OF_UI)}.
 *
 * <ul>
 *   <li>{@link #input()} — text input operations
 *   <li>{@link #button()} — button operations
 *   <li>{@link #link()} — link operations
 *   <li>{@link #alert()} — inline alerts and toasts
 *   <li>{@link #select()} — oxd dropdowns
 *   <li>{@link #toggle()} — oxd switches
 *   <li>{@link #radio()} — oxd radio buttons
 *   <li>{@link #checkbox()} — oxd checkboxes
 *   <li>{@link #tab()} — tabs of an employee's details
 *   <li>{@link #list()} — the side menu
 *   <li>{@link #loader()} — table and form loaders
 *   <li>{@link #accordion()} — collapsible filter panels
 *   <li>{@link #modal()} — confirmation dialogs
 *   <li>{@link #table()} — div-based OrangeHRM tables
 *   <li>{@link #interceptor()} — browser REST calls captured with {@code @InterceptRequests}
 *   <li>{@link #browser()} — navigation and page-level operations
 *   <li>{@link #insertion()} — automatic form filling from domain objects
 *   <li>{@link #validate()} — text-in-page validation
 * </ul>
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public class AppUiService extends UiServiceFluent<AppUiService> {

   public AppUiService(SmartWebDriver driver, SuperQuest quest) {
      super(driver);
      this.quest = quest;
      postQuestSetupInitialization();
   }

   public InputServiceFluent<AppUiService> input() {
      return getInputField();
   }

   public ButtonServiceFluent<AppUiService> button() {
      return getButtonField();
   }

   public LinkServiceFluent<AppUiService> link() {
      return getLinkField();
   }

   public AlertServiceFluent<AppUiService> alert() {
      return getAlertField();
   }

   public SelectServiceFluent<AppUiService> select() {
      return getSelectField();
   }

   public ToggleServiceFluent<AppUiService> toggle() {
      return getToggleField();
   }

   public RadioServiceFluent<AppUiService> radio() {
      return getRadioField();
   }

   public CheckboxServiceFluent<AppUiService> checkbox() {
      return getCheckboxField();
   }

   public TabServiceFluent<AppUiService> tab() {
      return getTabField();
   }

   public ListServiceFluent<AppUiService> list() {
      return getListField();
   }

   public LoaderServiceFluent<AppUiService> loader() {
      return getLoaderField();
   }

   public AccordionServiceFluent<AppUiService> accordion() {
      return getAccordionField();
   }

   public ModalServiceFluent<AppUiService> modal() {
      return getModalField();
   }

   public TableServiceFluent<AppUiService> table() {
      return getTable();
   }

   public InterceptorServiceFluent<AppUiService> interceptor() {
      return getInterceptor();
   }

   public InsertionServiceFluent<AppUiService> insertion() {
      return getInsertionService();
   }

   public NavigationServiceFluent<AppUiService> browser() {
      return getNavigation();
   }

   public ValidationServiceFluent<AppUiService> validate() {
      return getValidation();
   }

}
