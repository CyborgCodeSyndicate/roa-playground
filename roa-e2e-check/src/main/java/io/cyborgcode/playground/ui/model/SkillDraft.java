package io.cyborgcode.playground.ui.model;

import io.cyborgcode.playground.ui.elements.InputFields;
import io.cyborgcode.roa.ui.annotations.InsertionElement;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.With;

/** Fields of an OrangeHRM skill form and API request. */
@Getter
@Builder
@With
@NoArgsConstructor
@AllArgsConstructor
public class SkillDraft {
   @InsertionElement(
         elementEnum = InputFields.Data.NAME,
         locatorClass = InputFields.class,
         order = 1)
   private String name;

   @InsertionElement(
         elementEnum = InputFields.Data.DESCRIPTION,
         locatorClass = InputFields.class,
         order = 2)
   private String description;
}
