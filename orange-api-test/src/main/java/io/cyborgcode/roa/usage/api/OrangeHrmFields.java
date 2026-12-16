package io.cyborgcode.roa.usage.api;

/** Names the REST Assured response paths used by OrangeHRM Leave flows. */
public enum OrangeHrmFields {
    ID("data.id"),
    EMPLOYEE_NUMBER("data.empNumber"),
    LEAVE_TYPE("data.leaveType.id"),
    ERROR_MESSAGE("error.message"),
    INVALID_PARAMETER_KEYS("error.data.invalidParamKeys"),
    GRANTED_BALANCE("data.balance.entitled"),
    AVAILABLE_BALANCE("data.balance.balance"),
    PERIOD_START("meta.currentLeavePeriod.startDate"),
    PERIOD_END("meta.currentLeavePeriod.endDate"),
    HOLIDAY_DATES("data.date"),
    TOTAL("meta.total"),
    WORKWEEK_FRIDAY("data.friday"),
    WORKWEEK_SATURDAY("data.saturday"),
    WORKWEEK_SUNDAY("data.sunday"),
    WORKWEEK_MONDAY("data.monday"),
    WORKWEEK_TUESDAY("data.tuesday"),
    WORKWEEK_WEDNESDAY("data.wednesday"),
    WORKWEEK_THURSDAY("data.thursday"),
    FIRST_REQUEST_TYPE("data[0].leaveType.id"),
    FIRST_REQUEST_EMPLOYEE("data[0].employee.empNumber"),
    FIRST_REQUEST_START("data[0].dates.fromDate"),
    FIRST_REQUEST_END("data[0].dates.toDate"),
    FIRST_REQUEST_STATUS_IDS("data[0].leaveBreakdown.id"),
    FIRST_REQUEST_PENDING_DAYS("data[0].leaveBreakdown[0].lengthDays");

    private final String path;

    OrangeHrmFields(String path) {
        this.path = path;
    }

    public String path() {
        return path;
    }
}
