package com.fraudstop.ml.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    @Bean
    public WebClient modelServiceWebClient(@Value("${model-service.url}") String modelServiceUrl) {
        return WebClient.builder()
                .baseUrl(modelServiceUrl)
                .build();
    }
}
