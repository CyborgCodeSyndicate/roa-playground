package io.cyborgcode.playground.ui.elements;

public enum Screens {
    LOGIN("/auth/login"),
    DASHBOARD("/dashboard/index"),
    SKILLS("/admin/viewSkills"),
    ADD_SKILL("/admin/saveSkills"),
    ADD_EMPLOYEE("/pim/addEmployee"),
    EMPLOYEES("/pim/viewEmployeeList"),
    ADD_LEAVE_TYPE("/leave/defineLeaveType"),
    LEAVE_TYPES("/leave/leaveTypeList"),
    LEAVE_LIST("/leave/viewLeaveList"),
    BUZZ("/buzz/viewBuzz"),
    LOCATIONS("/admin/viewLocations"),
    ADD_LOCATION("/admin/saveLocation"),
    ADD_WORK_SHIFT("/admin/saveWorkShifts");

    private final String path;

    Screens(String path) {
        this.path = path;
    }

    public String path() {
        return path;
    }
}
