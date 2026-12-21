package io.cyborgcode.roa.usage.common.data.constants;

import lombok.experimental.UtilityClass;

/**
 * Query parameter names, and their special values, for the OrangeHRM REST API.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@UtilityClass
public class QueryParams {

   public static final String LIMIT = "limit";
   public static final String NAME_OR_ID = "nameOrId";

   /**
    * Value of {@link #LIMIT} that returns all records instead of the first page.
    */
   public static final String ALL_RECORDS = "0";

}
