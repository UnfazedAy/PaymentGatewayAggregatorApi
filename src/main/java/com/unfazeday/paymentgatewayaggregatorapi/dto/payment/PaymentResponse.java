package com.unfazeday.paymentgatewayaggregatorapi.dto.payment;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PaymentResponse {
    private String reference;
    private String status;
    private String provider;
    private String paymentUrl;
    private String providerReference;
    private BigDecimal amount;
    private String currency;
    private String message;

}
