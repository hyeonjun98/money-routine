package com.ssafy.moneyroutine.global.ssafy;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "ssafy.api")
public class SsafyApiProperties {

    private String baseUrl;
    private String key;
    private String institutionCode;
    private String fintechAppNo;
}
