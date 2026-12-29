package io.cyborgcode.playground.data.creator;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

/** Two independently addressable employees owned by one scenario. */
@Getter
@AllArgsConstructor
public class EmployeePair {
   private final Employee first;
   private final Employee second;

   public List<Employee> employees() {
      return List.of(first, second);
   }

   @Getter
   @AllArgsConstructor
   public static class Employee {
      private final String firstName;
      private final String lastName;
      private final String employeeId;

      public String displayName() {
         return firstName + " " + lastName;
      }
   }
}
