package io.cyborgcode.playground.ui.model;

import io.cyborgcode.roa.ui.annotations.InsertionElement;
import io.cyborgcode.playground.ui.elements.InputFields;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import static io.cyborgcode.playground.ui.elements.InputFields.Data.JOB_DESCRIPTION_FIELD;
import static io.cyborgcode.playground.ui.elements.InputFields.Data.JOB_TITLE_FIELD;

/**
 * Domain model of a job title as entered on the Admin "Add Job Title" page.
 *
 * <p>Fields annotated with {@link InsertionElement} are typed into the Job Title and Job
 * Description fields by {@code quest.use(RING_OF_UI).insertion().insertData(jobTitle)}.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
public class JobTitle {

   @InsertionElement(locatorClass = InputFields.class, elementEnum = JOB_TITLE_FIELD, order = 1)
   private String title;

   @InsertionElement(locatorClass = InputFields.class, elementEnum = JOB_DESCRIPTION_FIELD, order = 2)
   private String description;

}
