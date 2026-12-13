package com.stockexa.config;



import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    @Bean
    public WebClient angelOneWebClient(AngelOneConfig config) {
        return WebClient.builder()
                .baseUrl(config.getBaseUrl())
                .build();
    }
}
