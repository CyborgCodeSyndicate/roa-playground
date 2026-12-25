package io.cyborgcode.roa.usage.common.base;

import io.cyborgcode.roa.db.service.fluent.DatabaseServiceFluent;
import io.cyborgcode.roa.usage.common.service.LocationsService;
import io.cyborgcode.roa.usage.common.service.SkillsService;
import io.cyborgcode.roa.usage.ui.AppUiService;
import lombok.experimental.UtilityClass;

/**
 * Registers the application rings.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@UtilityClass
public class Rings {

   public static final Class<AppUiService> RING_OF_UI = AppUiService.class;
   public static final Class<LocationsService> RING_OF_LOCATIONS = LocationsService.class;
   public static final Class<SkillsService> RING_OF_SKILLS = SkillsService.class;
   public static final Class<DatabaseServiceFluent> RING_OF_DB = DatabaseServiceFluent.class;
}
