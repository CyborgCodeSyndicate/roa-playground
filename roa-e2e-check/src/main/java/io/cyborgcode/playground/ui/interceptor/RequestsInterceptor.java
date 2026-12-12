package io.cyborgcode.playground.ui.interceptor;

import io.cyborgcode.playground.data.extractor.DataExtractorFunctions;
import io.cyborgcode.roa.ui.parameters.DataIntercept;

import static io.cyborgcode.roa.ui.config.UiConfigHolder.getUiConfig;

/**
 * URL patterns of the browser's REST calls that {@code @InterceptRequests} captures.
 *
 * <p>With {@code @InterceptRequests(requestUrlSubStrings = {RequestsInterceptor.Data.INTERCEPT_EMPLOYEES})}
 * ROA records the responses of the matching calls the page makes during the test, with their bodies.
 * {@link DataExtractorFunctions} reads values from them, and
 * {@code RING_OF_UI.interceptor().validateResponseHaveStatus(...)} checks their status codes. ROA's
 * {@code DataExtractorsUi.responseBodyExtraction} reads list responses through {@link #listUrlPrefix()}.
 *
 * <p>The nested {@link Data} class provides string constants for annotation-based references.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum RequestsInterceptor implements DataIntercept<RequestsInterceptor> {

   INTERCEPT_EMPLOYEES("/api/v2/pim/employees");

   public static final class Data {

      public static final String INTERCEPT_EMPLOYEES = "INTERCEPT_EMPLOYEES";

      private Data() {
      }

   }

   private static final String QUERY_START = "?";

   private final String endpointSubString;

   RequestsInterceptor(final String endpointSubString) {
      this.endpointSubString = endpointSubString;
   }

   @Override
   public String getEndpointSubString() {
      return endpointSubString;
   }

   /**
    * The start of the full URL of the list requests: the path followed by its query string. ROA's
    * {@code DataExtractorsUi.responseBodyExtraction} matches recorded responses by URL prefix only and
    * ignores the method; the POST that creates a record on the same path has no query string, so this
    * prefix leaves it out.
    *
    * @return the base URL, the path and {@code ?}
    */
   public String listUrlPrefix() {
      return getUiConfig().baseUrl() + endpointSubString + QUERY_START;
   }

   @Override
   public RequestsInterceptor enumImpl() {
      return this;
   }

}
