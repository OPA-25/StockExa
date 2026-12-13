package com.stockexa.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AngelOneConfig {

    @Value("${angelone.base-url}")
    private String baseUrl;

    @Value("${angelone.api-key}")
    private String apiKey;

    @Value("${angelone.client-id}")
    private String clientId;

    @Value("${angelone.client-pin}")
    private String clientPin;

    @Value("${angelone.totp-secret}")
    private String totpSecret;

    public String getBaseUrl() {
        return baseUrl;
    }

    public String getApiKey() {
        return apiKey;
    }

    public String getClientId() {
        return clientId;
    }

    public String getClientPin() {
        return clientPin;
    }

    public String getTotpSecret() {
        return totpSecret;
    }
}