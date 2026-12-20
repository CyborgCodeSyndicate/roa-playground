package io.cyborgcode.roa.usage.ui.model;

/**
 * Unique inputs retained together for partial-failure cleanup.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public record SkillScenario(SkillDraft original, SkillDraft replacement, SkillDraft control) {
}
