package io.cyborgcode.playground.ui;

import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

/** Selects native Chrome for a test that requires ChromeDriver even when Grid is present. */
public final class NativeChrome implements BeforeEachCallback, AfterEachCallback {
    private static final ThreadLocal<Boolean> REQUIRED = new ThreadLocal<>();

    static boolean required() {
        return Boolean.TRUE.equals(REQUIRED.get());
    }

    @Override
    public void beforeEach(ExtensionContext context) {
        REQUIRED.set(true);
    }

    @Override
    public void afterEach(ExtensionContext context) {
        REQUIRED.remove();
    }
}
