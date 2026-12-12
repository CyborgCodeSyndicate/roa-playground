package io.cyborgcode.playground.api.retry;

import io.cyborgcode.roa.api.service.RestService;
import io.cyborgcode.roa.framework.retry.RetryCondition;
import io.cyborgcode.roa.framework.retry.RetryConditionImpl;

import java.util.List;

import static io.cyborgcode.playground.api.AppEndpoints.GET_JOB_TITLES;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.JOB_TITLE_TITLES;
import static io.cyborgcode.playground.data.constants.QueryParams.ALL_RECORDS;
import static io.cyborgcode.playground.data.constants.QueryParams.LIMIT;

/**
 * Project-specific conditions for {@code retryUntil} on the API ring, for waits ROA's built-in
 * {@code RetryConditionApi} cannot express.
 *
 * <p>Each condition is a {@link RetryConditionImpl}: a function that reads the current state through the
 * ring's {@link RestService}, which carries the quest's session, and a predicate the state must meet.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public final class ApiRetryConditions {

   private ApiRetryConditions() {
   }

   /**
    * Waits until the job title list no longer contains a title.
    *
    * @param title the job title that should disappear
    * @return the condition, reading all job titles on every attempt
    */
   public static RetryCondition<List<String>> jobTitleNotListed(String title) {
      return new RetryConditionImpl<>(
            service -> ((RestService) service)
                  .request(GET_JOB_TITLES.withQueryParam(LIMIT, ALL_RECORDS))
                  .jsonPath().getList(JOB_TITLE_TITLES.getJsonPath(), String.class),
            titles -> !titles.contains(title));
   }

}
