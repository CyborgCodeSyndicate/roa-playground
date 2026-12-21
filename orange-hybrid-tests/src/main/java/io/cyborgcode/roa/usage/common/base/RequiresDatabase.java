package io.cyborgcode.roa.usage.common.base;

import org.junit.jupiter.api.extension.ExtendWith;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Runs a test class or method only when the OrangeHRM database can be reached.
 *
 * <p>The OrangeHRM database is reached through an SSH tunnel ({@code db.default.*} in
 * {@code config-<env>.properties}) and its password is never committed: it is passed as
 * {@code -Ddb.default.password=...}. Without the password or the tunnel, tests annotated with
 * {@code @RequiresDatabase} are skipped, so runs without the database stay green. A refused password fails
 * them instead. Either way they stop before creating test data that only the database could clean up; see
 * {@link DatabaseAvailableCondition}.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@ExtendWith(DatabaseAvailableCondition.class)
public @interface RequiresDatabase {
}
