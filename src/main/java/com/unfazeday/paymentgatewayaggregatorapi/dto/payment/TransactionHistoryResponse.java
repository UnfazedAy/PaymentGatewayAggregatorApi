package com.unfazeday.paymentgatewayaggregatorapi.dto.payment;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionHistoryResponse {
    private String reference;
    private String provider;
    private String status;
    private BigDecimal amount;
    private String currency;
    private String email;
    private String createdAt;
    private String updatedAt;
}