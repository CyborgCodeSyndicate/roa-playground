package io.cyborgcode.roa.usage.api.extractors;

public enum ApiResponsesJsonPaths {

    ITEM_IDS("data.id"),
    ITEM_NAMES("data.name"),
    ITEM_DESCRIPTIONS("data.description"),
    TOTAL("meta.total");

    private final String expression;

    ApiResponsesJsonPaths(String expression) {
        this.expression = expression;
    }

    public String getJsonPath() {
        return expression;
    }
}
