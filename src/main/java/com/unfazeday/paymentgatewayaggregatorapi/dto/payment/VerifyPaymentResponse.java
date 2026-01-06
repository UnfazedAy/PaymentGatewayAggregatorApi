package com.unfazeday.paymentgatewayaggregatorapi.dto.payment;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VerifyPaymentResponse {
    private String reference;
    private String provider;
    private String status;
    private BigDecimal amount;
    private String currency;
    private String email;
    private String paidAt;
    private String channel; // card, bank_transfer, USSD, etc.
    private Map<String, Object> metadata;
}
