package io.cyborgcode.playground.api.authentication;

import io.cyborgcode.roa.api.client.RestClientImpl;
import io.cyborgcode.roa.api.service.RestService;
import io.cyborgcode.roa.api.validator.RestResponseValidator;
import io.qameta.allure.Allure;
import io.restassured.response.Response;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Scope;

@Configuration
public class ApiReporting {
    @Bean
    @Primary
    @Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
    RestService safeReportingRestService(RestResponseValidator validator) {
        return create(validator);
    }

    public static RestService create(RestResponseValidator validator) {
        return new RestService(new RestClientImpl() {
            @Override
            protected void printRequest(String method, String url, String body, String headers) {
                Allure.step(method + " " + url);
            }

            @Override
            protected void printResponse(String method, String url, Response response, long duration) {
                Allure.step(method + " returned HTTP " + response.statusCode() + " in " + duration + " ms");
            }
        }, validator);
    }
}
