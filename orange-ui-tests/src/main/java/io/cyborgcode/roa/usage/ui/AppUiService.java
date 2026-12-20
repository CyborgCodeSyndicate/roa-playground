package io.cyborgcode.roa.usage.ui;

import io.cyborgcode.roa.framework.quest.SuperQuest;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.ui.service.fluent.AlertServiceFluent;
import io.cyborgcode.roa.ui.service.fluent.ButtonServiceFluent;
import io.cyborgcode.roa.ui.service.fluent.InputServiceFluent;
import io.cyborgcode.roa.ui.service.fluent.InsertionServiceFluent;
import io.cyborgcode.roa.ui.service.fluent.InterceptorServiceFluent;
import io.cyborgcode.roa.ui.service.fluent.NavigationServiceFluent;
import io.cyborgcode.roa.ui.service.fluent.SelectServiceFluent;
import io.cyborgcode.roa.ui.service.fluent.UiServiceFluent;
import io.cyborgcode.roa.ui.service.fluent.ValidationServiceFluent;
import io.cyborgcode.roa.ui.service.tables.TableServiceFluent;

/**
 * Provides application UI ring operations.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public class AppUiService extends UiServiceFluent<AppUiService> {

   /** Creates the application UI ring for the current browser and quest. */
   public AppUiService(SmartWebDriver driver, SuperQuest quest) {
      super(driver);
      this.quest = quest;
      postQuestSetupInitialization();
   }

   /** Provides fluent input interactions. */
   public InputServiceFluent<AppUiService> input() {
      return getInputField();
   }

   /** Provides fluent alert interactions. */
   public AlertServiceFluent<AppUiService> alert() {
      return getAlertField();
   }

   /** Provides fluent table interactions. */
   public TableServiceFluent<AppUiService> table() {
      return getTable();
   }

   /** Provides fluent button interactions. */
   public ButtonServiceFluent<AppUiService> button() {
      return getButtonField();
   }

   /** Provides fluent selection interactions. */
   public SelectServiceFluent<AppUiService> select() {
      return getSelectField();
   }

   /** Provides access to intercepted request responses. */
   public InterceptorServiceFluent<AppUiService> interceptor() {
      return getInterceptor();
   }

   /** Provides fluent model insertion. */
   public InsertionServiceFluent<AppUiService> insertion() {
      return getInsertionService();
   }

   /** Provides browser navigation. */
   public NavigationServiceFluent<AppUiService> browser() {
      return getNavigation();
   }

   /** Provides fluent UI validation. */
   public ValidationServiceFluent<AppUiService> validate() {
      return getValidation();
   }

}
