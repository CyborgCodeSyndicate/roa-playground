package io.cyborgcode.playground.ui.authentication;

import io.cyborgcode.playground.data.test_data.Data;

import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * HTTP Basic Authentication gate that protects the whole OrangeHRM host.
 *
 * <p>Every request needs the site credentials from {@code test_data} ({@code site.username},
 * {@code site.password}) before the OrangeHRM login is reached:
 *
 * <ul>
 *   <li>the browser opens its first URL with the credentials embedded
 *       ({@link #withCredentials(String)}); Chrome then answers later challenges of the same host
 *       from its authentication cache,
 *   <li>API calls send the {@link #authorizationHeader()} value as the {@code Authorization} header.
 * </ul>
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public final class SiteGate {

   private static final String BASIC_SCHEME = "Basic ";

   private SiteGate() {
   }

   /**
    * Returns the given URL with the site credentials embedded as user info.
    *
    * @param url an absolute URL of the OrangeHRM host
    * @return the same URL prefixed with {@code user:password@}
    */
   public static String withCredentials(String url) {
      URI uri = URI.create(url);
      try {
         return new URI(uri.getScheme(), credentials(), uri.getHost(), uri.getPort(), uri.getPath(), uri.getQuery(),
               uri.getFragment()).toString();
      } catch (URISyntaxException e) {
         throw new IllegalArgumentException("Cannot add site credentials to URL: " + url, e);
      }
   }

   /**
    * Returns the {@code Authorization} header value for the site gate.
    *
    * @return {@code Basic <base64(user:password)>}
    */
   public static String authorizationHeader() {
      return BASIC_SCHEME + Base64.getEncoder().encodeToString(credentials().getBytes(StandardCharsets.UTF_8));
   }

   private static String credentials() {
      return Data.testData().siteUsername() + ":" + Data.testData().sitePassword();
   }

}
