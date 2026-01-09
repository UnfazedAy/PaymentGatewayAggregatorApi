package com.unfazeday.paymentgatewayaggregatorapi.service;

import com.unfazeday.paymentgatewayaggregatorapi.client.paystack.PaystackClient;
import com.unfazeday.paymentgatewayaggregatorapi.client.paystack.dto.PaystackInitRequest;
import com.unfazeday.paymentgatewayaggregatorapi.client.paystack.dto.PaystackInitResponse;
import com.unfazeday.paymentgatewayaggregatorapi.dto.payment.PaymentRequest;
import com.unfazeday.paymentgatewayaggregatorapi.dto.payment.PaymentResponse;
import com.unfazeday.paymentgatewayaggregatorapi.model.Transaction;
import com.unfazeday.paymentgatewayaggregatorapi.model.User;
import com.unfazeday.paymentgatewayaggregatorapi.model.enums.TransactionStatus;
import com.unfazeday.paymentgatewayaggregatorapi.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

@Slf4j
@RequiredArgsConstructor
@Service
public class PaymentService {
    private final PaystackClient paystackClient;
    private final TransactionRepository transactionRepository;

    public PaymentResponse initiatePayment(PaymentRequest request) {
        log.info("Initiating payment for provider: {}", request.getProvider());

        //  Get authenticated user
        User user = (User) Objects.requireNonNull(SecurityContextHolder.getContext().getAuthentication()).getPrincipal();

        String reference = generateReference();

        // Route to appropriate payment provider
        PaymentResponse response = switch (request.getProvider().toLowerCase()) {
            case "paystack" -> initiatePaystackPayment(request, reference);
            case "flutterwave" -> throw new UnsupportedOperationException("Flutterwave not implemented yet");
            case "stripe" -> throw new UnsupportedOperationException("Stripe not implemented yet");
            default -> throw new IllegalArgumentException("Unsupported provider: " + request.getProvider());
        };

        // Save transaction to database
        Transaction transaction = new Transaction();
        transaction.setUserId(Objects.requireNonNull(user).getId());
        transaction.setReference(reference);
        transaction.setProviderReference(response.getProviderReference());
        transaction.setProvider(request.getProvider());
        transaction.setAmount(request.getAmount());
        transaction.setCurrency(request.getCurrency());
        transaction.setStatus(TransactionStatus.PENDING);
        transaction.setEmail(request.getEmail());
        transaction.setCallbackUrl(request.getCallbackUrl());
        transaction.setPaymentUrl(response.getPaymentUrl());

        log.info("Payment initiated successfully. Reference: {}", reference);

        return response;
    }

    private PaymentResponse initiatePaystackPayment(PaymentRequest request, String reference) {
        String amountInKobo = request.getAmount()
                .multiply(new BigDecimal("100"))
                .stripTrailingZeros()
                .toPlainString();

        // Build Paystack request
        PaystackInitRequest paystackRequest = PaystackInitRequest.builder()
                .email(request.getEmail())
                .amount(amountInKobo)
                .reference(reference)
                .currency(request.getCurrency().toUpperCase())
                .callbackUrl(request.getCallbackUrl())
                .metadata(request.getMetadata())
                .build();

        // Call Paystack API
        PaystackInitResponse paystackResponse = paystackClient.initializeTransaction(paystackRequest);

        if (!paystackResponse.isStatus()) {
            log.error("Paystack initialization failed: {}", paystackResponse.getMessage());
            throw new RuntimeException("Failed to initiate Paystack payment: " + paystackResponse.getMessage());
        }

        return new PaymentResponse(
                reference,
                "paystack",
                "pending",
                paystackResponse.getData().getAuthorizationUrl(),
                paystackResponse.getData().getReference(),
                request.getAmount(),
                request.getCurrency(),
                "Payment initialized successfully"
        );
    };

    private String generateReference() {
        return "PAY_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
