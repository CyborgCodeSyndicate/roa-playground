package io.cyborgcode.playground.api.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Response of {@code GET /admin/users}: the matching users and {@code meta.total}.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class SystemUserListDto {

   private List<SystemUserDto> data;
   private ListMetaDto meta;

}
