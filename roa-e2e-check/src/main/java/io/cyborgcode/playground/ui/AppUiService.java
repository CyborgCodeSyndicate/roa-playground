package io.cyborgcode.playground.ui;

import io.cyborgcode.playground.ui.elements.Screens;
import io.cyborgcode.playground.ui.functions.SharedUiFunctions;
import io.cyborgcode.playground.ui.interceptor.OrangeRequests;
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
import java.util.List;
import org.openqa.selenium.Dimension;

/** Application UI facade exposing the ROA component services. */
public class AppUiService extends UiServiceFluent<AppUiService> {
   public static final Dimension DESKTOP_SIZE = new Dimension(1600, 1100);

   public AppUiService(SmartWebDriver driver, SuperQuest quest) {
      super(driver);
      this.quest = quest;
      postQuestSetupInitialization();
   }

   public AppUiService open(Screens screen) {
      return SharedUiFunctions.open(this, getDriver(), screen);
   }

   public AppUiService open(Screens screen, int id) {
      return SharedUiFunctions.open(this, getDriver(), screen, id);
   }

   public AppUiService openMobile(Screens screen) {
      return SharedUiFunctions.openMobile(this, getDriver(), screen);
   }

   public AppUiService awaitScreen(Screens screen) {
      return SharedUiFunctions.awaitScreen(this, getDriver(), screen);
   }

   public AppUiService awaitSkillList() {
      return SharedUiFunctions.awaitSkillList(this, getDriver());
   }

   public AppUiService awaitInterceptedResponse(OrangeRequests request, int id) {
      return SharedUiFunctions.awaitInterceptedResponse(this, getDriver(), quest.getStorage(), request, id);
   }

   public AppUiService awaitSkillName(String name) {
      return SharedUiFunctions.awaitSkillName(this, getDriver(), name);
   }

   public AppUiService awaitEmployeeIds(List<String> expected, boolean exactResults) {
      return SharedUiFunctions.awaitEmployeeIds(this, getDriver(), expected, exactResults);
   }

   public AppUiService cancelSkillDeletion() {
      return SharedUiFunctions.cancelSkillDeletion(this, getDriver());
   }

   public InputServiceFluent<AppUiService> input() {
      return getInputField();
   }

   public ButtonServiceFluent<AppUiService> button() {
      return getButtonField();
   }

   public SelectServiceFluent<AppUiService> select() {
      return getSelectField();
   }

   public CheckboxServiceFluent<AppUiService> checkbox() {
      return getCheckboxField();
   }

   public RadioServiceFluent<AppUiService> radio() {
      return getRadioField();
   }

   public LinkServiceFluent<AppUiService> link() {
      return getLinkField();
   }

   public ListServiceFluent<AppUiService> list() {
      return getListField();
   }

   public AlertServiceFluent<AppUiService> alert() {
      return getAlertField();
   }

   public TabServiceFluent<AppUiService> tab() {
      return getTabField();
   }

   public ToggleServiceFluent<AppUiService> toggle() {
      return getToggleField();
   }

   public ModalServiceFluent<AppUiService> modal() {
      return getModalField();
   }

   public LoaderServiceFluent<AppUiService> loader() {
      return getLoaderField();
   }

   public AccordionServiceFluent<AppUiService> accordion() {
      return getAccordionField();
   }

   public NavigationServiceFluent<AppUiService> browser() {
      return getNavigation();
   }

   public InsertionServiceFluent<AppUiService> insertion() {
      return getInsertionService();
   }

   public InterceptorServiceFluent<AppUiService> interceptor() {
      return getInterceptor();
   }

   public ValidationServiceFluent<AppUiService> validate() {
      return getValidation();
   }

   public TableServiceFluent<AppUiService> table() {
      return getTable();
   }
}
