package com.ssafy.moneyroutine.global.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

@Slf4j
@Configuration
public class RestClientConfig {

    @Value("${ssafy.api.base-url}")
    private String ssafyApiBaseUrl;

    @Value("${ssafy.api.key}")
    private String ssafyApiKey;

    @Bean(name = "ssafyRestClient")
    public RestClient ssafyRestClient() {
        log.info("SSAFY API RestClient 생성: baseUrl={}", ssafyApiBaseUrl);

        return RestClient.builder()
                .baseUrl(ssafyApiBaseUrl)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader("apiKey", ssafyApiKey)
                .build();
    }
}
