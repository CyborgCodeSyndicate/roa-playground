package io.cyborgcode.playground.db.hooks;

import io.cyborgcode.playground.data.creator.DataCreator;
import io.cyborgcode.playground.db.SkillQueries;
import io.cyborgcode.roa.db.hooks.DbHookFlow;
import io.cyborgcode.roa.db.service.DatabaseService;
import org.apache.logging.log4j.util.TriConsumer;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public enum SkillDbHooks implements DbHookFlow<SkillDbHooks> {
    SEED,
    CLEAN;

    private static final Map<DatabaseService, String> OWNED = new ConcurrentHashMap<>();
    public static final String FIXTURE_KEY = "db-skill";
    public static final String FIXTURE_DESCRIPTION = "Owned by the database hook.";

    public static final class Data {
        public static final String SEED = "SEED";
        public static final String CLEAN = "CLEAN";

        private Data() {
        }
    }

    @Override
    public TriConsumer<DatabaseService, Map<Object, Object>, String[]> flow() {
        return this == SEED ? SkillDbHooks::create : SkillDbHooks::remove;
    }

    private static void create(DatabaseService db, Map<Object, Object> hookData, String[] args) {
        String name = DataCreator.newSkill().name();
        OWNED.put(db, name);
        db.query(SkillQueries.ADD.namedWithDescription(name, FIXTURE_DESCRIPTION));
        if (db.query(SkillQueries.FIND.named(name)).getRows().size() != 1) {
            throw new IllegalStateException("The DB hook could not create its fixture.");
        }
        hookData.put(args[0], name);
    }

    private static void remove(DatabaseService db, Map<Object, Object> hookData, String[] args) {
        String name = OWNED.remove(db);
        if (name != null) {
            db.query(SkillQueries.REMOVE.named(name));
            if (!db.query(SkillQueries.FIND.named(name)).getRows().isEmpty()) {
                throw new IllegalStateException("The DB hook fixture survived cleanup.");
            }
        }
    }

    @Override
    public SkillDbHooks enumImpl() {
        return this;
    }
}
