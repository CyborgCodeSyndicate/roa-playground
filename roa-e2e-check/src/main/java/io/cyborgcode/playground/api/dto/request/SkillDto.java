package io.cyborgcode.playground.api.dto.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Body of {@code POST /admin/skills} (adds a skill) and {@code PUT /admin/skills/{id}} (updates it).
 * Only {@code name} is required, and the name must be unique.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SkillDto {

   private String name;
   private String description;

}
