package io.cyborgcode.roa.usage.ui.authentication;

import io.cyborgcode.roa.framework.quest.QuestHolder;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import org.openqa.selenium.Cookie;

import java.util.Objects;

import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_UI;

/**
 * The OrangeHRM session cookie ({@code orangehrm}), which the REST API accepts as authentication.
 *
 * <p>UI tests that call the API in the test body reuse the browser's login with
 * {@link #getSessionCookie()}, which reads the quest bound to the current thread:
 *
 * <pre>{@code
 * quest
 *     .use(RING_OF_API)
 *     .request(GET_JOB_TITLES.withHeader(Headers.COOKIE, SessionCookie.getSessionCookie()));
 * }</pre>
 *
 * <p>API tests do not need it: {@code AppAuth} opens a session without a browser and ROA adds its
 * cookie to every request.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public final class SessionCookie {

   public static final String SESSION_COOKIE_NAME = "orangehrm";

   private SessionCookie() {
   }

   public static String getSessionCookie() {
      Cookie cookie = Objects.requireNonNull(
            QuestHolder.get().artifact(RING_OF_UI, SmartWebDriver.class)
                  .getOriginal()
                  .manage()
                  .getCookieNamed(SESSION_COOKIE_NAME),
            "OrangeHRM session cookie not found!");
      return format(cookie.getValue());
   }

   /**
    * Formats a session id as the value of a {@code Cookie} header.
    *
    * @param sessionId the value of the {@code orangehrm} cookie
    * @return {@code orangehrm=<sessionId>}
    */
   public static String format(String sessionId) {
      return SESSION_COOKIE_NAME + "=" + sessionId;
   }

}
