package io.cyborgcode.playground.ui.model;

import io.cyborgcode.roa.ui.annotations.InsertionElement;
import io.cyborgcode.playground.ui.elements.InputFields;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import static io.cyborgcode.playground.ui.elements.InputFields.Data.EDIT_JOB_DESCRIPTION_FIELD;

/**
 * New description for an existing job title, entered on the job title's edit page.
 *
 * <p>The field is bound to {@code EDIT_JOB_DESCRIPTION_FIELD}, whose before-hook waits until the edit
 * page has loaded the job title, so the inserted text is not overwritten by the loaded record.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
public class JobDescription {

   @InsertionElement(locatorClass = InputFields.class, elementEnum = EDIT_JOB_DESCRIPTION_FIELD, order = 1)
   private String description;

}
