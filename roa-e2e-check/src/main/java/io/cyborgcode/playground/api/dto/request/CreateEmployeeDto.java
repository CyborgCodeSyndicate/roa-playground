package io.cyborgcode.playground.api.dto.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Body of {@code POST /pim/employees}: adds an employee. {@code middleName} is optional and left
 * out when {@code null}.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CreateEmployeeDto {

   private String firstName;
   private String middleName;
   private String lastName;
   private String employeeId;

}
