package io.cyborgcode.playground.data.constants;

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
   public static final String OFFSET = "offset";
   public static final String SORT_FIELD = "sortField";
   public static final String SORT_ORDER = "sortOrder";
   public static final String USERNAME = "username";

   /**
    * Value of {@link #LIMIT} that returns all records instead of the first page.
    */
   public static final String ALL_RECORDS = "0";

   /**
    * Values of {@link #SORT_FIELD} and {@link #SORT_ORDER} that list employees oldest first, so new employees
    * are added after the pages already read.
    */
   public static final String BY_EMPLOYEE_NUMBER = "employee.empNumber";
   public static final String ASCENDING = "ASC";

}
