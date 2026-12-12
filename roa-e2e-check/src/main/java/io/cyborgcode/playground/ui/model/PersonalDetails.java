package io.cyborgcode.playground.ui.model;

import io.cyborgcode.roa.ui.annotations.InsertionElement;
import io.cyborgcode.playground.ui.elements.InputFields;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import static io.cyborgcode.playground.ui.elements.InputFields.Data.LICENSE_NUMBER_FIELD;
import static io.cyborgcode.playground.ui.elements.InputFields.Data.OTHER_ID_FIELD;

/**
 * Domain model of the identification data on an employee's "Personal Details" tab.
 *
 * <p>Fields annotated with {@link InsertionElement} are typed into the Other Id and Driver's
 * License Number fields by {@code quest.use(RING_OF_UI).insertion().insertData(details)}.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
public class PersonalDetails {

   @InsertionElement(locatorClass = InputFields.class, elementEnum = OTHER_ID_FIELD, order = 1)
   private String otherId;

   @InsertionElement(locatorClass = InputFields.class, elementEnum = LICENSE_NUMBER_FIELD, order = 2)
   private String licenseNumber;

}
