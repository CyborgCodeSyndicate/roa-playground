package io.cyborgcode.roa.usage.db.queries;

import io.cyborgcode.roa.db.query.DbQuery;

/** Reads OrangeHRM leave state and cleanup by scenario-owned identities. */
public enum LeaveQueries implements DbQuery<LeaveQueries> {
    SERVER_DATE("SELECT CAST(CURRENT_DATE AS CHAR) AS current_date_iso"),
    REPORTING_LINKS("""
            SELECT erep_sup_emp_number, erep_sub_emp_number, erep_reporting_mode
            FROM hs_hr_emp_reportto
            WHERE erep_sub_emp_number = {employee} OR erep_sup_emp_number = {employee}
            ORDER BY erep_sup_emp_number, erep_sub_emp_number, erep_reporting_mode
            LIMIT 100
            """),
    OWNED_REQUESTS("""
            SELECT id, emp_number, leave_type_id, CAST(date_applied AS CHAR) AS applied_date
            FROM ohrm_leave_request
            WHERE emp_number = {employee} OR leave_type_id = {leaveType}
            ORDER BY id LIMIT 100
            """),
    OWNED_DAYS("""
            SELECT id, leave_request_id, emp_number, leave_type_id,
                   CAST(date AS CHAR) AS leave_date, status, CAST(length_days AS CHAR) AS length_days,
                   length_hours, duration_type,
                   CAST(start_time AS CHAR) AS start_time, CAST(end_time AS CHAR) AS end_time
            FROM ohrm_leave
            WHERE emp_number = {employee} OR leave_type_id = {leaveType}
               OR leave_request_id IN (
                   SELECT id FROM ohrm_leave_request WHERE emp_number = {employee} OR leave_type_id = {leaveType}
               )
            ORDER BY id LIMIT 100
            """),
    OWNED_ALLOCATIONS("""
            SELECT allocation.id, allocation.leave_id, allocation.entitlement_id,
                   CAST(allocation.length_days AS CHAR) AS length_days
            FROM ohrm_leave_leave_entitlement allocation
            JOIN ohrm_leave day ON day.id = allocation.leave_id
            JOIN ohrm_leave_request request ON request.id = day.leave_request_id
            WHERE allocation.entitlement_id = {entitlement}
               OR day.emp_number = {employee} OR day.leave_type_id = {leaveType}
               OR request.emp_number = {employee} OR request.leave_type_id = {leaveType}
            ORDER BY allocation.id LIMIT 100
            """),
    OWNED_ENTITLEMENTS("""
            SELECT id, emp_number, leave_type_id, CAST(no_of_days AS CHAR) AS no_of_days,
                   CAST(days_used AS CHAR) AS days_used, CAST(deleted AS UNSIGNED) AS deleted,
                   CAST(DATE(from_date) AS CHAR) AS period_start, CAST(DATE(to_date) AS CHAR) AS period_end
            FROM ohrm_leave_entitlement
            WHERE emp_number = {employee} OR leave_type_id = {leaveType} OR id = {entitlement}
            ORDER BY id LIMIT 100
            """),
    EMPLOYEE_BY_MARKER("""
            SELECT emp_number FROM hs_hr_employee WHERE employee_id = '{marker}' LIMIT 2
            """),
    ACCOUNT_BY_MARKER("""
            SELECT id, emp_number, CAST(deleted AS UNSIGNED) AS deleted
            FROM ohrm_user WHERE user_name = '{marker}' LIMIT 2
            """),
    LEAVE_TYPE_BY_MARKER("""
            SELECT id, CAST(deleted AS UNSIGNED) AS deleted FROM ohrm_leave_type WHERE name = '{marker}' LIMIT 2
            """);

    private final String statement;

    LeaveQueries(String statement) {
        this.statement = statement;
    }

    @Override
    public String query() {
        return statement;
    }

    @Override
    public LeaveQueries enumImpl() {
        return this;
    }
}
