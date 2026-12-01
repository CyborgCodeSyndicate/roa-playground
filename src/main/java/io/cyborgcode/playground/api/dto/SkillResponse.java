package io.cyborgcode.playground.api.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SkillResponse(Skill data) {
    public record Skill(int id, String name, String description) {
    }
}
