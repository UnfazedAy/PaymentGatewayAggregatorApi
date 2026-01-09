package com.unfazeday.paymentgatewayaggregatorapi.client.paystack.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaystackInitRequest {

    @JsonProperty("amount")
    private String amount;

    private String reference;

    @JsonProperty("callback_url")
    private String callbackUrl;

    private String email;

    private String currency;

    private Map<String, Object> metadata;

}
