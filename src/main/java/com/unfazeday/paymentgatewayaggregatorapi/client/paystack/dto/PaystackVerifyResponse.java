package com.unfazeday.paymentgatewayaggregatorapi.client.paystack.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PaystackVerifyResponse {
    private boolean status;
    private String message;
    private PaystackVerifyData data;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PaystackVerifyData {
        private String reference;
        private String status;
        private String provider;
        private String amount;
        private String currency;
        @JsonProperty("paid_at")
        private String paidAt;
        private String channel; // card, bank_transfer, USSD, etc.
        private Object metadata; // Can be Map<String, Object> if you want to deserialize it as a map
    }
}
