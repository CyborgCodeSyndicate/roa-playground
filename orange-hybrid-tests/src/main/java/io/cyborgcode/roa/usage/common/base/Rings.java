package io.cyborgcode.roa.usage.common.base;


import io.cyborgcode.roa.api.service.fluent.RestServiceFluent;
import io.cyborgcode.roa.db.service.fluent.DatabaseServiceFluent;
import io.cyborgcode.roa.usage.common.service.SkillRing;
import io.cyborgcode.roa.usage.ui.AppUiService;
import lombok.experimental.UtilityClass;

@UtilityClass
public class Rings {

    public static final Class<AppUiService> RING_OF_UI = AppUiService.class;
    public static final Class<RestServiceFluent> RING_OF_API = RestServiceFluent.class;
    public static final Class<DatabaseServiceFluent> RING_OF_DB = DatabaseServiceFluent.class;
    public static final Class<SkillRing> RING_OF_SKILLS = SkillRing.class;
}
