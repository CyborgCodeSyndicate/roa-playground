package io.cyborgcode.playground.api.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** OrangeHRM skill item response. */
@Getter
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class SkillResponse {
   private Skill data;

   @Getter
   @NoArgsConstructor
   @JsonIgnoreProperties(ignoreUnknown = true)
   public static class Skill {
      private int id;
      private String name;
      private String description;
   }
}
