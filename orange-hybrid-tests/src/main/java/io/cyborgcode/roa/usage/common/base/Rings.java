package io.cyborgcode.roa.usage.common.base;

import io.cyborgcode.roa.api.service.fluent.RestServiceFluent;
import io.cyborgcode.roa.db.service.fluent.DatabaseServiceFluent;
import io.cyborgcode.roa.framework.quest.Quest;
import io.cyborgcode.roa.usage.common.service.EmployeeService;
import io.cyborgcode.roa.usage.ui.AppUiService;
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
 *   <li>{@link #RING_OF_UI} — Selenium-based UI interactions (inputs, buttons, selects, links, alerts and
 *       tables)
 *   <li>{@link #RING_OF_EMPLOYEES} — Employee flows in the PIM module
 * </ul>
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@UtilityClass
public class Rings {

   public static final Class<RestServiceFluent> RING_OF_API = RestServiceFluent.class;
   public static final Class<DatabaseServiceFluent> RING_OF_DB = DatabaseServiceFluent.class;
   public static final Class<AppUiService> RING_OF_UI = AppUiService.class;
   public static final Class<EmployeeService> RING_OF_EMPLOYEES = EmployeeService.class;

}
