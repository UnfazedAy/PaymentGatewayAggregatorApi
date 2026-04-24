package com.unfazeday.paymentgatewayaggregatorapi.service;

import com.unfazeday.paymentgatewayaggregatorapi.client.paystack.PaystackClient;
import com.unfazeday.paymentgatewayaggregatorapi.client.paystack.dto.PaystackInitRequest;
import com.unfazeday.paymentgatewayaggregatorapi.client.paystack.dto.PaystackInitResponse;
import com.unfazeday.paymentgatewayaggregatorapi.client.paystack.dto.PaystackVerifyResponse;
import com.unfazeday.paymentgatewayaggregatorapi.dto.payment.PaymentRequest;
import com.unfazeday.paymentgatewayaggregatorapi.dto.payment.PaymentResponse;
import com.unfazeday.paymentgatewayaggregatorapi.exception.ApiException;
import com.unfazeday.paymentgatewayaggregatorapi.model.Transaction;
import com.unfazeday.paymentgatewayaggregatorapi.model.User;
import com.unfazeday.paymentgatewayaggregatorapi.model.enums.TransactionStatus;
import com.unfazeday.paymentgatewayaggregatorapi.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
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
        Transaction transaction = Transaction.builder()
                .userId(user.getId())
                .reference(reference)
                .providerReference(response.getProviderReference())
                .provider(request.getProvider())
                .amount(request.getAmount())
                .currency(request.getCurrency())
                .status(TransactionStatus.PENDING)
                .email(request.getEmail())
                .callbackUrl(request.getCallbackUrl())
                .paymentUrl(response.getPaymentUrl())
                .build();

        transactionRepository.save(transaction);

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
            throw new ApiException("Failed to initiate Paystack payment: " + paystackResponse.getMessage(), HttpStatus.BAD_REQUEST);
        }

        return new PaymentResponse(
                reference,
                "pending",
                "paystack",
                paystackResponse.getData().getAuthorizationUrl(),
                paystackResponse.getData().getReference(),
                request.getAmount(),
                request.getCurrency(),
                "Payment initialized successfully"
        );
    }

    private String generateReference() {
        return "PAY_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    public PaymentResponse verifyPayment(String reference) {
        log.info("Verifying payment for reference: {}", reference);
        // Get transaction from database
        Transaction transaction = transactionRepository.findByReference(reference)
                .orElseThrow(() -> new ApiException("Transaction not found for reference: " + reference, HttpStatus.NOT_FOUND));

        // Route to appropriate payment provider for verification
        PaymentResponse response = switch (transaction.getProvider().toLowerCase()) {
            case "paystack" -> verifyPaystackPayment(transaction);
            case "flutterwave" -> throw new UnsupportedOperationException("Flutterwave not implemented yet");
            case "stripe" -> throw new UnsupportedOperationException("Stripe not implemented yet");
            default -> throw new IllegalArgumentException("Unsupported provider: " + transaction.getProvider());
        };

        // Update payment status in DB
        if (response.getStatus().equalsIgnoreCase("success")) {
            transaction.markSuccess();
        } else {
            transaction.markFailed();
        }

        transactionRepository.save(transaction);
        return response;
    }

    private PaymentResponse verifyPaystackPayment(Transaction transaction) {
        PaystackVerifyResponse verifyResponse = paystackClient.verifyTransaction(transaction.getReference());

        if (!verifyResponse.isStatus()) {
            log.error("Paystack verification failed: {}", verifyResponse.getMessage());

            throw new ApiException(
                "Unable to verify payment at the moment",
                HttpStatus.BAD_GATEWAY
            );
        }

        if (verifyResponse.getData() == null) {
            throw new ApiException("Invalid Paystack response", HttpStatus.BAD_GATEWAY);
        };

        String status = verifyResponse.getData().getStatus().toLowerCase();

        return new PaymentResponse(
                transaction.getReference(),
                status,
                "paystack",
                transaction.getPaymentUrl(),
                verifyResponse.getData().getReference(),
                transaction.getAmount(),
                transaction.getCurrency(),
                "Payment verification completed"
        );
    }
}
