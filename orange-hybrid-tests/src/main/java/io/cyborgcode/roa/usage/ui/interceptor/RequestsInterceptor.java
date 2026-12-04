package io.cyborgcode.roa.usage.ui.interceptor;

import io.cyborgcode.roa.ui.parameters.DataIntercept;

public enum RequestsInterceptor implements DataIntercept<RequestsInterceptor> {

    ;

    private final String endpointSubString;

    RequestsInterceptor(final String endpointSubString) {
        this.endpointSubString = endpointSubString;
    }

    @Override
    public String getEndpointSubString() {
        return endpointSubString;
    }

    @Override
    public RequestsInterceptor enumImpl() {
        return this;
    }
}
