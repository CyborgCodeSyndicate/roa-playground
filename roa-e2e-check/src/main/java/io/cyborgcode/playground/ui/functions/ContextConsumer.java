package io.cyborgcode.playground.ui.functions;

import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import org.openqa.selenium.By;

import java.util.function.Consumer;

/**
 * Functional interface for UI synchronization hooks that accept both driver and locator context.
 *
 * <p>This interface extends {@link Consumer}{@code <SmartWebDriver>} so it can be used directly as a
 * before/after hook in UI element definitions, and provides {@link #asConsumer(By)} to bind the
 * element's own locator to the wait function.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public interface ContextConsumer extends Consumer<SmartWebDriver> {

   /**
    * Returns a Consumer that applies this wait strategy to the element at the given locator.
    *
    * @param locator the By locator of the element to wait for
    * @return a Consumer bound to the given locator
    */
   Consumer<SmartWebDriver> asConsumer(By locator);

}
