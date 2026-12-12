package io.cyborgcode.playground.api.dto.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Body of {@code PUT /pim/employees/{empNumber}/personal-details}.
 *
 * <p>The names and Employee Id are required by the endpoint, so the body repeats the employee's
 * current values. Fields left {@code null} are not sent: OrangeHRM answers 500 when it gets
 * {@code null} for fields such as {@code nationalityId}.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PersonalDetailsDto {

   private String firstName;
   private String middleName;
   private String lastName;
   private String employeeId;
   private String otherId;
   private String drivingLicenseNo;

}
