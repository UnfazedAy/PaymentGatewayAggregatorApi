package com.unfazeday.paymentgatewayaggregatorapi.dto.payment;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RefundRequest {

    @NotBlank(message = "Reference is required")
    private String reference;

    private BigDecimal amount;

    private String reason;
}