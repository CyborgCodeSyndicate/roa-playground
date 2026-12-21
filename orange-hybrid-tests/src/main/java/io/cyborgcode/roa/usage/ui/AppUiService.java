package io.cyborgcode.roa.usage.ui;

import io.cyborgcode.roa.framework.quest.SuperQuest;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.ui.service.fluent.AlertServiceFluent;
import io.cyborgcode.roa.ui.service.fluent.ButtonServiceFluent;
import io.cyborgcode.roa.ui.service.fluent.InputServiceFluent;
import io.cyborgcode.roa.ui.service.fluent.InsertionServiceFluent;
import io.cyborgcode.roa.ui.service.fluent.LinkServiceFluent;
import io.cyborgcode.roa.ui.service.fluent.NavigationServiceFluent;
import io.cyborgcode.roa.ui.service.fluent.SelectServiceFluent;
import io.cyborgcode.roa.ui.service.fluent.UiServiceFluent;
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
 *   <li>{@link #table()} — div-based OrangeHRM tables
 *   <li>{@link #browser()} — navigation and page-level operations
 *   <li>{@link #insertion()} — automatic form filling from domain objects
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

   public TableServiceFluent<AppUiService> table() {
      return getTable();
   }

   public InsertionServiceFluent<AppUiService> insertion() {
      return getInsertionService();
   }

   public NavigationServiceFluent<AppUiService> browser() {
      return getNavigation();
   }

}
