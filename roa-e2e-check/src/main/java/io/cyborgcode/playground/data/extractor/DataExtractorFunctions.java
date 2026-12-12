package io.cyborgcode.playground.data.extractor;

import com.jayway.jsonpath.JsonPath;
import io.cyborgcode.roa.framework.storage.DataExtractor;
import io.cyborgcode.roa.framework.storage.DataExtractorImpl;
import io.cyborgcode.roa.ui.components.interceptor.ApiResponse;
import io.cyborgcode.roa.ui.storage.StorageKeysUi;

import java.util.List;

/**
 * Data extractors for the browser responses captured with {@code @InterceptRequests}.
 *
 * <p>OrangeHRM pages call the same REST path to read and to create records, for example
 * {@code /api/v2/pim/employees}. The extractor here keeps only the {@code POST} responses, which
 * describe the record the page created, and reads a value from the most recent one.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public final class DataExtractorFunctions {

   private static final String POST = "POST";
   private static final String JSON_OBJECT_START = "{";
   private static final int BODY_PREVIEW_LENGTH = 300;

   private DataExtractorFunctions() {
   }

   /**
    * Reads a value from the latest intercepted {@code POST} response whose URL contains the given text.
    *
    * @param urlSubString part of the request URL, as registered in {@code RequestsInterceptor}
    * @param jsonPath     JsonPath of the value in the response body
    * @param <T>          type of the value
    * @return an extractor for {@code retrieve(...)} in a test
    * @throws IllegalStateException when no such response was intercepted
    */
   public static <T> DataExtractor<T> createdRecordField(String urlSubString, String jsonPath) {
      return new DataExtractorImpl<>(
            StorageKeysUi.UI,
            StorageKeysUi.RESPONSES,
            raw -> JsonPath.read(latestPost(raw, urlSubString).getBody(), jsonPath));
   }

   @SuppressWarnings("unchecked")
   private static ApiResponse latestPost(Object raw, String urlSubString) {
      List<ApiResponse> posts = List.copyOf((List<ApiResponse>) raw).stream()
            .filter(response -> POST.equals(response.getMethod()))
            .filter(response -> response.getUrl().contains(urlSubString))
            .toList();
      if (posts.isEmpty()) {
         throw new IllegalStateException("No intercepted POST response for " + urlSubString);
      }
      ApiResponse latest = posts.get(posts.size() - 1);
      String body = String.valueOf(latest.getBody());
      if (!body.startsWith(JSON_OBJECT_START)) {
         throw new IllegalStateException(String.format("Intercepted POST response for %s has no JSON body: %s",
               urlSubString, body.substring(0, Math.min(body.length(), BODY_PREVIEW_LENGTH))));
      }
      return latest;
   }

}
