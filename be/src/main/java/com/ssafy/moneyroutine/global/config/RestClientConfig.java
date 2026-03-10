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

    @Value("${gms.base-url}")
    private String gmsBaseUrl;

    @Value("${gms.api-key}")
    private String gmsApiKey;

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

    @Bean(name = "gmsRestClient")
    public RestClient gmsRestClient() {
        log.info("GMS RestClient 생성: baseUrl={}", gmsBaseUrl);
        return RestClient.builder()
                .baseUrl(gmsBaseUrl)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader("x-goog-api-key", gmsApiKey)
                .build();
    }
}
