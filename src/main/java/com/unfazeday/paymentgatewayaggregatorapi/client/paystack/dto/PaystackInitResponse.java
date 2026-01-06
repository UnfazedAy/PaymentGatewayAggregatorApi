package com.unfazeday.paymentgatewayaggregatorapi.client.paystack.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class PaystackInitResponse {
    private boolean status;
    public String message;
    private PaystackInitData data;

    private static class PaystackInitData {
        @JsonProperty("authorization_url")
        private String authorizationUrl;

        private String reference;

        @JsonProperty("access_code")
        private String accessCode;
    }
}
