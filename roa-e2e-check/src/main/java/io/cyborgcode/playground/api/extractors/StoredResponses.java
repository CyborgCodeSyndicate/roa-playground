package io.cyborgcode.playground.api.extractors;

import io.cyborgcode.playground.api.AppEndpoints;
import io.cyborgcode.playground.api.dto.response.EmployeeDto;
import io.cyborgcode.playground.api.dto.response.EmployeeResponseDto;
import io.cyborgcode.roa.api.storage.StorageKeysApi;
import io.cyborgcode.roa.framework.quest.QuestHolder;
import io.cyborgcode.roa.framework.quest.SuperQuest;
import io.restassured.response.Response;

import java.util.Objects;

import static io.cyborgcode.playground.api.AppEndpoints.CREATE_EMPLOYEE;

/**
 * Reads records the application created from the API responses ROA stored for the quest.
 *
 * <p>Ids such as an employee's {@code empNumber} are only known from the response that created the
 * record. ROA stores every response under {@link StorageKeysApi#API}, keyed by endpoint, so the
 * latest {@code CREATE_EMPLOYEE} response (from the test or from {@code EMPLOYEE_API_PRECONDITION})
 * holds the employee. It is mapped to a DTO here; a single field, such as a new job title's id, is read
 * in the test with ROA's built-in {@code DataExtractorsApi.responseBodyExtraction}.
 *
 * <p>Test bodies use the no-argument methods, which read the quest bound to the current thread;
 * preconditions pass their quest.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public final class StoredResponses {

   private StoredResponses() {
   }

   public static EmployeeDto createdEmployee() {
      return createdEmployee(QuestHolder.get());
   }

   public static EmployeeDto createdEmployee(SuperQuest quest) {
      return storedResponse(quest, CREATE_EMPLOYEE).as(EmployeeResponseDto.class).getData();
   }

   private static Response storedResponse(SuperQuest quest, AppEndpoints endpoint) {
      return Objects.requireNonNull(
            quest.getStorage().sub(StorageKeysApi.API).get(endpoint, Response.class),
            "No " + endpoint + " response stored; create the record first");
   }

}
