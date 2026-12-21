package io.cyborgcode.roa.usage.api.extractors;

import io.cyborgcode.roa.api.storage.StorageKeysApi;
import io.cyborgcode.roa.framework.quest.QuestHolder;
import io.cyborgcode.roa.usage.api.dto.response.EmployeeDto;
import io.cyborgcode.roa.usage.api.dto.response.EmployeeResponseDto;
import io.restassured.response.Response;

import java.util.Objects;

import static io.cyborgcode.roa.usage.api.AppEndpoints.CREATE_EMPLOYEE;

/**
 * Reads records the application created from the API responses ROA stored for the quest.
 *
 * <p>Ids such as an employee's {@code empNumber} are only known from the response that created the
 * record. ROA stores every response under {@link StorageKeysApi#API}, keyed by endpoint, so the latest
 * {@code CREATE_EMPLOYEE} response holds the employee. It is mapped to a DTO here; a single field, such
 * as a new job title's id, is read in the test with ROA's built-in
 * {@code DataExtractorsApi.responseBodyExtraction}.
 *
 * <p>The methods read the quest bound to the current thread, so test bodies call them directly.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public final class StoredResponses {

   private StoredResponses() {
   }

   public static EmployeeDto createdEmployee() {
      Response response = Objects.requireNonNull(
            QuestHolder.get().getStorage().sub(StorageKeysApi.API).get(CREATE_EMPLOYEE, Response.class),
            "No " + CREATE_EMPLOYEE + " response stored; create the employee first");
      return response.as(EmployeeResponseDto.class).getData();
   }

}
