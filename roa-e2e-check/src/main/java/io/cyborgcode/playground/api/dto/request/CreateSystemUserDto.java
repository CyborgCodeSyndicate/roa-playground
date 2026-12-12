package io.cyborgcode.playground.api.dto.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Body of {@code POST /admin/users}: adds a system user for an existing employee.
 *
 * <p>{@code userRoleId} 2 is the ESS role; {@code status} {@code true} enables the user. The
 * {@code empNumber} is the internal number of the employee, known only once the employee exists,
 * so the user precondition fills it in.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CreateSystemUserDto {

   private String username;
   private String password;
   private Boolean status;
   private Integer userRoleId;
   private Integer empNumber;

}
