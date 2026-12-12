package io.cyborgcode.playground.api.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * A system user as {@code /admin/users} returns it, with its employee and role.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class SystemUserDto {

   private Integer id;
   private String userName;
   private Boolean deleted;
   private Boolean status;
   private EmployeeDto employee;
   private UserRoleDto userRole;

}
