package io.cyborgcode.playground.ui.components.link;

import io.cyborgcode.roa.ui.annotations.ImplementationOfType;
import io.cyborgcode.roa.ui.components.base.BaseComponent;
import io.cyborgcode.roa.ui.components.link.Link;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebElement;
import io.cyborgcode.playground.ui.types.LinkFieldTypes;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;

import java.util.List;
import java.util.Objects;

/**
 * OrangeHRM "oxd" implementation of the {@link Link} component interface.
 *
 * <p>Handles the anchor links of the application: side menu items ({@code a.oxd-main-menu-item}),
 * top bar tabs and the entries of the user menu ({@code a.oxd-userdropdown-link}). Links are found
 * by locator, by visible text or inside a container.
 *
 * <p>A link counts as disabled when its {@code class} attribute marks it as disabled; visibility
 * follows the rendered state of the element.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@ImplementationOfType(LinkFieldTypes.Data.OXD_LINK)
public class LinkOxdImpl extends BaseComponent implements Link {

   private static final By LINK_LOCATOR = By.tagName("a");
   private static final String CLASS_ATTRIBUTE = "class";
   private static final String DISABLED_STATE = "disabled";

   public LinkOxdImpl(SmartWebDriver driver) {
      super(driver);
   }

   @Override
   public void click(final SmartWebElement container, final String linkText) {
      findLink(container.findSmartElements(LINK_LOCATOR), linkText).click();
   }

   @Override
   public void click(final SmartWebElement container) {
      findLink(container.findSmartElements(LINK_LOCATOR), null).click();
   }

   @Override
   public void click(final String linkText) {
      findLink(driver.findSmartElements(LINK_LOCATOR), linkText).click();
   }

   @Override
   public void click(final By linkLocator) {
      driver.findSmartElement(linkLocator).click();
   }

   @Override
   public void doubleClick(final SmartWebElement container, final String linkText) {
      findLink(container.findSmartElements(LINK_LOCATOR), linkText).doubleClick();
   }

   @Override
   public void doubleClick(final SmartWebElement container) {
      findLink(container.findSmartElements(LINK_LOCATOR), null).doubleClick();
   }

   @Override
   public void doubleClick(final String linkText) {
      findLink(driver.findSmartElements(LINK_LOCATOR), linkText).doubleClick();
   }

   @Override
   public void doubleClick(final By linkLocator) {
      driver.findSmartElement(linkLocator).doubleClick();
   }

   @Override
   public boolean isEnabled(final SmartWebElement container, final String linkText) {
      return isLinkEnabled(findLink(container.findSmartElements(LINK_LOCATOR), linkText));
   }

   @Override
   public boolean isEnabled(final SmartWebElement container) {
      return isLinkEnabled(findLink(container.findSmartElements(LINK_LOCATOR), null));
   }

   @Override
   public boolean isEnabled(final String linkText) {
      return isLinkEnabled(findLink(driver.findSmartElements(LINK_LOCATOR), linkText));
   }

   @Override
   public boolean isEnabled(final By linkLocator) {
      return isLinkEnabled(driver.findSmartElement(linkLocator));
   }

   @Override
   public boolean isVisible(final SmartWebElement container, final String linkText) {
      return findLink(container.findSmartElements(LINK_LOCATOR), linkText).isDisplayed();
   }

   @Override
   public boolean isVisible(final SmartWebElement container) {
      return findLink(container.findSmartElements(LINK_LOCATOR), null).isDisplayed();
   }

   @Override
   public boolean isVisible(final String linkText) {
      return findLink(driver.findSmartElements(LINK_LOCATOR), linkText).isDisplayed();
   }

   @Override
   public boolean isVisible(final By linkLocator) {
      return driver.findSmartElement(linkLocator).isDisplayed();
   }

   private SmartWebElement findLink(List<SmartWebElement> links, String linkText) {
      return links.stream()
            .filter(link -> linkText == null || link.getText().trim().contains(linkText))
            .findFirst()
            .orElseThrow(() -> new NoSuchElementException(String.format("Link with text %s not found", linkText)));
   }

   private boolean isLinkEnabled(SmartWebElement link) {
      String classAttribute = link.getDomAttribute(CLASS_ATTRIBUTE);
      return Objects.isNull(classAttribute) || !classAttribute.contains(DISABLED_STATE);
   }

}
