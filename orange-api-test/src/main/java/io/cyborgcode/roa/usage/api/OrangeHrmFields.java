package io.cyborgcode.roa.usage.api;

/** Names the REST Assured response paths used by OrangeHRM Leave flows. */
public enum OrangeHrmFields {
    ID("data.id"),
    EMPLOYEE_NUMBER("data.empNumber"),
    LEAVE_TYPE("data.leaveType.id"),
    ERROR_STATUS("error.status"),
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
    LISTED_REQUEST_TYPE("data[%d].leaveType.id"),
    LISTED_REQUEST_EMPLOYEE("data[%d].employee.empNumber"),
    LISTED_REQUEST_START("data[%d].dates.fromDate"),
    LISTED_REQUEST_END("data[%d].dates.toDate"),
    LISTED_REQUEST_STATUS_IDS("data[%d].leaveBreakdown.id"),
    LISTED_REQUEST_STATUS_DAYS("data[%d].leaveBreakdown[0].lengthDays");

    private final String path;

    OrangeHrmFields(String path) {
        this.path = path;
    }

    public String path() {
        return path;
    }

    public String at(int index) {
        return path.formatted(index);
    }
}
