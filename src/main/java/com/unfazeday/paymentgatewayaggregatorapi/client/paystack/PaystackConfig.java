package com.unfazeday.paymentgatewayaggregatorapi.client.paystack;

import feign.RequestInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PaystackConfig {
    @Value("${paystack.secret-key}")
    private String secretKey;

    @Bean
    public RequestInterceptor paystackRequestInterceptor() {
        return requestTemplate -> {
            requestTemplate.header("Authorization", "Bearer " + secretKey);
            requestTemplate.header("Content-Type", "application/json");
        };
    }
}
