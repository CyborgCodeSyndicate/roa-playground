package io.cyborgcode.playground.api.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Body of the OrangeHRM bulk delete endpoints: {@code {"ids": [1, 2]}}.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IdsDto {

   private List<Integer> ids;

   public static IdsDto of(Integer... ids) {
      return new IdsDto(List.of(ids));
   }

}
