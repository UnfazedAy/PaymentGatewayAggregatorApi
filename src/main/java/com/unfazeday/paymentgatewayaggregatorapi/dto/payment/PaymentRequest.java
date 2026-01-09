package com.unfazeday.paymentgatewayaggregatorapi.dto.payment;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentRequest {
    @NotBlank(message = "Provider is required")
    private String provider;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    private BigDecimal amount;

    @NotBlank(message = "Currency is required")
    @Size(min = 3, max = 3, message = "Currency must be 3 characters (e.g., NGN, USD)")
    private String currency;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    private String callbackUrl;

    private Map<String, Object> metadata;
}
