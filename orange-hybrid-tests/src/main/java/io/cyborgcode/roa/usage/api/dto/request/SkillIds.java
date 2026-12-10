package io.cyborgcode.roa.usage.api.dto.request;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

/** Skill identifiers to delete, as the OrangeHRM delete endpoint expects them. */
@Getter
@AllArgsConstructor
public class SkillIds {

    private final List<Integer> ids;
}
