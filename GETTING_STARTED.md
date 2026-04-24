# Getting Started with Payment Gateway Aggregator API

## Quick Overview of Current Status

Your project is partially complete. Here's what you have:
- ✅ **Authentication System**: JWT-based login and registration
- ✅ **Database Models**: User and Transaction entities set up
- ✅ **Paystack Client**: Basic Feign client for payment initialization and verification
- ✅ **API Structure**: PaymentController and PaymentService skeleton
- ❌ **Incomplete**: Payment verification, refunds, Flutterwave and Stripe integration

---

## STEP 1: Complete Paystack Integration (START HERE!)

This is the foundational step. Get Paystack working completely before moving to other gateways.

### Step 1.1: Verify Paystack Configuration
1. Open `src/main/resources/application.yml`
2. Ensure you have Paystack configuration:
   ```yaml
   paystack:
     base-url: https://api.paystack.co
     secret-key: ${PAYSTACK_SECRET_KEY}  # Set this as environment variable
   ```
3. Get your Paystack API key from [Paystack Dashboard](https://dashboard.paystack.co/#/settings/developer)

### Step 1.2: Add Verify Payment Method
You have `initiateTransaction` but need `verifyTransaction` to complete payments.

**File to modify**: `src/main/java/com/unfazeday/paymentgatewayaggregatorapi/service/PaymentService.java`

**Add this method to PaymentService**:
```java
public PaymentResponse verifyPayment(String reference) {
    log.info("Verifying payment with reference: {}", reference);

    // Get transaction from database
    Transaction transaction = transactionRepository.findByReference(reference)
            .orElseThrow(() -> new ApiException(
                    "Transaction not found with reference: " + reference,
                    HttpStatus.NOT_FOUND
            ));

    // Route to appropriate provider
    PaymentResponse response = switch (transaction.getProvider().toLowerCase()) {
        case "paystack" -> verifyPaystackPayment(transaction);
        case "flutterwave" -> throw new UnsupportedOperationException("Flutterwave not implemented yet");
        case "stripe" -> throw new UnsupportedOperationException("Stripe not implemented yet");
        default -> throw new IllegalArgumentException("Unsupported provider: " + transaction.getProvider());
    };

    // Update transaction status in database
    if ("completed".equals(response.getStatus())) {
        transaction.setStatus(TransactionStatus.SUCCESSFUL);
        transactionRepository.save(transaction);
    }

    return response;
}

private PaymentResponse verifyPaystackPayment(Transaction transaction) {
    PaystackInitResponse paystackResponse = paystackClient.verifyTransaction(transaction.getReference());

    if (!paystackResponse.isStatus()) {
        transaction.setStatus(TransactionStatus.FAILED);
        transactionRepository.save(transaction);
        log.error("Paystack verification failed: {}", paystackResponse.getMessage());
        return new PaymentResponse(
                transaction.getReference(),
                "failed",
                "paystack",
                transaction.getPaymentUrl(),
                paystackResponse.getData().getReference(),
                transaction.getAmount(),
                transaction.getCurrency(),
                paystackResponse.getMessage()
        );
    }

    return new PaymentResponse(
            transaction.getReference(),
            "completed",
            "paystack",
            transaction.getPaymentUrl(),
            paystackResponse.getData().getReference(),
            transaction.getAmount(),
            transaction.getCurrency(),
            "Payment verified successfully"
    );
}
```

### Step 1.3: Add Controller Endpoint
**File to modify**: `src/main/java/com/unfazeday/paymentgatewayaggregatorapi/controller/PaymentController.java`

**Add this endpoint**:
```java
@GetMapping("/verify/{reference}")
public ResponseEntity<PaymentResponse> verifyPayment(@PathVariable String reference) {
    PaymentResponse response = paymentService.verifyPayment(reference);
    return ResponseEntity.ok(response);
}
```

### Step 1.4: Fix Missing Transaction Save
**In PaymentService.initiatePayment()**, you create a transaction but don't save it!

Find this line:
```java
transaction.setPaymentUrl(response.getPaymentUrl());
```

And add after it:
```java
transactionRepository.save(transaction);
```

### Step 1.5: Add Refund Support
**Add to PaystackClient.java**:
```java
@PostMapping(path = "/refund")
PaystackRefundResponse refundTransaction(@RequestBody PaystackRefundRequest request);
```

**Create DTOs** (in `src/main/java/com/unfazeday/paymentgatewayaggregatorapi/client/paystack/dto/`):

`PaystackRefundRequest.java`:
```java
package com.unfazeday.paymentgatewayaggregatorapi.client.paystack.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaystackRefundRequest {
    private String transaction;
    private Integer amount;
}
```

`PaystackRefundResponse.java`:
```java
package com.unfazeday.paymentgatewayaggregatorapi.client.paystack.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaystackRefundResponse {
    private boolean status;
    private String message;
    private PaystackRefundData data;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PaystackRefundData {
        private Integer id;
        private String reference;
        private String status;
    }
}
```

**Add to PaymentService**:
```java
public PaymentResponse refundPayment(String reference) {
    log.info("Refunding payment with reference: {}", reference);

    Transaction transaction = transactionRepository.findByReference(reference)
            .orElseThrow(() -> new ApiException(
                    "Transaction not found",
                    HttpStatus.NOT_FOUND
            ));

    return switch (transaction.getProvider().toLowerCase()) {
        case "paystack" -> refundPaystackPayment(transaction);
        case "flutterwave" -> throw new UnsupportedOperationException("Flutterwave not implemented");
        case "stripe" -> throw new UnsupportedOperationException("Stripe not implemented");
        default -> throw new IllegalArgumentException("Unsupported provider");
    };
}

private PaymentResponse refundPaystackPayment(Transaction transaction) {
    PaystackRefundRequest refundRequest = PaystackRefundRequest.builder()
            .transaction(transaction.getProviderReference())
            .amount(transaction.getAmount().multiply(new BigDecimal("100")).intValue())
            .build();

    PaystackRefundResponse refundResponse = paystackClient.refundTransaction(refundRequest);

    if (!refundResponse.isStatus()) {
        log.error("Paystack refund failed: {}", refundResponse.getMessage());
        throw new ApiException(refundResponse.getMessage(), HttpStatus.BAD_REQUEST);
    }

    transaction.setStatus(TransactionStatus.REFUNDED);
    transactionRepository.save(transaction);

    return new PaymentResponse(
            transaction.getReference(),
            "refunded",
            "paystack",
            transaction.getPaymentUrl(),
            transaction.getProviderReference(),
            transaction.getAmount(),
            transaction.getCurrency(),
            "Payment refunded successfully"
    );
}
```

**Add to PaymentController**:
```java
@PostMapping("/{reference}/refund")
public ResponseEntity<PaymentResponse> refundPayment(@PathVariable String reference) {
    PaymentResponse response = paymentService.refundPayment(reference);
    return ResponseEntity.ok(response);
}
```

### Step 1.6: Test Paystack Integration

1. **Register a user** (if not already done):
   ```bash
   POST http://localhost:8080/auth/register
   Content-Type: application/json

   {
     "email": "test@example.com",
     "password": "TestPassword123",
     "fullName": "Test User"
   }
   ```

2. **Login and get JWT token**:
   ```bash
   POST http://localhost:8080/auth/login
   Content-Type: application/json

   {
     "email": "test@example.com",
     "password": "TestPassword123"
   }
   ```
   Copy the `token` from response.

3. **Initiate a payment**:
   ```bash
   POST http://localhost:8080/payments/initiate
   Content-Type: application/json
   Authorization: Bearer <YOUR_JWT_TOKEN>

   {
     "provider": "paystack",
     "amount": 50000.00,
     "currency": "NGN",
     "email": "test@example.com",
     "callbackUrl": "https://yourapp.com/callback"
   }
   ```

4. **Verify payment** (use reference from step 3):
   ```bash
   GET http://localhost:8080/payments/verify/{reference}
   Authorization: Bearer <YOUR_JWT_TOKEN>
   ```

---

## STEP 2: Implement Flutterwave Gateway

Once Paystack is working, follow this structure for Flutterwave:

### Step 2.1: Create Flutterwave Package Structure
```
src/main/java/com/unfazeday/paymentgatewayaggregatorapi/client/flutterwave/
├── FlutterwaveClient.java
├── FlutterwaveConfig.java
└── dto/
    ├── FlutterwaveInitRequest.java
    ├── FlutterwaveInitResponse.java
    ├── FlutterwaveVerifyResponse.java
    └── FlutterwaveRefundRequest.java
```

### Step 2.2: Create FlutterwaveConfig.java
```java
package com.unfazeday.paymentgatewayaggregatorapi.client.flutterwave;

import feign.RequestInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FlutterwaveConfig {
    @Value("${flutterwave.secret-key}")
    private String secretKey;

    @Bean
    public RequestInterceptor flutterwaveRequestInterceptor() {
        return requestTemplate -> {
            requestTemplate.header("Authorization", "Bearer " + secretKey);
            requestTemplate.header("Content-Type", "application/json");
        };
    }
}
```

### Step 2.3: Add to application.yml
```yaml
flutterwave:
  base-url: https://api.flutterwave.com/v3
  secret-key: ${FLUTTERWAVE_SECRET_KEY}
```

### Step 2.4: Create FlutterwaveClient.java
```java
package com.unfazeday.paymentgatewayaggregatorapi.client.flutterwave;

import com.unfazeday.paymentgatewayaggregatorapi.client.flutterwave.dto.FlutterwaveInitRequest;
import com.unfazeday.paymentgatewayaggregatorapi.client.flutterwave.dto.FlutterwaveInitResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(
        name = "flutterwave-client",
        url = "${flutterwave.base-url}",
        configuration = FlutterwaveConfig.class
)
public interface FlutterwaveClient {

    @PostMapping("/payments")
    FlutterwaveInitResponse initializeTransaction(@RequestBody FlutterwaveInitRequest request);

    @GetMapping("/transactions/{id}/verify")
    FlutterwaveInitResponse verifyTransaction(@PathVariable String id);
}
```

### Step 2.5: Create DTOs
See PLAN.md for detailed DTO structure, or follow Flutterwave API documentation.

### Step 2.6: Update PaymentService
Add Flutterwave methods similar to Paystack pattern.

---

## STEP 3: Implement Stripe Gateway

Similar to Flutterwave, but use Stripe SDK:

### Step 3.1: Add Stripe Dependency to pom.xml
```xml
<dependency>
    <groupId>com.stripe</groupId>
    <artifactId>stripe-java</artifactId>
    <version>25.4.0</version>
</dependency>
```

### Step 3.2: Create StripeConfig and Client
Use Stripe SDK directly instead of Feign for better integration.

---

## Common Issues & Solutions

### Issue 1: Transaction Save Not Working
**Solution**: Make sure `transactionRepository.save(transaction)` is called after building transaction object.

### Issue 2: Gateway Provider Not Recognized
**Solution**: Ensure provider string matches case-insensitive switch statement (use `.toLowerCase()`).

### Issue 3: Paystack Authentication Failing
**Solution**: 
- Check that secret key is correct
- Verify it's in format: `Bearer <SECRET_KEY>`
- Ensure environment variable is set: `export PAYSTACK_SECRET_KEY=your_key`

### Issue 4: Feign Client Not Working
**Solution**:
- Add `@EnableFeignClients` to main application class
- Check logs for HTTP errors
- Verify request/response DTOs match API documentation

---

## Quick Command Reference

```bash
# Build the project
mvn clean package

# Run the application
mvn spring-boot:run

# Run tests
mvn test

# Check for errors (in IDE)
# Use your IDE's built-in error detection
```

---

## Next After Completing All Gateways

1. Add comprehensive unit tests using Mockito
2. Add integration tests for end-to-end flows
3. Implement webhooks for async payment confirmation
4. Add API documentation with Swagger
5. Set up CI/CD pipeline
6. Deploy to production

---

## Files You'll Be Working With

**Primary Files**:
- `src/main/java/.../service/PaymentService.java` - Core payment logic
- `src/main/java/.../controller/PaymentController.java` - API endpoints
- `src/main/resources/application.yml` - Configuration

**Secondary Files**:
- `src/main/java/.../client/paystack/*` - Paystack integration
- `src/main/java/.../client/flutterwave/*` - Flutterwave integration (create)
- `src/main/java/.../client/stripe/*` - Stripe integration (create)

---

## Learning Goals While Implementing

✅ Learn Feign Client for external API integration
✅ Learn exception handling in Spring Boot
✅ Learn transaction management and database operations
✅ Learn design patterns (Factory pattern with switch statement)
✅ Learn REST API best practices
✅ Learn testing strategies (Unit & Integration tests)

Good luck! Start with Step 1.1 and work through each section methodically.
