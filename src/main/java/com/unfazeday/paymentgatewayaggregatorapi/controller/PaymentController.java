package com.unfazeday.paymentgatewayaggregatorapi.controller;

import com.unfazeday.paymentgatewayaggregatorapi.dto.payment.PaymentRequest;
import com.unfazeday.paymentgatewayaggregatorapi.dto.payment.PaymentResponse;
import com.unfazeday.paymentgatewayaggregatorapi.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping(path = "initiate")
    public ResponseEntity<PaymentResponse> initiatePayment(@Valid @RequestBody PaymentRequest paymentRequest) {
        PaymentResponse response = paymentService.initiatePayment(paymentRequest);
        return ResponseEntity.ok(response);
    }

    @GetMapping(path = "verify/{reference}")
    public ResponseEntity<PaymentResponse> verifyPayment(@PathVariable String reference) {
        PaymentResponse response = paymentService.verifyPayment(reference);
        return ResponseEntity.ok(response);
        }
}
