package io.cyborgcode.playground.base;

import io.cyborgcode.playground.service.SkillRing;
import io.cyborgcode.playground.ui.AppUiService;
import io.cyborgcode.roa.api.service.fluent.RestServiceFluent;
import io.cyborgcode.roa.db.service.fluent.DatabaseServiceFluent;

public final class Rings {
    public static final Class<RestServiceFluent> RING_OF_API = RestServiceFluent.class;
    public static final Class<AppUiService> RING_OF_UI = AppUiService.class;
    public static final Class<DatabaseServiceFluent> RING_OF_DB = DatabaseServiceFluent.class;
    public static final Class<SkillRing> RING_OF_SKILLS = SkillRing.class;

    private Rings() {
    }
}
