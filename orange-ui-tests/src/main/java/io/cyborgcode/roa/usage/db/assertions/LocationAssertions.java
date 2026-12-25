package io.cyborgcode.roa.usage.db.assertions;

import io.cyborgcode.roa.usage.db.extractors.LocationPaths;
import io.cyborgcode.roa.usage.ui.model.LocationDraft;
import io.cyborgcode.roa.validator.core.Assertion;

import static io.cyborgcode.roa.db.validator.DbAssertionTarget.QUERY_RESULT;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;
import static io.cyborgcode.roa.usage.db.assertions.SkillAssertions.rows;

/**
 * Persistence assertions for complete location data.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public final class LocationAssertions {
   private LocationAssertions() {
   }

   /** Returns complete persistence assertions. */
   public static Assertion[] stored(LocationDraft location, int id) {
      return new Assertion[] {rows(1), value(LocationPaths.ID, id),
            value(LocationPaths.NAME, location.getName()), value(LocationPaths.COUNTRY, location.countryCode()),
            value(LocationPaths.CITY, location.getCity()), value(LocationPaths.STATE, location.getState()),
            value(LocationPaths.ZIP, location.getZip()), value(LocationPaths.PHONE, location.getPhone()),
            value(LocationPaths.FAX, location.getFax()), value(LocationPaths.ADDRESS, location.getAddress()),
            value(LocationPaths.NOTES, location.getNotes())};
   }

   private static Assertion value(LocationPaths field, Object expected) {
      return Assertion.builder().target(QUERY_RESULT).key(field.path()).type(IS).expected(expected).build();
   }
}
