package io.cyborgcode.roa.usage.db;

/** Names database result columns and their indexed JSON paths for ROA assertions. */
public enum LeaveDbFields {
    ID("id"),
    EMPLOYEE("emp_number"),
    LEAVE_TYPE("leave_type_id"),
    REQUEST("leave_request_id"),
    LEAVE_DAY("leave_id"),
    ENTITLEMENT("entitlement_id"),
    CALENDAR_DATE("current_date_iso"),
    LEAVE_DATE("leave_date"),
    STATUS("status"),
    LENGTH_DAYS("length_days"),
    GRANTED_DAYS("no_of_days"),
    USED_DAYS("days_used"),
    PERIOD_START("period_start"),
    PERIOD_END("period_end"),
    DELETED("deleted"),
    SUPERVISOR("erep_sup_emp_number"),
    SUBORDINATE("erep_sub_emp_number"),
    REPORTING_MODE("erep_reporting_mode");

    private final String column;

    LeaveDbFields(String column) {
        this.column = column;
    }

    public String column() {
        return column;
    }

    /** Resolves the field on a specific row of a captured query response. */
    public String at(int rowIndex) {
        return "$[" + rowIndex + "]." + column;
    }
}
