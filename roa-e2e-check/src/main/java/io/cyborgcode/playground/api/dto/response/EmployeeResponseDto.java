package io.cyborgcode.playground.api.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response of {@code POST /pim/employees}: {@code {"data": {employee}, "meta": [], "rels": []}}.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class EmployeeResponseDto {

   private EmployeeDto data;

}
