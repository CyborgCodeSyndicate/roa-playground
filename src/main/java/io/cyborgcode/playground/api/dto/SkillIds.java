package io.cyborgcode.playground.api.dto;

import java.util.List;

public record SkillIds(List<Integer> ids) {
    public SkillIds(int id) {
        this(List.of(id));
    }
}
