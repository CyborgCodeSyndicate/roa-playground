package io.cyborgcode.playground.ui.interceptor;

import io.cyborgcode.roa.ui.parameters.DataIntercept;

import static io.cyborgcode.roa.ui.config.UiConfigHolder.getUiConfig;

public enum OrangeRequests implements DataIntercept<OrangeRequests> {
    SKILLS("/api/v2/admin/skills");

    public static final class Data {
        public static final String SKILLS = "SKILLS";

        private Data() {
        }
    }

    public static final String TOTAL_PATH = "$.meta.total";

    private final String path;

    OrangeRequests(String path) {
        this.path = path;
    }

    @Override
    public String getEndpointSubString() {
        return path;
    }

    public String urlPrefix() {
        return getUiConfig().baseUrl() + path;
    }

    @Override
    public OrangeRequests enumImpl() {
        return this;
    }
}
