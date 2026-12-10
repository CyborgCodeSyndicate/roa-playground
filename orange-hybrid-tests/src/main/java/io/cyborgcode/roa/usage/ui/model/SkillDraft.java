package io.cyborgcode.roa.usage.ui.model;

import io.cyborgcode.roa.ui.annotations.InsertionElement;
import io.cyborgcode.roa.usage.ui.elements.InputFields;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Fields of the OrangeHRM skill form. */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SkillDraft {

    @InsertionElement(
            elementEnum = InputFields.Data.SKILL_NAME,
            locatorClass = InputFields.class,
            order = 1)
    private String name;

    @InsertionElement(
            elementEnum = InputFields.Data.SKILL_DESCRIPTION,
            locatorClass = InputFields.class,
            order = 2)
    private String description;
}
