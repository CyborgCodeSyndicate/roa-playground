package io.cyborgcode.roa.usage.ui.model;

import io.cyborgcode.roa.ui.annotations.InsertionElement;
import io.cyborgcode.roa.usage.ui.elements.InputFields;
import io.cyborgcode.roa.usage.ui.elements.SelectFields;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.With;

/** Values entered in the Locations form. */
@Getter
@Builder
@With
@NoArgsConstructor
@AllArgsConstructor
public class LocationDraft {
   @InsertionElement(elementEnum = InputFields.Data.LOCATION_NAME, locatorClass = InputFields.class, order = 1)
   private String name;

   @InsertionElement(elementEnum = InputFields.Data.LOCATION_CITY, locatorClass = InputFields.class, order = 2)
   private String city;

   @InsertionElement(elementEnum = InputFields.Data.LOCATION_STATE, locatorClass = InputFields.class, order = 3)
   private String state;

   @InsertionElement(elementEnum = InputFields.Data.LOCATION_ZIP, locatorClass = InputFields.class, order = 4)
   private String zip;

   @InsertionElement(elementEnum = InputFields.Data.LOCATION_PHONE, locatorClass = InputFields.class, order = 5)
   private String phone;

   @InsertionElement(elementEnum = InputFields.Data.LOCATION_FAX, locatorClass = InputFields.class, order = 6)
   private String fax;

   @InsertionElement(elementEnum = InputFields.Data.LOCATION_ADDRESS, locatorClass = InputFields.class, order = 7)
   private String address;

   @InsertionElement(elementEnum = InputFields.Data.LOCATION_NOTES, locatorClass = InputFields.class, order = 8)
   private String notes;

   @InsertionElement(elementEnum = SelectFields.Data.LOCATION_COUNTRY, locatorClass = SelectFields.class, order = 9)
   private String country;

   /** Returns the country reference code for the ticket countries. */
   public String countryCode() {
      return switch (country) {
         case "United States" -> "US";
         case "Germany" -> "DE";
         default -> throw new IllegalArgumentException("Unsupported fixture country: " + country);
      };
   }
}
