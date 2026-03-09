package com.ssafy.moneyroutine.global.ssafy;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SsafyApiHeader {

    @JsonProperty("apiName")
    private String apiName;

    @JsonProperty("transmissionDate")
    private String transmissionDate;

    @JsonProperty("transmissionTime")
    private String transmissionTime;

    @JsonProperty("institutionCode")
    private String institutionCode;

    @JsonProperty("fintechAppNo")
    private String fintechAppNo;

    @JsonProperty("apiServiceCode")
    private String apiServiceCode;

    @JsonProperty("institutionTransactionUniqueNo")
    private String institutionTransactionUniqueNo;

    @JsonProperty("apiKey")
    private String apiKey;

    @JsonProperty("userKey")
    private String userKey; // nullable (관리자 API에서는 불필요)
}
