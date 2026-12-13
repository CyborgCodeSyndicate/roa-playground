package io.cyborgcode.playground.base;

import io.cyborgcode.roa.api.service.fluent.RestServiceFluent;
import io.cyborgcode.roa.db.service.fluent.DatabaseServiceFluent;
import io.cyborgcode.roa.framework.quest.Quest;
import io.cyborgcode.playground.service.AddEmployeeFormService;
import io.cyborgcode.playground.service.AdminService;
import io.cyborgcode.playground.service.EmployeeListService;
import io.cyborgcode.playground.service.EmployeeService;
import io.cyborgcode.playground.service.JobDetailsService;
import io.cyborgcode.playground.service.LoginService;
import io.cyborgcode.playground.service.PersonalDetailsService;
import io.cyborgcode.playground.ui.AppUiService;
import lombok.experimental.UtilityClass;

/**
 * Central registry for ROA "rings" (fluent API facades) used in the OrangeHRM test suite.
 *
 * <p>A ring represents the concrete fluent service implementation that backs {@link Quest#use(Class)}.
 * Tests switch between rings to access different testing capabilities:
 *
 * <ul>
 *   <li>{@link #RING_OF_API} — REST API operations via RestAssured (cleanup and API-side checks)
 *   <li>{@link #RING_OF_DB} — SQL queries against the OrangeHRM MariaDB database
 *   <li>{@link #RING_OF_UI} — Selenium-based UI interactions (inputs, buttons, links, alerts, tables,
 *       radios, checkboxes, tabs, the side menu, loaders, filter panels and dialogs)
 *   <li>{@link #RING_OF_LOGIN} — Signing in to and out of OrangeHRM
 *   <li>{@link #RING_OF_EMPLOYEES} — Employee flows in the PIM module
 *   <li>{@link #RING_OF_EMPLOYEE_LIST} — The Employee List page: side menu, filter panel, bulk selection
 *   <li>{@link #RING_OF_PERSONAL_DETAILS} — Changes on an employee's Personal Details tab
 *   <li>{@link #RING_OF_ADMIN} — Job titles and system users in the Admin module
 *   <li>{@link #RING_OF_ADD_EMPLOYEE_FORM} — The Add Employee form's fields before saving
 *   <li>{@link #RING_OF_JOB_DETAILS} — An employee's Job tab, browser history and a second browser tab
 * </ul>
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@UtilityClass
public class Rings {

   public static final Class<RestServiceFluent> RING_OF_API = RestServiceFluent.class;
   public static final Class<DatabaseServiceFluent> RING_OF_DB = DatabaseServiceFluent.class;
   public static final Class<AppUiService> RING_OF_UI = AppUiService.class;
   public static final Class<LoginService> RING_OF_LOGIN = LoginService.class;
   public static final Class<EmployeeService> RING_OF_EMPLOYEES = EmployeeService.class;
   public static final Class<EmployeeListService> RING_OF_EMPLOYEE_LIST = EmployeeListService.class;
   public static final Class<PersonalDetailsService> RING_OF_PERSONAL_DETAILS = PersonalDetailsService.class;
   public static final Class<AdminService> RING_OF_ADMIN = AdminService.class;
   public static final Class<AddEmployeeFormService> RING_OF_ADD_EMPLOYEE_FORM = AddEmployeeFormService.class;
   public static final Class<JobDetailsService> RING_OF_JOB_DETAILS = JobDetailsService.class;

}
