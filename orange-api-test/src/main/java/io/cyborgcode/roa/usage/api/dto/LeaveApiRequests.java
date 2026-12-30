package io.cyborgcode.roa.usage.api.dto;

import java.time.LocalDate;
import java.util.List;

/** Maps the request bodies for owned OrangeHRM leave fixtures and submissions. */
public final class LeaveApiRequests {
    private LeaveApiRequests() {
    }

    /** Defines the fields used to create the synthetic employee. */
    public record Employee(String firstName, String lastName, String employeeId) {
    }

    /** Links an employee to a supervisor by employee number and reporting method. */
    public record Supervisor(int empNumber, int reportingMethodId) {
    }

    /** Defines the fields used to create the employee's application account. */
    public record User(String username, String password, boolean status, int userRoleId, int empNumber) {
        @Override
        public String toString() {
            return "User[empNumber=" + empNumber + "]";
        }
    }

    /** Defines the leave type provisioned for one employee. */
    public record LeaveType(String name, boolean situational) {
    }

    /** Assigns days for the owned employee, leave type and period. */
    public record Entitlement(int empNumber, int leaveTypeId, int entitlement, String fromDate, String toDate) {
    }

    /** Submits leave over an inclusive date range for the session employee. */
    public record LeaveRequest(int leaveTypeId, String fromDate, String toDate, Duration duration) {
        public static LeaveRequest fullDay(int leaveTypeId, LocalDate fromDate, LocalDate toDate) {
            return new LeaveRequest(leaveTypeId, fromDate.toString(), toDate.toString(), new Duration("full_day"));
        }
    }

    /** Describes how OrangeHRM should interpret each selected day. */
    public record Duration(String type) {
    }

    /** Changes the state of an existing leave request. */
    public record LeaveAction(String action) {
    }

    /** Selects owned resources for a collection deletion. */
    public record Ids(List<Integer> ids) {
        public Ids(int id) {
            this(List.of(id));
        }
    }
}
