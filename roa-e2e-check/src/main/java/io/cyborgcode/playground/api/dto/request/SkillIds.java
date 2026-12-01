package io.cyborgcode.playground.api.dto.request;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

/** Skill identifiers owned by the current test. */
@Getter
@AllArgsConstructor
public class SkillIds {
   private final List<Integer> ids;

   public SkillIds(int id) {
      this(List.of(id));
   }
}
