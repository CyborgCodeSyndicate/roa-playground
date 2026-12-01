package io.cyborgcode.playground.api.dto;

import io.cyborgcode.playground.ui.elements.InputFields;
import io.cyborgcode.roa.ui.annotations.InsertionElement;

public record SkillDraft(
        @InsertionElement(elementEnum = InputFields.Data.NAME, locatorClass = InputFields.class, order = 1) String name,
        @InsertionElement(elementEnum = InputFields.Data.DESCRIPTION, locatorClass = InputFields.class, order = 2)
        String description) {

    public SkillDraft withDescription(String value) {
        return new SkillDraft(name, value);
    }
}
