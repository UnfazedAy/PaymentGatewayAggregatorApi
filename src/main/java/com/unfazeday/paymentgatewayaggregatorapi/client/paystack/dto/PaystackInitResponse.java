package com.unfazeday.paymentgatewayaggregatorapi.client.paystack.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class PaystackInitResponse {
    private boolean status;
    public String message;
    private PaystackInitData data;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PaystackInitData {
        @JsonProperty("authorization_url")
        private String authorizationUrl;

        private String reference;

        @JsonProperty("access_code")
        private String accessCode;
    }
}
