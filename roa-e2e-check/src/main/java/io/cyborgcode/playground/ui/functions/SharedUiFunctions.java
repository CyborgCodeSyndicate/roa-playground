package io.cyborgcode.playground.ui.functions;

import static io.cyborgcode.roa.ui.config.UiConfigHolder.getUiConfig;

import io.cyborgcode.playground.ui.AppUiService;
import io.cyborgcode.playground.ui.elements.ButtonFields;
import io.cyborgcode.playground.ui.elements.InputFields;
import io.cyborgcode.playground.ui.elements.Screens;
import io.cyborgcode.playground.ui.elements.SkillDialog;
import io.cyborgcode.playground.ui.elements.Tables;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** Readiness conditions shared by OrangeHRM elements and flows. */
public final class SharedUiFunctions {
   private SharedUiFunctions() {}

   public static AppUiService open(AppUiService ui, SmartWebDriver driver, Screens screen) {
      ui.getNavigation().navigate(getUiConfig().baseUrl() + screen.path());
      driver.manage().window().setSize(AppUiService.DESKTOP_SIZE);
      return ui;
   }

   public static AppUiService openMobile(AppUiService ui, SmartWebDriver driver, Screens screen) {
      ui.open(screen);
      driver.manage().window().setSize(new Dimension(515, 900));
      return ui.getNavigation().refresh();
   }

   public static AppUiService awaitScreen(AppUiService ui, SmartWebDriver driver, Screens screen) {
      driver.getWait().until(ExpectedConditions.urlContains(screen.path()));
      return ui;
   }

   public static AppUiService awaitSkillList(AppUiService ui, SmartWebDriver driver) {
      ui.awaitScreen(Screens.SKILLS);
      driver
            .getWait()
            .until(ExpectedConditions.visibilityOfElementLocated(ButtonFields.ADD.locator()));
      return ui;
   }

   public static AppUiService awaitSkillName(AppUiService ui, SmartWebDriver driver, String name) {
      driver
            .getWait()
            .until(ExpectedConditions.textToBePresentInElementValue(InputFields.NAME.locator(), name));
      return ui;
   }

   public static AppUiService awaitEmployeeIds(
         AppUiService ui, SmartWebDriver driver, List<String> expected, boolean exactResults) {
      By cells = By.cssSelector(Tables.CARD_ROWS + " > " + Tables.ID_CELL);
      driver
            .getWait()
            .until(
                  ExpectedConditions.refreshed(browser -> {
                     var ids =
                           browser.findElements(cells).stream()
                                 .map(WebElement::getText)
                                 .filter(id -> exactResults || expected.contains(id))
                                 .toList();
                     return ids.equals(expected);
                  }));
      return ui;
   }

   public static AppUiService cancelSkillDeletion(AppUiService ui, SmartWebDriver driver) {
      driver.getWait().until(ExpectedConditions.elementToBeClickable(SkillDialog.CANCEL));
      ui.getModalField()
            .validateIsOpened(SkillDialog.DELETE_CONFIRMATION)
            .getModalField()
            .close(SkillDialog.DELETE_CONFIRMATION);
      driver.getWait().until(ExpectedConditions.invisibilityOfElementLocated(SkillDialog.DIALOG));
      return ui.getModalField().validateIsClosed(SkillDialog.DELETE_CONFIRMATION);
   }
}
